package com.brakenus.maunkayipesya.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID

/**
 * Kamera çekimi ve galeri seçiminden gelen eşya fotoğraflarını tek geçişli güvenli okuma,
 * API 28+ ImageDecoder (HEIC/HEIF/HDR + otomatik EXIF) ve boyut optimizasyonu ile kaydeder;
 * Supabase Storage'dan çekilen uzak fotoğrafları disk ve bellek önbelleğinde tutar.
 */
object PhotoStorageManager {
    private const val CAMERA_CAPTURE_DIR = "camera_captures"
    private const val ITEM_PHOTOS_DIR = "item_photos"
    private const val REMOTE_CACHE_DIR = "remote_photos"
    private const val PREFS_CAMERA = "maun_camera_capture"
    private const val KEY_PENDING_CAMERA_PATH = "pending_camera_path"
    private const val MAX_DIMENSION_PX = 1080
    private const val JPEG_QUALITY = 80
    private const val DOWNLOAD_TIMEOUT_MS = 15_000

    private val bitmapCache = LruCache<String, ImageBitmap>(32)

    fun createTempCameraFile(context: Context): Result<Pair<File, Uri>> = runCatching {
        val appContext = context.applicationContext
        val dir = File(appContext.filesDir, CAMERA_CAPTURE_DIR).apply {
            if (!exists()) mkdirs()
        }
        val file = File(dir, "capture_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
        if (!file.exists()) {
            file.createNewFile()
        }
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            file
        )
        savePendingCameraPath(appContext, file.absolutePath)
        file to uri
    }

