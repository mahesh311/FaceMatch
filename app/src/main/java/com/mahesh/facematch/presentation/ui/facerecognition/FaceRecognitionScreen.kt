package com.mahesh.facematch.presentation.ui.facerecognition

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.mahesh.facematch.R
import com.mahesh.facematch.presentation.utils.FaceComparisonUtil
import com.mahesh.facematch.presentation.utils.FaceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun FaceRecognitionScreen(croppedFaceImagePath: String) {
    val tag = "FaceRecognitionScreen"

    val context = LocalContext.current
    var galleryImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var imageUri by remember { mutableStateOf("".toUri()) }

    Log.d(tag, "FaceRecognitionScreen:croppedFaceImagePath =  $croppedFaceImagePath")
    val croppedFaceBitmap: Bitmap? =
        FaceUtils().uriToBitmap(LocalContext.current, Uri.fromFile(File(croppedFaceImagePath)))

    // Process image in background
    LaunchedEffect(imageUri) {
        try {
            isLoading = true

            if (croppedFaceBitmap == null) {
                errorMessage = context.getString(R.string.error_processing_captured_image)
                return@LaunchedEffect
            }

            if (imageUri.toString().isNotEmpty()) {
                Log.d(tag, "FaceRecognitionScreen: imageUri = $imageUri")
                val bitmap = withContext(Dispatchers.IO) {
                    FaceUtils().uriToCorrectedBitmap(context, imageUri)
                }
                galleryImageBitmap = bitmap

                galleryImageBitmap?.let {
                    FaceComparisonUtil.compareFaces(
                        context,
                        croppedFaceBitmap,
                        it
                    ) { isSame ->
                        if (isSame) {
                            Log.d(tag, "Faces are MATCHING")
                            errorMessage = context.getString(R.string.faces_matching)
                        } else {
                            Log.d(tag, "Faces are DIFFERENT")
                            errorMessage = context.getString(R.string.faces_different)
                        }
                        isLoading = false
                    }
                }
            } else {
                isLoading = false
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: context.getString(R.string.error_processing_image)
            e.printStackTrace()
            isLoading = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            Log.d(tag, "FaceRecognitionScreen: uri = $uri")
            uri?.let {
                errorMessage = null
                galleryImageBitmap = null
                imageUri = uri
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Display cropped face
        Text(stringResource(R.string.your_face))
        croppedFaceBitmap?.let {
            Image(
                bitmap = croppedFaceBitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.cropped_face_desc),
                modifier = Modifier.size(200.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gallery selection button
        Button(
            onClick = { galleryLauncher.launch("image/*") },
            enabled = !isLoading
        ) {
            Text(if (isLoading) stringResource(R.string.processing) else stringResource(R.string.select_image_from_gallery))
        }

        // Display selected image
        galleryImageBitmap?.let { bitmap ->
            Text(stringResource(R.string.selected_image))
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.selected_from_gallery),
                modifier = Modifier.size(200.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Show error if any
        errorMessage?.let { message ->
            Text(text = message, color = Color.Red)
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.LightGray.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color.Blue,
                strokeWidth = 4.dp
            )
        }
    }
}