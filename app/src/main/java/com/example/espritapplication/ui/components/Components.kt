package com.example.espritapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.data.model.Student
import com.example.espritapplication.ui.theme.*

/**
 * Reusable Green Profile Avatar Circle Icon matching user uploaded design.
 */
@Composable
fun ProfileAvatarIcon(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GreenPrimary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Profil",
            tint = Color.White,
            modifier = Modifier.size(size * 0.65f)
        )
    }
}

/**
 * Top Header Card displaying the official logos: ECOCAMPUS and ESPRIT logo.
 */
@Composable
fun EcoCampusHeaderLogoCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(90.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // EcoCampus Logo side
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GreenLightBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = "Eco Logo",
                        tint = GreenPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ECOCAMPUS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GreenPrimary,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "CAMPUS ECORESPONSABLE - ESPRIT",
                        fontSize = 8.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Esprit Logo side (Horizontal fixed single line to prevent vertical text wrapping)
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "esprit",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color.Black,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFFD92D20),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = "Se former autrement",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Main Top App Bar with Menu Drawer Button, Notification Bell, and User Profile Circle.
 */
@Composable
fun EcoCampusTopBar(
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hamburger Button
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu",
                tint = TextPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Notification Bell with Red Badge
            Box {
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = TextPrimary
                    )
                }
                // Red badge dot
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                )
            }

            // Green User Profile Circle Avatar Button
            ProfileAvatarIcon(
                size = 42.dp,
                modifier = Modifier.clickable { onProfileClick() }
            )
        }
    }
}

/**
 * Slide Drawer Content matching Image 2 perfectly.
 */
@Composable
fun EcoCampusDrawerContent(
    currentRoute: String,
    student: Student,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(Color.White)
            .padding(20.dp)
    ) {
        // Header Logo Card inside Drawer
        EcoCampusHeaderLogoCard()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "ESPACE ÉTUDIANT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
        )

        val menuItems = listOf(
            DrawerMenuItem("dashboard", "Vue d'ensemble", Icons.Outlined.Home),
            DrawerMenuItem("activities", "Activités", Icons.Outlined.Eco),
            DrawerMenuItem("participations", "Mes participations", Icons.Outlined.CheckCircle),
            DrawerMenuItem("reports", "Mes signalements", Icons.Outlined.OutlinedFlag),
            DrawerMenuItem("community_photos", "Photos des étudiants", Icons.Outlined.PhotoCamera),
            DrawerMenuItem("vouchers", "Bons d'achat", Icons.Outlined.CardGiftcard),
            DrawerMenuItem("leaderboard", "Classement", Icons.Outlined.EmojiEvents),
            DrawerMenuItem("profile", "Mon profil", Icons.Outlined.Person)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            menuItems.forEach { item ->
                val isSelected = currentRoute == item.route
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigate(item.route) },
                    color = if (isSelected) GreenLightBg else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (isSelected) GreenPrimary else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = item.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (isSelected) GreenPrimary else TextPrimary
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(GreenPrimary)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = CardBorderColor, modifier = Modifier.padding(vertical = 12.dp))

        // Logout action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onLogout() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Se déconnecter",
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Se déconnecter",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Student Profile card footer with Green Profile Avatar Icon
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigate("profile") },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BackgroundLight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatarIcon(size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${student.firstName} ${student.lastName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = student.formation,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

private data class DrawerMenuItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)
