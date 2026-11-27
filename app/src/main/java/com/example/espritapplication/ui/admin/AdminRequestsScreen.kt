package com.example.espritapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import com.example.espritapplication.data.model.Participation
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.ui.components.FilterChipRow
import com.example.espritapplication.ui.components.StatusBadge
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminRequestsScreen(
    participations: List<Participation>,
    onUpdateStatus: (id: String, status: ParticipationStatus) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("En attente") }

    val filteredList = remember(selectedFilter, participations) {
        when (selectedFilter.lowercase()) {
            "en attente" -> participations.filter { it.status == ParticipationStatus.EN_ATTENTE }
            "validées" -> participations.filter { it.status == ParticipationStatus.VALIDE }
            "refusées" -> participations.filter { it.status == ParticipationStatus.REFUSE }
            else -> participations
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
            text = "Demandes de participation",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Validez, refusez ou mettez en attente les demandes des étudiants.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filter Chips
        FilterChipRow(
            categories = listOf("Toutes", "En attente", "Validées", "Refusées"),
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
                            text = "Aucune demande en attente.",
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
                                        text = item.studentName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = item.studentEmail,
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                when (item.status) {
                                    ParticipationStatus.VALIDE -> StatusBadge("Validée", GreenLightBg, GreenPrimary)
                                    ParticipationStatus.EN_ATTENTE -> StatusBadge("En attente", GoldLightBg, GoldAccent)
                                    ParticipationStatus.REFUSE -> StatusBadge("Refusée", Color(0xFFFEE2E2), RedBadgeText)
                                    else -> {}
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Action: ${item.activityTitle}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "Lieu: ${item.location} · Date: ${item.date} · Points: +${item.points} pts",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (item.status == ParticipationStatus.EN_ATTENTE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onUpdateStatus(item.id, ParticipationStatus.VALIDE)
                                            Toast.makeText(context, "Demande acceptée avec succès !", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f).height(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Valider", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    Button(
                                        onClick = {
                                            onUpdateStatus(item.id, ParticipationStatus.REFUSE)
                                            Toast.makeText(context, "Demande refusée.", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f).height(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RedBadgeText),
                                        contentPadding = PaddingValues(0.dp)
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
