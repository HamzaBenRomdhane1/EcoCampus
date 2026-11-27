package com.example.espritapplication.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.espritapplication.ui.theme.*
import java.io.File

@Composable
fun NewReportDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, location: String, description: String, imageUri: String?) -> Unit
) {
    val context = LocalContext.current

    var title by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("Bloc A — cour") }
    var description by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    var photoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var tempCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val photoUri = remember(photoUriString) { photoUriString?.let { Uri.parse(it) } }

    fun createTempPictureUri(ctx: Context): Uri {
        val imageFile = File.createTempFile("captured_report_", ".jpg", ctx.externalCacheDir)
        return FileProvider.getUriForFile(
            ctx,
            "${ctx.packageName}.fileprovider",
            imageFile
        )
    }

    // Camera TakePicture launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUriString != null) {
            photoUriString = tempCameraUriString
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = createTempPictureUri(context)
            tempCameraUriString = uri.toString()
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(
                context,
                "La permission caméra est nécessaire pour prendre une photo.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Gallery GetContent launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUriString = uri.toString()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Signaler un problème",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Aidez-nous à garder le campus Esprit propre et sécurisé.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Text(text = "Titre du problème", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMessage = "" },
                    placeholder = { Text("ex: Fuite d'eau, Poubelle cassée...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(text = "Emplacement / Bloc", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = { Text("ex: Bloc B — entrée principale", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(text = "Description détaillée", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMessage = "" },
                    placeholder = { Text("Décrivez le problème constaté...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth().height(90.dp).padding(top = 4.dp, bottom = 14.dp),
                    shape = RoundedCornerShape(12.dp)
                )

                // Photo Attachment Section
                Text(text = "Photo du problème (optionnel)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                Spacer(modifier = Modifier.height(6.dp))

                if (photoUri != null) {
                    // Image Preview Card (Height ~180dp, ContentScale.Crop, Rounded corners 16dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Aperçu de la photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons: Reprendre / Supprimer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasPermission) {
                                    val uri = createTempPictureUri(context)
                                    tempCameraUriString = uri.toString()
                                    cameraLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorderColor),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp), tint = GreenPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reprendre", fontSize = 12.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { photoUriString = null },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = RedBadgeText)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Supprimer", fontSize = 12.sp, color = RedBadgeText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    // Action Buttons: Prendre une photo & Choisir dans la galerie
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasPermission) {
                                    val uri = createTempPictureUri(context)
                                    tempCameraUriString = uri.toString()
                                    cameraLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GreenPrimary),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp), tint = GreenPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Prendre une photo", fontSize = 11.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorderColor),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp), tint = TextSecondary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Galerie", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Bottom Buttons: Annuler / Soumettre
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank() || description.isBlank()) {
                                errorMessage = "Veuillez remplir tous les champs obligatoires."
                            } else {
                                onSubmit(title, location, description, photoUriString)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Soumettre", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
