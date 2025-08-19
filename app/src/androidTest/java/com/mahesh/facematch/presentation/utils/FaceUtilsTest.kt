package com.mahesh.facematch.presentation.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class FaceUtilsTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val faceUtils = FaceUtils()

    private fun createTempImage(
        width: Int,
        height: Int,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG
    ): Uri {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val file = File(context.cacheDir, "test_image.${format.name.lowercase()}")
        FileOutputStream(file).use {
            bmp.compress(format, 100, it)
        }
        return Uri.fromFile(file)
    }

    private fun createTempImageWithExif(orientation: Int): Uri {
        val bmp = Bitmap.createBitmap(50, 30, Bitmap.Config.ARGB_8888)
        val file = File(context.cacheDir, "exif_image.jpg")
        FileOutputStream(file).use {
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
        val exif = ExifInterface(file.absolutePath)
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
        exif.saveAttributes()
        return Uri.fromFile(file)
    }

    private fun createTempNonImage(): Uri {
        val file = File(context.cacheDir, "not_image.txt")
        file.writeText("This is not an image")
        return Uri.fromFile(file)
    }

    // --- uriToBitmap tests ---

    @Test
    fun uriToBitmap_withValidImage_returnsBitmap() {
        val uri = createTempImage(100, 50)
        val bitmap = faceUtils.uriToBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(100, bitmap!!.width)
        assertEquals(50, bitmap.height)
    }

    @Test
    fun uriToBitmap_withNonImage_returnsNull() {
        val uri = createTempNonImage()
        val bitmap = faceUtils.uriToBitmap(context, uri)
        assertNull(bitmap)
    }

    @Test
    fun uriToBitmap_withInvalidUri_returnsNull() {
        val uri = Uri.fromFile(File(context.cacheDir, "missing.jpg"))
        val bitmap = faceUtils.uriToBitmap(context, uri)
        assertNull(bitmap)
    }

    // --- uriToCorrectedBitmap tests ---

    @Test
    fun uriToCorrectedBitmap_withNormalOrientation_keepsDimensions() {
        val uri = createTempImageWithExif(ExifInterface.ORIENTATION_NORMAL)
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(50, bitmap!!.width)
        assertEquals(30, bitmap.height)
    }

    @Test
    fun uriToCorrectedBitmap_withRotate90_swapsDimensions() {
        val uri = createTempImageWithExif(ExifInterface.ORIENTATION_ROTATE_90)
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(30, bitmap!!.width)
        assertEquals(50, bitmap.height)
    }

    @Test
    fun uriToCorrectedBitmap_withRotate180_keepsDimensions() {
        val uri = createTempImageWithExif(ExifInterface.ORIENTATION_ROTATE_180)
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(50, bitmap!!.width)
        assertEquals(30, bitmap.height)
    }

    @Test
    fun uriToCorrectedBitmap_withRotate270_swapsDimensions() {
        val uri = createTempImageWithExif(ExifInterface.ORIENTATION_ROTATE_270)
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(30, bitmap!!.width)
        assertEquals(50, bitmap.height)
    }

    @Test
    fun uriToCorrectedBitmap_withFlipHorizontal_keepsDimensions() {
        val uri = createTempImageWithExif(ExifInterface.ORIENTATION_FLIP_HORIZONTAL)
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNotNull(bitmap)
        assertEquals(50, bitmap!!.width)
        assertEquals(30, bitmap.height)
    }

    @Test
    fun uriToCorrectedBitmap_withInvalidUri_returnsNull() {
        val uri = Uri.fromFile(File(context.cacheDir, "missing2.jpg"))
        val bitmap = faceUtils.uriToCorrectedBitmap(context, uri)
        assertNull(bitmap)
    }

    // --- rotateBitmap tests ---
    @Test
    fun rotateBitmap_withRotate90_changesDimensions() {
        val bmp = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888)
        val rotated = faceUtils.rotateBitmap(bmp, ExifInterface.ORIENTATION_ROTATE_90)
        assertEquals(20, rotated!!.width)
        assertEquals(40, rotated.height)
    }

    @Test
    fun rotateBitmap_withRotate180_keepsDimensions() {
        val bmp = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888)
        val rotated = faceUtils.rotateBitmap(bmp, ExifInterface.ORIENTATION_ROTATE_180)
        assertEquals(40, rotated!!.width)
        assertEquals(20, rotated.height)
    }

    @Test
    fun rotateBitmap_withFlipVertical_keepsDimensions() {
        val bmp = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888)
        val rotated = faceUtils.rotateBitmap(bmp, ExifInterface.ORIENTATION_FLIP_VERTICAL)
        assertEquals(40, rotated!!.width)
        assertEquals(20, rotated.height)
    }
}