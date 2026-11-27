package com.example.espritapplication.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.ui.components.StatCard
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminDashboardScreen(
    studentCount: Int,
    pendingRequestsCount: Int,
    pendingReportsCount: Int,
    activitiesCount: Int,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ESPACE ADMINISTRATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Tableau de Bord Admin",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Supervisez les activités, traitez les demandes et validez les signalements.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = GreenDarkCard)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GESTION GLOBALE D'ESPRIT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA7F3D0),
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bienvenue dans le panneau\nd'administration.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Vous avez $pendingRequestsCount demandes de participation et $pendingReportsCount signalements en attente de traitement.",
                    fontSize = 12.sp,
                    color = Color(0xFFD1FAE5)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Outlined.Group,
                title = "Étudiants inscrits",
                value = "$studentCount",
                subtitle = "Comptes actifs",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Outlined.HowToReg,
                title = "Demandes attente",
                value = "$pendingRequestsCount",
                subtitle = "À valider/refuser",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Outlined.OutlinedFlag,
                title = "Signalements",
                value = "$pendingReportsCount",
                subtitle = "En attente",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Outlined.Eco,
                title = "Actions écologiques",
                value = "$activitiesCount",
                subtitle = "Organisées",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Accès rapide aux modules",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        val modules = listOf(
            QuickModule("admin_referentiels", "Gérer les Référentiels", "Gérer les catégories d'activité et les blocs d'Esprit", Icons.Outlined.Apps),
            QuickModule("admin_students", "Consulter les étudiants", "Liste, recherche et fiches détaillées des étudiants", Icons.Outlined.Group),
            QuickModule("admin_requests", "Traiter les demandes de participation", "Valider, refuser ou mettre en attente", Icons.Outlined.HowToReg),
            QuickModule("admin_reports", "Traiter les signalements", "Accepter (convertit en action) ou refuser", Icons.Outlined.OutlinedFlag),
            QuickModule("admin_activities", "Gérer les actions écologiques", "Ajouter, modifier ou supprimer des actions", Icons.Outlined.Eco),
            QuickModule("admin_vouchers", "Gérer les bons d'achat", "Ajouter ou modifier les bons d'achat", Icons.Outlined.CardGiftcard),
            QuickModule("admin_participations", "Consulter toutes les participations", "Historique et filtres de participations", Icons.Outlined.CheckCircle),
            QuickModule("admin_leaderboard", "Consulter le classement", "Classement des étudiants par EcoPoints", Icons.Outlined.EmojiEvents)
        )

        modules.forEach { mod ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onNavigate(mod.route) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(GreenLightBg, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(mod.icon, null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mod.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                        Text(mod.subtitle, fontSize = 11.sp, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private data class QuickModule(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)
