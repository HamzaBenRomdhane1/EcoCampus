package com.example.espritapplication.ui.screens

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
import com.example.espritapplication.ui.components.CardItemThumbnail
import com.example.espritapplication.ui.components.FilterChipRow
import com.example.espritapplication.ui.components.StatusBadge
import com.example.espritapplication.ui.theme.*

@Composable
fun ParticipationsScreen(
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
            text = "SEMESTRE PRINTEMPS 2025",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Mes participations",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Suivez toutes vos demandes et activités validées.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Filter Chips
        FilterChipRow(
            categories = listOf("Toutes", "En attente", "Validée", "Refusée"),
            selectedCategory = selectedFilter,
            onCategorySelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Card Container for list items
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucune participation pour le moment.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                } else {
                    filteredList.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CardItemThumbnail(
                                title = item.activityTitle,
                                category = item.category,
                                size = 56.dp
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.activityTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.category,
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = item.date,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = item.location,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                when (item.status) {
                                    ParticipationStatus.VALIDE -> StatusBadge(
                                        text = "Validée",
                                        backgroundColor = GreenLightBg,
                                        textColor = GreenPrimary
                                    )
                                    ParticipationStatus.EN_ATTENTE -> StatusBadge(
                                        text = "En attente",
                                        backgroundColor = GoldLightBg,
                                        textColor = GoldAccent
                                    )
                                    ParticipationStatus.REFUSE -> StatusBadge(
                                        text = "Refusée",
                                        backgroundColor = Color(0xFFFEE2E2),
                                        textColor = RedBadgeText
                                    )
                                    else -> {}
                                }
                            }

                            Text(
                                text = "+${item.points} pts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GreenPrimary,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        if (index < filteredList.size - 1) {
                            HorizontalDivider(
                                color = CardBorderColor,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
