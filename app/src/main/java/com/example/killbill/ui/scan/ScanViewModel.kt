package com.example.killbill.ui.scan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.google.android.gms.tasks.Tasks.await
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun getRecognizedText(uri: Uri): String {
        return try {
            val image = InputImage.fromFilePath(getApplication(), uri)
            val result = recognizer.process(image).await()
            result?.text ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}