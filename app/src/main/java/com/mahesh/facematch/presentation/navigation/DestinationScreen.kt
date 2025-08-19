package com.mahesh.facematch.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class DestinationScreen {

    @Serializable
    data object HomeScreen : DestinationScreen()

    @Serializable
    data object ClickPhotoScreen : DestinationScreen()

    @Serializable
    data class FaceRecognitionScreen(val imagePath: String) : DestinationScreen()
}