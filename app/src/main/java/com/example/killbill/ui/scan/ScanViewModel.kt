package com.example.killbill.ui.scan

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val TAG = "ScanViewModel"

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
    suspend fun getRecognizedText(uri: Uri, overlapPercentage: Float): String {
        return try {
            val image = InputImage.fromBitmap(preprocessImage(uri), 0)
            val result = recognizer.process(image).await()

            Log.d(TAG, "CALC WITH PERCENTAGE: $overlapPercentage")
            
           val lines = result.textBlocks.flatMap { it.lines };
            Log.d(TAG, "LINES")
            for (line in lines) {
                Log.d(TAG, "|: ${line.text}")
            }
            
            val visualRows = groupIntoVisualRows(lines, overlapPercentage)
            Log.d(TAG, "VISUAL ROWS")
            for (line in visualRows) {
                Log.d(TAG, "-")
                for (inline in line.lines) {
                    Log.d(TAG, "   |: ${inline.text}")
                }
            }
            
            // Sort rows top → bottom
            val orderedRows = visualRows.sortedBy {
                it.lines.minOf { line -> line.boundingBox!!.top }
            }

            Log.d(TAG, "ORDERED ROWS")
            for (line in orderedRows) {
                Log.d(TAG, "-")
                for (inline in line.lines) {
                    Log.d(TAG, "   |: ${inline.text}")
                }
            }

            // Sort inside each row left → right
             val finalText = orderedRows.joinToString("\n") { row ->
                row.lines
                    .sortedBy { it.boundingBox!!.left }
                    .joinToString(" ") { it.text }
            }

            Log.d(TAG, "FINAL LINES")
            for (line in finalText.lines()) {
                Log.d(TAG, "|: $line")
            }
            
            
            return finalText


        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    fun groupIntoVisualRows(lines: List<Text.Line>, overlapPercentage: Float): List<VisualLine> {
        val sorted = lines.sortedBy { it.boundingBox?.top ?: Int.MAX_VALUE }
        val rows = mutableListOf<VisualLine>()

        for (line in sorted) {
            val box = line.boundingBox ?: continue

            val row = rows.firstOrNull { existing ->
                val refBox = existing.lines.first().boundingBox!!
                verticalOverlapRatio(box, refBox) >= overlapPercentage
            }

            if (row != null) {
                row.lines.add(line)
            } else {
                rows.add(VisualLine(mutableListOf(line)))
            }
        }

        return rows
    }


    data class VisualLine(
        val lines: MutableList<Text.Line> = mutableListOf()
    )
    
    fun verticalOverlapRatio(a: Rect, b: Rect): Float {
        val overlap =
            min(a.bottom, b.bottom) - max(a.top, b.top)

        if (overlap <= 0) return 0f

        val minHeight = min(a.height(), b.height())
        return overlap.toFloat() / minHeight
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