    fun savePendingCameraPath(context: Context, path: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_CAMERA, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_CAMERA_PATH, path)
            .commit()
    }

    fun consumePendingCameraPath(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_CAMERA, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_PENDING_CAMERA_PATH, "").orEmpty()
        prefs.edit().remove(KEY_PENDING_CAMERA_PATH).apply()
        return saved
    }

    fun clearPendingCameraPath(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_CAMERA, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PENDING_CAMERA_PATH)
            .apply()
    }

    /**
     * Galeri veya Photo Picker URI akışını yalnızca BİR kez okuyup yerel dosyaya kopyalar,
     * ardından yerel dosya üzerinden HEIC/HDR/EXIF destekli JPEG sıkıştırması yapar.
     */
    fun importAndOptimizePhoto(context: Context, sourceUri: Uri): Result<String> = runCatching {
        val appContext = context.applicationContext
        val dir = File(appContext.filesDir, CAMERA_CAPTURE_DIR).apply {
            if (!exists()) mkdirs()
        }
        val rawTemp = File(dir, "import_${System.currentTimeMillis()}_${UUID.randomUUID()}.tmp")
        try {
            appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(rawTemp).use { output ->
                    val copied = input.copyTo(output)
                    if (copied <= 0L) {
                        throw IllegalStateException("Seçilen görsel boş görünüyor.")
                    }
                }
            } ?: throw IllegalStateException("Seçilen görsele erişilemedi.")

            optimizeLocalImageFile(appContext, rawTemp).getOrThrow()
        } finally {
            runCatching { if (rawTemp.exists()) rawTemp.delete() }
        }
    }

    /**
     * Kameradan gelen yerel dosyayı contentResolver'a hiç sokmadan doğrudan optimize eder.
     */
    fun importFromTempFile(context: Context, tempFilePath: String): Result<String> {
        val appContext = context.applicationContext
        val file = File(tempFilePath)
        if (!file.exists() || file.length() == 0L) {
            runCatching { if (file.exists()) file.delete() }
            return Result.failure(IllegalStateException("Kamera fotoğrafı kaydedilemedi."))
        }
        val result = optimizeLocalImageFile(appContext, file)
        runCatching { file.delete() }
        return result
    }

    private fun optimizeLocalImageFile(context: Context, sourceFile: File): Result<String> = runCatching {
        val decoded: Bitmap = decodeFileSafely(sourceFile)
            ?: throw IllegalStateException("Görsel formatı çözümlenemedi.")

        val photosDir = File(context.applicationContext.filesDir, ITEM_PHOTOS_DIR).apply {
            if (!exists()) mkdirs()
        }
        val fileName = "item_${UUID.randomUUID()}.jpg"
        val targetFile = File(photosDir, fileName)

        try {
            FileOutputStream(targetFile).use { out ->
                if (!decoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) {
                    throw IllegalStateException("Fotoğraf dosyası sıkıştırılamadı.")
                }
            }
        } finally {
            decoded.recycle()
        }

        if (!targetFile.exists() || targetFile.length() == 0L) {
            throw IllegalStateException("Sıkıştırılmış fotoğraf diske yazılamadı.")
        }

        val relativePath = "$ITEM_PHOTOS_DIR/$fileName"
        bitmapCache.remove(relativePath)
        relativePath
    }

    private fun decodeFileSafely(sourceFile: File): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val modernBitmap = runCatching {
                val source = ImageDecoder.createSource(sourceFile)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                    val srcW = info.size.width
                    val srcH = info.size.height
                    val maxSide = maxOf(srcW, srcH)
                    if (maxSide > MAX_DIMENSION_PX && maxSide > 0) {
                        val ratio = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                        val targetW = (srcW * ratio).toInt().coerceAtLeast(1)
                        val targetH = (srcH * ratio).toInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetW, targetH)
                    }
                }
            }.getOrNull()
            if (modernBitmap != null) return modernBitmap
        }

        // API 24-27 ve yedek yol: BitmapFactory.decodeFile + ExifInterface
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOpts) ?: return null

        val rotation = readExifRotationFromFile(sourceFile)
        val oriented = rotateAndScaleIfNeeded(rawBitmap, rotation, MAX_DIMENSION_PX)
        if (oriented !== rawBitmap) {
            rawBitmap.recycle()
        }
        return oriented
    }

    /**
     * Buluta yüklenen fotoğrafın yerel kopyasını uzak önbelleğe de yazar;
     * böylece ilan yayınlandığında ana sayfa kartında fotoğraf 0 ms gecikmeyle görünür.
     */
    fun seedRemoteCacheFromLocal(context: Context, localPhotoPath: String, remotePhotoUrl: String) {
        if (localPhotoPath.isBlank() || remotePhotoUrl.isBlank()) return
        runCatching {
            val appContext = context.applicationContext
            val localFile = resolvePhotoFile(appContext, localPhotoPath) ?: return@runCatching
            val cacheDir = File(appContext.cacheDir, REMOTE_CACHE_DIR).apply {
                if (!exists()) mkdirs()
            }
            val remoteCacheFile = File(cacheDir, "${sha256Short(remotePhotoUrl)}.jpg")
            localFile.copyTo(remoteCacheFile, overwrite = true)
            decodeFileDownsampled(remoteCacheFile)?.let { img ->
                bitmapCache.put(remotePhotoUrl, img)
            }
        }
    }

    fun resolvePhotoFile(context: Context, photoPath: String): File? {
        if (photoPath.isBlank()) return null
        val candidate = File(photoPath)
        val resolved = if (candidate.isAbsolute) candidate else File(context.applicationContext.filesDir, photoPath)
        return if (resolved.exists() && resolved.length() > 0L) resolved else null
    }

    fun deletePhotoFile(context: Context, photoPath: String) {
        if (photoPath.isBlank()) return
        bitmapCache.remove(photoPath)
        runCatching {
            resolvePhotoFile(context, photoPath)?.delete()
        }
    }

    fun loadLocalOrRemoteBitmap(
        context: Context,
        photoPath: String,
        photoUrl: String
    ): ImageBitmap? {
        if (photoPath.isNotBlank()) {
            loadLocalFileBitmap(context, photoPath)?.let { return it }
        }
        if (photoUrl.startsWith("http://") || photoUrl.startsWith("https://")) {
            return loadRemoteBitmapWithDiskCache(context, photoUrl)
        }
        return null
    }

    private fun loadLocalFileBitmap(context: Context, photoPath: String): ImageBitmap? {
        bitmapCache.get(photoPath)?.let { return it }
        val file = resolvePhotoFile(context, photoPath) ?: return null
        return decodeFileDownsampled(file)?.also { img ->
            bitmapCache.put(photoPath, img)
        }
    }

    private fun loadRemoteBitmapWithDiskCache(context: Context, photoUrl: String): ImageBitmap? {
        bitmapCache.get(photoUrl)?.let { return it }

        val cacheDir = File(context.applicationContext.cacheDir, REMOTE_CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
        val cacheFile = File(cacheDir, "${sha256Short(photoUrl)}.jpg")
        if (cacheFile.exists() && cacheFile.length() > 0L) {
            decodeFileDownsampled(cacheFile)?.let { cached ->
                bitmapCache.put(photoUrl, cached)
                return cached
            }
        }

        val downloaded = runCatching {
            val conn = (URL(photoUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = DOWNLOAD_TIMEOUT_MS
                readTimeout = DOWNLOAD_TIMEOUT_MS
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching false
                val tmp = File(cacheDir, "${cacheFile.name}.tmp")
                conn.inputStream.use { input ->
                    FileOutputStream(tmp).use { output -> input.copyTo(output) }
                }
                if (!tmp.renameTo(cacheFile)) {
                    tmp.copyTo(cacheFile, overwrite = true)
                    tmp.delete()
                }
                true
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(false)

        if (!downloaded || !cacheFile.exists()) return null
        return decodeFileDownsampled(cacheFile)?.also { img ->
            bitmapCache.put(photoUrl, img)
        }
    }

    private fun decodeFileDownsampled(file: File): ImageBitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1024)
        }
        BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
    }.getOrNull()

    private fun readExifRotationFromFile(file: File): Float = runCatching {
        val exif = ExifInterface(file.absolutePath)
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)

    private fun rotateAndScaleIfNeeded(bitmap: Bitmap, rotationDegrees: Float, maxDim: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        val scale = if (maxSide > maxDim && maxSide > 0) maxDim.toFloat() / maxSide.toFloat() else 1f
        if (rotationDegrees == 0f && scale == 1f) return bitmap

        val matrix = Matrix().apply {
            if (scale < 1f) postScale(scale, scale)
            if (rotationDegrees != 0f) postRotate(rotationDegrees)
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqMax: Int): Int {
        if (width <= 0 || height <= 0) return 1
        var inSampleSize = 1
        val maxSide = maxOf(width, height)
        while ((maxSide / inSampleSize) > reqMax * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun sha256Short(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.take(12).joinToString("") { "%02x".format(it) }
    }
}

@Composable
fun rememberSavedItemPhoto(photoPath: String, photoUrl: String = ""): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val photoState by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = photoPath,
        key2 = photoUrl
    ) {
        value = if (photoPath.isBlank() && photoUrl.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                PhotoStorageManager.loadLocalOrRemoteBitmap(context, photoPath, photoUrl)
            }
        }
    }
    return photoState
}
