package com.example.espritapplication.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.R
import com.example.espritapplication.ui.theme.*

/**
 * Reusable Status Pill Badge ("Validée", "En attente", "Refusée", "Nettoyage", etc.)
 */
@Composable
fun StatusBadge(
    text: String,
    backgroundColor: Color = GreenLightBg,
    textColor: Color = GreenPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

/**
 * 2x2 Grid Stat Card for Dashboard ("Points cumulés", "Activités réalisées", "Classement actuel", "Signalements validés")
 */
@Composable
fun StatCard(
    icon: ImageVector,
    iconBgColor: Color = GreenLightBg,
    iconTint: Color = GreenPrimary,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextMuted
            )
        }
    }
}

/**
 * Horizontal filter chips container ("Toutes", "Nettoyage", "Biodiversité", "Sensibilisation", etc.)
 */
@Composable
fun FilterChipRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEach { category ->
            val isSelected = selectedCategory.lowercase() == category.lowercase()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) GreenPrimary else Color.White)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) GreenPrimary else CardBorderColor,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TextPrimary
                )
            }
        }
    }
}

/**
 * Thematic Banner Header Image for Incident Reports & Activities matching text content!
 */
@Composable
fun CardImageBanner(
    title: String,
    category: String = "",
    overrideImageResId: Int? = null,
    height: Dp = 150.dp,
    modifier: Modifier = Modifier
) {
    val (drawableRes, iconVector, badgeLabel) = remember(title, category, overrideImageResId) {
        if (overrideImageResId != null && overrideImageResId != 0) {
            val icon = when {
                title.contains("toilettes", ignoreCase = true) || title.contains("fuite", ignoreCase = true) -> Icons.Outlined.WaterDrop
                title.contains("salle", ignoreCase = true) || title.contains("classe", ignoreCase = true) -> Icons.Outlined.CleaningServices
                title.contains("cour", ignoreCase = true) -> Icons.Outlined.Delete
                title.contains("jardin", ignoreCase = true) -> Icons.Outlined.Park
                title.contains("poubelle", ignoreCase = true) -> Icons.Outlined.DeleteSweep
                else -> Icons.Default.Eco
            }
            Triple(overrideImageResId, icon, "Signalement Campus")
        } else {
            val titleLower = title.lowercase()
            when {
                titleLower.contains("toilettes") || titleLower.contains("fuite") || titleLower.contains("eau") -> Triple(
                    R.drawable.fuite_toilettes_png,
                    Icons.Outlined.WaterDrop,
                    "Eau & Plomberie"
                )
                titleLower.contains("salle") || titleLower.contains("classe") -> Triple(
                    R.drawable.salle_classe_png,
                    Icons.Outlined.CleaningServices,
                    "Propreté Salle"
                )
                titleLower.contains("cour") -> Triple(
                    R.drawable.plastique,
                    Icons.Outlined.Delete,
                    "Nettoyage Cour"
                )
                titleLower.contains("jardin") -> Triple(
                    R.drawable.green,
                    Icons.Outlined.Park,
                    "Espaces Verts"
                )
                titleLower.contains("poubelle") || titleLower.contains("tri") -> Triple(
                    R.drawable.poubelles_pleines_png,
                    Icons.Outlined.DeleteSweep,
                    "Gestion Déchets"
                )
                titleLower.contains("jardinage") || titleLower.contains("compost") -> Triple(
                    R.drawable.green,
                    Icons.Outlined.Yard,
                    "Biodiversité & Jardin"
                )
                titleLower.contains("climat") || titleLower.contains("fresque") -> Triple(
                    R.drawable.climat,
                    Icons.Outlined.Public,
                    "Climat & Sensibilisation"
                )
                else -> Triple(
                    R.drawable.cour_dechets_png,
                    Icons.Default.Eco,
                    "ÉcoCampus Action"
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Badge tag
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeLabel,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Small 56dp Thumbnail matching text content for Participations list items!
 */
@Composable
fun CardItemThumbnail(
    title: String,
    category: String = "",
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val drawableRes = remember(title, category) {
        val titleLower = title.lowercase()
        when {
            titleLower.contains("fuite") || titleLower.contains("toilettes") -> R.drawable.fuite_toilettes_png
            titleLower.contains("salle") || titleLower.contains("classe") -> R.drawable.salle_classe_png
            titleLower.contains("cour") -> R.drawable.plastique
            titleLower.contains("jardin") -> R.drawable.green
            titleLower.contains("poubelle") || titleLower.contains("tri") -> R.drawable.poubelles_pleines_png
            titleLower.contains("jardinage") || titleLower.contains("compost") -> R.drawable.green
            titleLower.contains("climat") || titleLower.contains("fresque") -> R.drawable.climat
            else -> R.drawable.cour_dechets_png
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
