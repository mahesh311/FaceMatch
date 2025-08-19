package com.mahesh.facematch.presentation.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log

class FaceUtils {

    val tag = "FaceUtils"

    fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            Log.d(tag, "uriToBitmap IN")
            context.contentResolver.openInputStream(uri).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d(tag, "uriToBitmap: null")
            null
        }
    }

    fun uriToCorrectedBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            Log.d(tag, "uriToCorrectedBitmap uri = $uri")

            // Decode bitmap
            val bitmap = uriToBitmap(context, uri)//null

            // Read EXIF orientation
            val exif = context.contentResolver.openInputStream(uri)?.use {
                androidx.exifinterface.media.ExifInterface(it)
            }
            val orientation = exif?.getAttributeInt(
                androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
            )

            // Rotate if needed
            bitmap?.let {
                rotateBitmap(
                    bitmap,
                    orientation ?: androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap? {
        Log.d(tag, "rotateBitmap: orientation = $orientation")

        val matrix = android.graphics.Matrix()
        when (orientation) {
            androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(
                90f
            )

            androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(
                180f
            )

            androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(
                270f
            )

            androidx.exifinterface.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(
                -1f,
                1f
            )

            androidx.exifinterface.media.ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(
                1f,
                -1f
            )
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}