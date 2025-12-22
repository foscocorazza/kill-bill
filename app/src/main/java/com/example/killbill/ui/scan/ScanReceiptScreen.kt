package com.example.killbill.ui.scan

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.example.killbill.data.ImageSourceManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanReceiptScreen(
    onImageCropped: (Uri) -> Unit,
    onCancelled: () -> Unit
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    val cropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { onImageCropped(it) }
        } else {
            // Handle crop cancellation
            onCancelled()
        }
    }

    if (cameraPermissionState.status.isGranted) {
        // Permission is granted, launch the cropper immediately.
        LaunchedEffect(Unit) {
            val imageSource = ImageSourceManager.getImageSource(context)
            val cropOptions = CropImageOptions().apply {
                cropMenuCropButtonTitle = "Ok"
                activityTitle = "Crop Receipt"
            }
            when (imageSource) {
                ImageSourceManager.SOURCE_CAMERA -> {
                    cropOptions.imageSourceIncludeCamera = true
                    cropOptions.imageSourceIncludeGallery = false
                }
                ImageSourceManager.SOURCE_GALLERY -> {
                    cropOptions.imageSourceIncludeCamera = false
                    cropOptions.imageSourceIncludeGallery = true
                }
                else -> {
                    cropOptions.imageSourceIncludeCamera = true
                    cropOptions.imageSourceIncludeGallery = true
                }
            }
            cropLauncher.launch(
                CropImageContractOptions(
                    uri = null, // This will use the camera or gallery
                    cropImageOptions = cropOptions
                )
            )
        }
    } else {
        // Permission is not granted, request it.
        // The LaunchedEffect will re-run when the permission state changes.
        LaunchedEffect(Unit) {
            cameraPermissionState.launchPermissionRequest()
        }
    }
}
