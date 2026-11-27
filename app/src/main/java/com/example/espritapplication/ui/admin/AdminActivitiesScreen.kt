package com.example.espritapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.espritapplication.data.model.ActivityItem
import com.example.espritapplication.data.model.Category
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminActivitiesScreen(
    activities: List<ActivityItem>,
    onAddActivity: (ActivityItem) -> Unit,
    onUpdateActivity: (ActivityItem) -> Unit,
    onDeleteActivity: (id: String) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var activityToEdit by remember { mutableStateOf<ActivityItem?>(null) }
    var activityToDelete by remember { mutableStateOf<ActivityItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "GESTION DES ACTIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Actions écologiques",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Créez, modifiez ou supprimez les événements écologiques d'Esprit.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showAddDialog = true },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            modifier = Modifier.height(44.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ajouter une action", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (activities.isEmpty()) {
                    Text(
                        text = "Aucune action écologique enregistrée.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    activities.forEachIndexed { index, item ->
                        val remaining = (item.maxPlaces - item.currentPlaces).coerceAtLeast(0)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                                Text("${item.category.name} · +${item.points} pts", fontSize = 12.sp, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                                Text("${item.date} · ${item.time} · ${item.location}", fontSize = 11.sp, color = TextSecondary)
                                Text("Places: ${item.currentPlaces} réservées sur ${item.maxPlaces} ($remaining restantes)", fontSize = 11.sp, color = if (remaining == 0) RedBadgeText else TextMuted, fontWeight = FontWeight.Medium)
                            }

                            Row {
                                IconButton(onClick = { activityToEdit = item }) {
                                    Icon(Icons.Default.Edit, "Modifier", tint = GreenPrimary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { activityToDelete = item }) {
                                    Icon(Icons.Default.Delete, "Supprimer", tint = RedBadgeText, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (index < activities.size - 1) {
                            HorizontalDivider(color = CardBorderColor, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Add / Edit Dialog with mandatory "Nombre de places"
    if (showAddDialog || activityToEdit != null) {
        val isEdit = activityToEdit != null
        val currentItem = activityToEdit

        var title by remember { mutableStateOf(currentItem?.title ?: "") }
        var description by remember { mutableStateOf(currentItem?.description ?: "") }
        var pointsText by remember { mutableStateOf(currentItem?.points?.toString() ?: "100") }
        var dateText by remember { mutableStateOf(currentItem?.date ?: "30 juin 2025") }
        var timeText by remember { mutableStateOf(currentItem?.time ?: "09:00 – 12:00") }
        var locationText by remember { mutableStateOf(currentItem?.location ?: "Bloc A — cour") }
        var maxPlacesText by remember { mutableStateOf(currentItem?.maxPlaces?.toString() ?: "20") }
        var errorMessage by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddDialog = false; activityToEdit = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = if (isEdit) "Modifier l'action" else "Ajouter une action écologique",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = RedBadgeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Text("Titre", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMessage = "" },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Description", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; errorMessage = "" },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Points attribués", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = pointsText,
                        onValueChange = { pointsText = it; errorMessage = "" },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Field: Nombre de places (Capacité Max)
                    Text("Nombre de places (Capacité max)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = maxPlacesText,
                        onValueChange = { maxPlacesText = it; errorMessage = "" },
                        placeholder = { Text("ex: 20", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Lieu", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    OutlinedTextField(
                        value = locationText,
                        onValueChange = { locationText = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false; activityToEdit = null }) {
                            Text("Annuler", color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val maxP = maxPlacesText.toIntOrNull()
                                if (maxP == null || maxP <= 0) {
                                    errorMessage = "Veuillez saisir un nombre de places valide."
                                    return@Button
                                }

                                if (isEdit && currentItem != null && maxP < currentItem.currentPlaces) {
                                    errorMessage = "La capacité ne peut pas être inférieure au nombre de places déjà réservées (${currentItem.currentPlaces})."
                                    return@Button
                                }

                                val pts = pointsText.toIntOrNull() ?: 100
                                val newAct = ActivityItem(
                                    id = currentItem?.id ?: "act_${System.currentTimeMillis()}",
                                    title = title,
                                    description = description,
                                    category = Category.NETTOYAGE,
                                    points = pts,
                                    date = dateText,
                                    time = timeText,
                                    location = locationText,
                                    currentPlaces = currentItem?.currentPlaces ?: 0,
                                    maxPlaces = maxP
                                )

                                if (isEdit) {
                                    onUpdateActivity(newAct)
                                    Toast.makeText(context, "Action modifiée avec succès !", Toast.LENGTH_SHORT).show()
                                } else {
                                    onAddActivity(newAct)
                                    Toast.makeText(context, "Nouvelle action ajoutée !", Toast.LENGTH_SHORT).show()
                                }
                                showAddDialog = false
                                activityToEdit = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Enregistrer", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    activityToDelete?.let { item ->
        ConfirmDeleteDialog(
            itemTitle = item.title,
            onDismiss = { activityToDelete = null },
            onConfirm = {
                onDeleteActivity(item.id)
                Toast.makeText(context, "Action supprimée !", Toast.LENGTH_SHORT).show()
                activityToDelete = null
            }
        )
    }
}
