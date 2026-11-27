package com.example.espritapplication.data.model

import com.example.espritapplication.R

enum class UserRole {
    STUDENT,
    ADMIN
}

data class Student(
    val id: String = "std_1",
    val firstName: String = "Mariem",
    val lastName: String = "Somai",
    val email: String = "mariem.somai@esprit.tn",
    val phone: String = "+216 22 345 678",
    val formation: String = "3A Informatique",
    val blocReference: String = "Bloc A",
    val bio: String = "Étudiante à Esprit, engagée dans les projets écologiques et collaboratifs.",
    val points: Int = 860,
    val targetTop3Points: Int = 1320,
    val rank: Int = 7,
    val totalStudents: Int = 2418,
    val completedActivities: Int = 8,
    val monthActivities: Int = 2,
    val monthPointsEarned: Int = 210,
    val validatedReports: Int = 5
)

data class UserAccount(
    val nom: String,
    val prenom: String,
    val phone: String,
    val email: String,
    val username: String,
    val password: String,
    val role: UserRole = UserRole.STUDENT
)

enum class Category {
    TOUTES,
    NETTOYAGE,
    BIODIVERSITE,
    SENSIBILISATION,
    RECYCLAGE
}

enum class ParticipationStatus {
    TOUTES,
    EN_ATTENTE,
    VALIDE,
    REFUSE
}

enum class ReportStatus {
    EN_ATTENTE,
    VALIDE,
    REFUSE
}

data class ActivityItem(
    val id: String,
    val title: String,
    val description: String,
    val category: Category,
    val points: Int,
    val date: String,
    val time: String,
    val location: String,
    val currentPlaces: Int,
    val maxPlaces: Int,
    val userStatus: String = "AVAILABLE",
    val imageResId: Int = R.drawable.green,
    val photoPath: String? = null
)

data class Participation(
    val id: String,
    val studentName: String = "Mariem Somai",
    val studentEmail: String = "mariem.somai@esprit.tn",
    val activityTitle: String,
    val category: String,
    val date: String,
    val location: String,
    val points: Int,
    val status: ParticipationStatus,
    val imageResId: Int = R.drawable.climat
)

data class IncidentReport(
    val id: String,
    val studentName: String = "Mariem Somai",
    val title: String,
    val description: String,
    val location: String,
    val date: String,
    val status: ReportStatus,
    val adminNote: String = "",
    val imageResId: Int = R.drawable.fuite_toilettes_png,
    val imageUri: String? = null
)

data class LeaderboardEntry(
    val rank: Int,
    val initials: String,
    val name: String,
    val classLevel: String,
    val points: Int,
    val voucherReward: String? = null,
    val isCurrentUser: Boolean = false
)

data class Voucher(
    val id: String = "v1",
    val rankLabel: String,
    val topBadge: String,
    val title: String,
    val description: String,
    val amountTnd: Int,
    val accentColorHex: String = "#F59E0B"
)

data class RewardItem(
    val id: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val stock: Int
)
