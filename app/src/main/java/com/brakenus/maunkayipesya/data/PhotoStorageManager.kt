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
import java.util.UUID

/**
 * Kamera çekimi ve galeri seçiminden gelen eşya fotoğraflarını EXIF yön düzeltmesi ve
 * boyut optimizasyonu yaparak uygulama içi kalıcı depolamaya kaydeder.
 */
object PhotoStorageManager {
    private const val CAMERA_CACHE_DIR = "camera_captures"
    private const val ITEM_PHOTOS_DIR = "item_photos"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 82

    private val bitmapCache = LruCache<String, ImageBitmap>(24)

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

    fun loadBitmapSync(context: Context, photoPath: String): ImageBitmap? {
        if (photoPath.isBlank()) return null
        bitmapCache.get(photoPath)?.let { return it }

        val file = resolvePhotoFile(context, photoPath) ?: return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1024)
            }
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            bitmap.asImageBitmap().also { img ->
                bitmapCache.put(photoPath, img)
            }
        }.getOrNull()
    }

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
}

@Composable
fun rememberSavedItemPhoto(photoPath: String): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val photoState by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = if (photoPath.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                PhotoStorageManager.loadBitmapSync(context, photoPath)
            }
        }
    }
    return photoState
}
