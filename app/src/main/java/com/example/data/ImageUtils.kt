package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {

    /**
     * Compresses an image selected via the zero-permission Android Photo Picker into a compact
     * JPEG Base64 data URI suitable for live Firestore branding/banner sync.
     */
    suspend fun encodeUriToDataImage(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int,
        maxChars: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.applicationContext.contentResolver
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val origW = boundsOptions.outWidth
            val origH = boundsOptions.outHeight
            if (origW <= 0 || origH <= 0) {
                return@withContext Result.failure(IllegalArgumentException("Unable to read image dimensions"))
            }

            var sampleSize = 1
            val longest = max(origW, origH)
            while (longest / sampleSize > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext Result.failure(IllegalArgumentException("Unable to decode image"))

            val scaled = scaleDownIfNeeded(decoded, maxDimensionPx)
            val baos = ByteArrayOutputStream()
            var quality = 82
            var encoded: String
            do {
                baos.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                encoded = "data:image/jpeg;base64,$base64"
                quality -= 12
            } while (encoded.length > maxChars && quality >= 28)

            if (scaled != decoded) scaled.recycle()
            decoded.recycle()

            if (encoded.length > maxChars) {
                Result.failure(IllegalStateException("Image exceeds Firestore size limit"))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = max(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    fun decodeDataImageToBitmap(source: String): Bitmap? {
        if (!source.startsWith("data:image/")) return null
        val commaIdx = source.indexOf(',')
        if (commaIdx <= 0 || commaIdx >= source.length - 1) return null
        return try {
            val base64Part = source.substring(commaIdx + 1)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}
