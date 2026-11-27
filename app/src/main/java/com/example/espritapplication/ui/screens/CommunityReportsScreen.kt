package com.example.espritapplication.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.espritapplication.ui.theme.*

data class FirestoreReport(
    val id: String = "",
    val titre: String = "",
    val description: String = "",
    val lieu: String = "",
    val date: String = "",
    val nomEtudiant: String = "",
    val userId: String = "",
    val statut: String = "EN_ATTENTE",
    val photoBase64: String = ""
)

@Composable
fun CommunityReportsScreen() {
    var reportsList by remember { mutableStateOf<List<FirestoreReport>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = FirebaseFirestore.getInstance()
            .collection("signalements")
            .orderBy("dateCreationMillis", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error == null && snapshot != null) {
                    val list = snapshot.documents.map { doc ->
                        FirestoreReport(
                            id = doc.id,
                            titre = doc.getString("titre") ?: "",
                            description = doc.getString("description") ?: "",
                            lieu = doc.getString("lieu") ?: "",
                            date = doc.getString("date") ?: "",
                            nomEtudiant = doc.getString("nomEtudiant") ?: "Étudiant",
                            userId = doc.getString("userId") ?: "",
                            statut = doc.getString("statut") ?: "EN_ATTENTE",
                            photoBase64 = doc.getString("photoBase64") ?: ""
                        )
                    }
                    reportsList = list
                }
            }
        onDispose {
            listener.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "COMMUNAUTÉ",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Signalements des étudiants",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Suivez les signalements partagés par tous les étudiants en temps réel.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else if (reportsList.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucun signalement pour le moment",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            reportsList.forEach { report ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        if (report.photoBase64.isNotEmpty()) {
                            val imageBytes = remember(report.photoBase64) {
                                try {
                                    Base64.decode(report.photoBase64, Base64.DEFAULT)
                                } catch (e: Exception) {
                                    null
                                }
                            }
                            if (imageBytes != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                ) {
                                    AsyncImage(
                                        model = imageBytes,
                                        contentDescription = report.titre,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (report.statut == "VALIDE") GreenLightBg else GoldLightBg
                                ) {
                                    Text(
                                        text = if (report.statut == "VALIDE") "Validé" else "En attente",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (report.statut == "VALIDE") GreenPrimary else GoldAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "Par ${report.nomEtudiant} · ${report.date}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = report.titre,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = report.description,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = report.lieu,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
