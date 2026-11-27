package com.example.espritapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.data.model.IncidentReport
import com.example.espritapplication.data.model.ReportStatus
import com.example.espritapplication.ui.components.FilterChipRow
import com.example.espritapplication.ui.components.StatusBadge
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminReportsScreen(
    reports: List<IncidentReport>,
    onAcceptReport: (id: String) -> Unit,
    onRejectReport: (id: String) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("En attente") }

    val filteredList = remember(selectedFilter, reports) {
        when (selectedFilter.lowercase()) {
            "en attente" -> reports.filter { it.status == ReportStatus.EN_ATTENTE }
            "acceptés" -> reports.filter { it.status == ReportStatus.VALIDE }
            "refusés" -> reports.filter { it.status == ReportStatus.REFUSE }
            else -> reports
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
            text = "MODÉRATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Traiter les signalements",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "L'acceptation d'un signalement l'ajoute automatiquement à la liste des actions écologiques.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        FilterChipRow(
            categories = listOf("Toutes", "En attente", "Acceptés", "Refusés"),
            selectedCategory = selectedFilter,
            onCategorySelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucun signalement en attente.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                } else {
                    filteredList.forEachIndexed { index, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Signalé par: ${item.studentName} · ${item.date}",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                when (item.status) {
                                    ReportStatus.VALIDE -> StatusBadge("Accepté", GreenLightBg, GreenPrimary)
                                    ReportStatus.EN_ATTENTE -> StatusBadge("En attente", GoldLightBg, GoldAccent)
                                    ReportStatus.REFUSE -> StatusBadge("Refusé", Color(0xFFFEE2E2), RedBadgeText)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(text = item.description, fontSize = 12.sp, color = TextSecondary)
                            Text(text = "Lieu: ${item.location}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                            if (item.adminNote.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Note admin: ${item.adminNote}",
                                    fontSize = 11.sp,
                                    color = GreenPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (item.status == ReportStatus.EN_ATTENTE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onAcceptReport(item.id)
                                            Toast.makeText(context, "Signalement accepté et ajouté aux actions écologiques !", Toast.LENGTH_LONG).show()
                                        },
                                        modifier = Modifier.weight(1f).height(40.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                                    ) {
                                        Text("Accepter (+ Action)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    Button(
                                        onClick = {
                                            onRejectReport(item.id)
                                            Toast.makeText(context, "Signalement refusé.", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f).height(40.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RedBadgeText)
                                    ) {
                                        Text("Refuser", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }

                        if (index < filteredList.size - 1) {
                            HorizontalDivider(color = CardBorderColor, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
