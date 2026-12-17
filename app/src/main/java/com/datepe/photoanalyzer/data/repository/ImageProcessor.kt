
package com.datepe.photoanalyzer.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageProcessor(private val context: Context) {

    suspend fun processUriToBitmap(
        uriString: String,
        maxDimension: Int = 1024
    ): Result<Bitmap> = withContext(Dispatchers.IO) {

        runCatching {
            require(maxDimension > 0) {
                "Maximum image dimension must be positive"
            }

            val uri = Uri.parse(uriString)

            Log.d("ImageProcessor", "Processing URI: $uri")

            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    // ImageDecoder automatically handles EXIF orientation.
                    decodeWithImageDecoder(uri, maxDimension)
                } catch (e: Exception) {
                    Log.w(
                        "ImageProcessor",
                        "ImageDecoder failed, using legacy decoder",
                        e
                    )

                    decodeLegacyWithOrientation(uri, maxDimension)
                }
            } else {
                decodeLegacyWithOrientation(uri, maxDimension)
            }

            Log.d(
                "ImageProcessor",
                "Final bitmap: ${bitmap.width}x${bitmap.height}"
            )

            bitmap
        }.onFailure { error ->
            Log.e(
                "ImageProcessor",
                "Failed to process image: $uriString",
                error
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodeWithImageDecoder(
        uri: Uri,
        maxDimension: Int
    ): Bitmap {

        val source = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )

        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->

            decoder.isMutableRequired = true

            val width = info.size.width
            val height = info.size.height

            val scale = minOf(
                1f,
                maxDimension.toFloat() / maxOf(width, height)
            )

            if (scale < 1f) {
                decoder.setTargetSize(
                    (width * scale).toInt().coerceAtLeast(1),
                    (height * scale).toInt().coerceAtLeast(1)
                )
            }
        }
    }

    private fun decodeLegacyWithOrientation(
        uri: Uri,
        maxDimension: Int
    ): Bitmap {

        // BitmapFactory does not automatically apply EXIF orientation.
        val orientation = readExifOrientation(uri)

        val decodedBitmap = decodeBitmapLegacy(uri, maxDimension)

        // Apply orientation exactly once.
        return applyOrientation(decodedBitmap, orientation)
    }

    private fun readExifOrientation(uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

        } catch (e: Exception) {
            Log.w(
                "ImageProcessor",
                "Could not read EXIF orientation. Using normal orientation.",
                e
            )

            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun decodeBitmapLegacy(
        uri: Uri,
        maxDimension: Int
    ): Bitmap {

        val resolver = context.contentResolver

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: throw IllegalArgumentException(
            "Cannot open image URI: $uri"
        )

        val width = options.outWidth
        val height = options.outHeight

        require(width > 0 && height > 0) {
            "Invalid image dimensions: ${width}x${height}"
        }

        var sampleSize = 1

        while (
            width / (sampleSize * 2) >= maxDimension ||
            height / (sampleSize * 2) >= maxDimension
        ) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        return resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(
                stream,
                null,
                decodeOptions
            )
        } ?: throw IllegalStateException(
            "BitmapFactory failed to decode URI: $uri"
        )
    }

    private fun applyOrientation(
        bitmap: Bitmap,
        orientation: Int
    ): Bitmap {

        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 ->
                matrix.postRotate(90f)

            ExifInterface.ORIENTATION_ROTATE_180 ->
                matrix.postRotate(180f)

            ExifInterface.ORIENTATION_ROTATE_270 ->
                matrix.postRotate(270f)

            ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                matrix.postScale(-1f, 1f)

            ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                matrix.postScale(1f, -1f)

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_NORMAL,
            ExifInterface.ORIENTATION_UNDEFINED -> return bitmap

            else -> return bitmap
        }

        return try {
            val correctedBitmap = Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )

            if (correctedBitmap !== bitmap) {
                bitmap.recycle()
            }

            correctedBitmap

        } catch (e: Exception) {
            Log.e(
                "ImageProcessor",
                "Orientation correction failed",
                e
            )
            bitmap
        }
    }
}
