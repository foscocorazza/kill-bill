package com.example.killbill.ui.scan

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun getRecognizedTextTopToBottom(uri: Uri): String {
        return try {
            val image = InputImage.fromBitmap(preprocessImage(uri), 0)
            val result = recognizer.process(image).await()
            result?.text ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
    suspend fun getRecognizedText(uri: Uri, rowTolerance: Int): String {
        return try {
            val image = InputImage.fromBitmap(preprocessImage(uri), 0)
            val result = recognizer.process(image).await()

           // val rowTolerance = 12

            val lines = result.textBlocks
                .flatMap { it.lines }

            val sortedLines = lines.sortedWith { a, b ->
                val boxA = a.boundingBox ?: return@sortedWith 0
                val boxB = b.boundingBox ?: return@sortedWith 0

                val dy = kotlin.math.abs(boxA.top - boxB.top)

                if (dy < rowTolerance) {
                    boxA.left - boxB.left
                } else {
                    boxA.top - boxB.top
                }
            }

            sortedLines.joinToString("\n") { it.text }

        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }


    private fun preprocessImage(uri: Uri): Bitmap {
        val originalBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(getApplication<Application>().contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(getApplication<Application>().contentResolver, uri)
        }.copy(Bitmap.Config.ARGB_8888, true)


        // Convert to grayscale to improve contrast
        val grayscaleBitmap = Bitmap.createBitmap(originalBitmap.width, originalBitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(grayscaleBitmap)
        val paint = Paint()
        val colorMatrix = ColorMatrix()
        colorMatrix.setSaturation(0f)
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(originalBitmap, 0f, 0f, paint)

        return grayscaleBitmap
    }
}
