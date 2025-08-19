package com.mahesh.facematch.presentation.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.sqrt
import androidx.core.graphics.scale
import androidx.core.graphics.get

object FaceComparisonUtil {

    private lateinit var interpreter: Interpreter
    private const val IMAGE_SIZE = 112
    private const val EMBEDDING_SIZE = 192
    private const val DISTANCE_THRESHOLD = 1.1f

    fun init(context: Context) {
        if (!::interpreter.isInitialized) {
            val model = loadModelFile(context, "mobile_face_net.tflite")
            interpreter = Interpreter(model)
        }
    }

    private fun loadModelFile(context: Context, filename: String): ByteBuffer {
        val assetFileDescriptor = context.assets.openFd(filename)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val scaledBitmap = bitmap.scale(IMAGE_SIZE, IMAGE_SIZE)
        val byteBuffer = ByteBuffer.allocateDirect(4 * IMAGE_SIZE * IMAGE_SIZE * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        for (y in 0 until IMAGE_SIZE) {
            for (x in 0 until IMAGE_SIZE) {
                val px = scaledBitmap[x, y]
                val r = ((px shr 16) and 0xFF) / 255.0f
                val g = ((px shr 8) and 0xFF) / 255.0f
                val b = (px and 0xFF) / 255.0f
                byteBuffer.putFloat(r)
                byteBuffer.putFloat(g)
                byteBuffer.putFloat(b)
            }
        }
        return byteBuffer
    }

    private fun getFaceEmbedding(bitmap: Bitmap): FloatArray {
        val embedding = Array(1) { FloatArray(EMBEDDING_SIZE) }
        interpreter.run(preprocessImage(bitmap), embedding)
        return embedding[0]
    }

    private fun euclideanDistance(emb1: FloatArray, emb2: FloatArray): Float {
        var sum = 0f
        for (i in emb1.indices) {
            val diff = emb1[i] - emb2[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }

    fun compareFaces(context: Context, bitmap1: Bitmap, bitmap2: Bitmap, callback: (Boolean) -> Unit) {
        init(context)

        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
        val detector = FaceDetection.getClient(options)

        // Detect first face
        detector.process(InputImage.fromBitmap(bitmap1, 0))
            .addOnSuccessListener { faces1 ->
                detector.process(InputImage.fromBitmap(bitmap2, 0))
                    .addOnSuccessListener { faces2 ->
                        if (faces1.isNotEmpty() && faces2.isNotEmpty()) {
                            val crop1 = cropFace(bitmap1, faces1[0].boundingBox)
                            val crop2 = cropFace(bitmap2, faces2[0].boundingBox)
                            val emb1 = getFaceEmbedding(crop1)
                            val emb2 = getFaceEmbedding(crop2)
                            val distance = euclideanDistance(emb1, emb2)
                            callback(distance < DISTANCE_THRESHOLD)
                        } else {
                            callback(false)
                        }
                    }
            }
    }

    private fun cropFace(bitmap: Bitmap, rect: Rect): Bitmap {
        val left = rect.left.coerceAtLeast(0)
        val top = rect.top.coerceAtLeast(0)
        val width = rect.width().coerceAtMost(bitmap.width - left)
        val height = rect.height().coerceAtMost(bitmap.height - top)
        return Bitmap.createBitmap(bitmap, left, top, width, height)
    }
}