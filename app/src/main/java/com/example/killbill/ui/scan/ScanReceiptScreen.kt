package com.example.killbill.ui.scan

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanReceiptScreen(
    onImageCropped: (Uri) -> Unit,
    onCancelled: () -> Unit
) {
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
            cropLauncher.launch(
                CropImageContractOptions(
                    uri = null, // This will use the camera
                    cropImageOptions = CropImageOptions().apply {
                        cropMenuCropButtonTitle = "Ok"
                        activityTitle = "Crop Receipt"
                    }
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
