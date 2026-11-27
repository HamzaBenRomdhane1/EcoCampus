package com.example.espritapplication.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ReportPhotoHelper {
    suspend fun saveCompressedPhotoToInternalStorage(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(sourceUri) ?: return@withContext null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            val maxDimension = 1280
            val width = originalBitmap.width
            val height = originalBitmap.height
            val ratio = width.toFloat() / height.toFloat()

            val targetWidth: Int
            val targetHeight: Int
            if (width > height) {
                targetWidth = maxDimension.coerceAtMost(width)
                targetHeight = (targetWidth / ratio).toInt()
            } else {
                targetHeight = maxDimension.coerceAtMost(height)
                targetWidth = (targetHeight * ratio).toInt()
            }

            val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            val reportsDir = File(context.filesDir, "signalements")
            if (!reportsDir.exists()) {
                reportsDir.mkdirs()
            }

            val fileName = "report_${UUID.randomUUID()}.jpg"
            val photoFile = File(reportsDir, fileName)

            val outputStream = FileOutputStream(photoFile)
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()

            originalBitmap.recycle()
            if (resizedBitmap != originalBitmap) {
                resizedBitmap.recycle()
            }

            photoFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
