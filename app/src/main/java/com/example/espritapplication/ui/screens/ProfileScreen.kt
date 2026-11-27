package com.example.espritapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.espritapplication.data.model.Student
import com.example.espritapplication.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    student: Student,
    onSaveProfile: (firstName: String, lastName: String, email: String, phone: String, formation: String, bloc: String, bio: String) -> Unit
) {
    val context = LocalContext.current
    var firstName by remember(student) { mutableStateOf(student.firstName) }
    var lastName by remember(student) { mutableStateOf(student.lastName) }
    var email by remember(student) { mutableStateOf(student.email) }
    var phone by remember(student) { mutableStateOf(student.phone) }
    var formation by remember(student) { mutableStateOf(student.formation) }
    var bloc by remember(student) { mutableStateOf(student.blocReference) }
    var bio by remember(student) { mutableStateOf(student.bio) }

    var formationExpanded by remember { mutableStateOf(false) }
    val formationOptions = listOf("3A Informatique", "4A Data Science", "4A Cybersécurité", "5A Génie logiciel")

    var blocExpanded by remember { mutableStateOf(false) }
    val blocOptions = listOf("Bloc A", "Bloc B", "Bloc C", "Bloc D")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "SEMESTRE PRINTEMPS 2025",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Mon profil",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Gérez vos informations et vos préférences.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Informations personnelles",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Field Prénom
                Text("Prénom", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                // Field Nom
                Text("Nom", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                // Field Email
                Text("Adresse e-mail", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                // Field Téléphone
                Text("Téléphone", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                // Dropdown Formation
                Text("Formation", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                ExposedDropdownMenuBox(
                    expanded = formationExpanded,
                    onExpandedChange = { formationExpanded = !formationExpanded },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)
                ) {
                    OutlinedTextField(
                        value = formation,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = formationExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = formationExpanded,
                        onDismissRequest = { formationExpanded = false }
                    ) {
                        formationOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    formation = option
                                    formationExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Bloc de référence
                Text("Bloc de référence", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                ExposedDropdownMenuBox(
                    expanded = blocExpanded,
                    onExpandedChange = { blocExpanded = !blocExpanded },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)
                ) {
                    OutlinedTextField(
                        value = bloc,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = blocExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = blocExpanded,
                        onDismissRequest = { blocExpanded = false }
                    ) {
                        blocOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    bloc = option
                                    blocExpanded = false
                                }
                            )
                        }
                    }
                }

                // Textarea À propos
                Text("À propos", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    modifier = Modifier.fillMaxWidth().height(100.dp).padding(top = 4.dp, bottom = 20.dp),
                    shape = RoundedCornerShape(14.dp)
                )

                // Save button
                Button(
                    onClick = {
                        onSaveProfile(firstName, lastName, email, phone, formation, bloc, bio)
                        Toast.makeText(context, "Modifications enregistrées avec succès !", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Text(
                        text = "Enregistrer les modifications",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
