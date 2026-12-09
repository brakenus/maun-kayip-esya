package com.brakenus.maunkayipesya.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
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
 * Kamera çekimi ve galeri seçiminden gelen eşya fotoğraflarını EXIF yön düzeltmesi ve
 * boyut optimizasyonu yaparak yerel depolamaya kaydeder; Supabase Storage'dan çekilen
 * uzak fotoğrafları ise çevrimdışı görüntülenebilmesi için disk ve bellek önbelleğinde tutar.
 */
object PhotoStorageManager {
    private const val CAMERA_CACHE_DIR = "camera_captures"
    private const val ITEM_PHOTOS_DIR = "item_photos"
    private const val REMOTE_CACHE_DIR = "remote_photos"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 82
    private const val DOWNLOAD_TIMEOUT_MS = 12_000

    private val bitmapCache = LruCache<String, ImageBitmap>(32)

    fun createTempCameraFile(context: Context): Result<Pair<File, Uri>> = runCatching {
        val dir = File(context.cacheDir, CAMERA_CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
        val file = File(dir, "capture_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        file to uri
    }

    fun importAndOptimizePhoto(context: Context, sourceUri: Uri): Result<String> = runCatching {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        } ?: throw IllegalStateException("Seçilen görsel okunamadı.")

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOpts)
        } ?: throw IllegalStateException("Görsel çözümlenemedi.")

        val rotationDegrees = readExifRotationDegrees(context, sourceUri)
        val oriented = rotateAndScaleIfNeeded(decoded, rotationDegrees, MAX_DIMENSION_PX)
        if (oriented !== decoded) {
            decoded.recycle()
        }

        val photosDir = File(context.applicationContext.filesDir, ITEM_PHOTOS_DIR).apply {
            if (!exists()) mkdirs()
        }
        val fileName = "item_${UUID.randomUUID()}.jpg"
        val targetFile = File(photosDir, fileName)

        FileOutputStream(targetFile).use { out ->
            if (!oriented.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) {
                throw IllegalStateException("Fotoğraf dosyası sıkıştırılamadı.")
            }
        }
        oriented.recycle()

        val relativePath = "$ITEM_PHOTOS_DIR/$fileName"
        bitmapCache.remove(relativePath)
        relativePath
    }

    fun importFromTempFile(context: Context, tempFilePath: String): Result<String> {
        val file = File(tempFilePath)
        if (!file.exists() || file.length() == 0L) {
            return Result.failure(IllegalStateException("Kamera fotoğrafı kaydedilemedi."))
        }
        val result = importAndOptimizePhoto(context, Uri.fromFile(file))
        runCatching { file.delete() }
        return result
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

        // Disk önbelleğinde yoksa Supabase Storage'dan HTTPS ile indirip kalıcı önbelleğe al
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

    private fun readExifRotationDegrees(context: Context, uri: Uri): Float = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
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
