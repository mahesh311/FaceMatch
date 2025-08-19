package com.mahesh.facematch.presentation.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Size
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class ImageUtilsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val utils = ImageUtils()

    private fun createTempImage(width: Int, height: Int): File {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val file = File(context.cacheDir, "test_image.jpg")
        FileOutputStream(file).use {
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
        return file
    }

    @Test
    fun crops_face_successfully() {
        val imageFile = createTempImage(720, 1280)
        val faceRect = Rect(100, 200, 300, 400)

        val croppedFile = utils.cropFaceFromImage(
            imageFile,
            faceRect,
            previewSize = Size(720, 1280),
            isFrontCamera = false
        )

        assertNotNull(croppedFile)
        assertTrue(croppedFile!!.exists())
        assertTrue(croppedFile.length() > 0)
    }

    @Test
    fun returns_null_when_face_rect_is_too_small() {
        val imageFile = createTempImage(720, 1280)
        val tinyFaceRect = Rect(0, 0, 5, 5) // Too small after padding

        val croppedFile = utils.cropFaceFromImage(
            imageFile,
            tinyFaceRect,
            previewSize = Size(720, 1280),
            isFrontCamera = false
        )

        assertNull(croppedFile)
    }
}