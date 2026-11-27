package com.example.espritapplication.ui.admin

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.data.model.Participation
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.ui.components.FilterChipRow
import com.example.espritapplication.ui.components.StatusBadge
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminParticipationsScreen(
    participations: List<Participation>
) {
    var selectedFilter by remember { mutableStateOf("Toutes") }

    val filteredList = remember(selectedFilter, participations) {
        when (selectedFilter.lowercase()) {
            "en attente" -> participations.filter { it.status == ParticipationStatus.EN_ATTENTE }
            "validée" -> participations.filter { it.status == ParticipationStatus.VALIDE }
            "refusée" -> participations.filter { it.status == ParticipationStatus.REFUSE }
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
            text = "CONSULTATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Toutes les participations",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Consultez l'historique global des participations aux actions écologiques.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        FilterChipRow(
            categories = listOf("Toutes", "En attente", "Validée", "Refusée"),
            selectedCategory = selectedFilter,
            onCategorySelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (filteredList.isEmpty()) {
                    Text(
                        text = "Aucune participation ne correspond au filtre sélectionné.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    filteredList.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.studentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${item.activityTitle} (${item.category})",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${item.date} · ${item.location}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                when (item.status) {
                                    ParticipationStatus.VALIDE -> StatusBadge("Validée", GreenLightBg, GreenPrimary)
                                    ParticipationStatus.EN_ATTENTE -> StatusBadge("En attente", GoldLightBg, GoldAccent)
                                    ParticipationStatus.REFUSE -> StatusBadge("Refusée", Color(0xFFFEE2E2), RedBadgeText)
                                    else -> {}
                                }
                            }

                            Text(
                                text = "+${item.points} pts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GreenPrimary
                            )
                        }

                        if (index < filteredList.size - 1) {
                            HorizontalDivider(color = CardBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
