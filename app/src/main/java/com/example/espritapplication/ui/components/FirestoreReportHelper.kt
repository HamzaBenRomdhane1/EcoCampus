package com.example.espritapplication.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.util.Base64
import android.util.Log
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

object FirestoreReportHelper {
    suspend fun processAndUploadReport(
        context: Context,
        title: String,
        description: String,
        location: String,
        date: String,
        studentName: String,
        userId: String,
        imageUri: Uri?
    ) = withContext(Dispatchers.IO) {
        var base64Str = ""
        if (imageUri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
                if (inputStream != null) {
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream.close()

                    if (bitmap != null) {
                        val maxDim = 800
                        val w = bitmap.width
                        val h = bitmap.height
                        val ratio = w.toFloat() / h.toFloat()
                        val targetW: Int
                        val targetH: Int
                        if (w > h) {
                            targetW = maxDim.coerceAtMost(w)
                            targetH = (targetW / ratio).toInt()
                        } else {
                            targetH = maxDim.coerceAtMost(h)
                            targetW = (targetH * ratio).toInt()
                        }

                        val resized = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
                        var quality = 60
                        var byteArray: ByteArray
                        do {
                            val stream = ByteArrayOutputStream()
                            resized.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                            byteArray = stream.toByteArray()
                            stream.close()
                            if (byteArray.size > 500 * 1024 && quality > 10) {
                                quality -= 10
                            } else {
                                break
                            }
                        } while (quality > 10)

                        base64Str = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                        Log.d("EcoPhoto", "Taille du Base64: ${base64Str.length} caractères")
                        if (bitmap != resized) bitmap.recycle()
                        resized.recycle()
                    }
                }
            } catch (e: Exception) {
                Log.d("EcoPhoto", "Erreur traitement image: ${e.message}")
            }
        }

        val reportData = hashMapOf(
            "titre" to title,
            "description" to description,
            "lieu" to location,
            "date" to date,
            "nomEtudiant" to studentName,
            "userId" to userId,
            "statut" to "EN_ATTENTE",
            "photoBase64" to base64Str,
            "dateCreationMillis" to System.currentTimeMillis()
        )

        Log.d("EcoPhoto", "Début de l'envoi du signalement vers Firestore...")
        try {
            FirebaseFirestore.getInstance()
                .collection("signalements")
                .add(reportData)
                .addOnSuccessListener {
                    Log.d("EcoPhoto", "Signalement envoyé avec succès")
                    with(context) {
                        Handler(mainLooper).post {
                            Toast.makeText(this, "Signalement envoyé avec sa photo", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.d("EcoPhoto", "Échec de l'envoi : ${e.message}")
                    with(context) {
                        Handler(mainLooper).post {
                            Toast.makeText(this, "Échec de l'envoi : ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
        } catch (e: Exception) {
            Log.d("EcoPhoto", "Échec de l'envoi : ${e.message}")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Échec de l'envoi : ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
