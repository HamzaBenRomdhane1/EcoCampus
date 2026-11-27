package com.example.espritapplication.data.local

import androidx.room.*
import com.example.espritapplication.R
import com.example.espritapplication.data.model.Category
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.data.model.ReportStatus
import com.example.espritapplication.data.model.UserRole

// 1. User Entity
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    val prenom: String,
    val phone: String,
    val email: String,
    val username: String,
    val passwordHash: String,
    val role: UserRole = UserRole.STUDENT,
    val ecoPoints: Int = 0,
    val formation: String = "3A Informatique",
    val blocReference: String = "Bloc A",
    val bio: String = "Étudiante à Esprit, engagée dans les projets écologiques.",
    val dateCreation: Long = System.currentTimeMillis()
)

// 2. Action Ecologique Entity
@Entity(tableName = "actions_ecologiques")
data class ActionEcologiqueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titre: String,
    val description: String,
    val categorie: Category = Category.NETTOYAGE,
    val points: Int = 100,
    val lieu: String,
    val date: String,
    val time: String = "09:00 – 12:00",
    val currentPlaces: Int = 0,
    val maxPlaces: Int = 30,
    val imageNom: String = "",
    val imageResId: Int = R.drawable.cour_dechets_png,
    val active: Boolean = true,
    val photoPath: String? = null
)

// 3. Participation Entity (FK on Delete CASCADE)
@Entity(
    tableName = "participations",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ActionEcologiqueEntity::class,
            parentColumns = ["id"],
            childColumns = ["actionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("actionId")]
)
data class ParticipationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val actionId: Long,
    val statut: ParticipationStatus = ParticipationStatus.EN_ATTENTE,
    val dateDemande: Long = System.currentTimeMillis()
)

// 4. Signalement Entity (FK on Delete CASCADE)
@Entity(
    tableName = "signalements",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class SignalementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val titre: String,
    val description: String,
    val lieu: String,
    val imageUri: String? = null,
    val imageResId: Int = R.drawable.cour_dechets_png,
    val statut: ReportStatus = ReportStatus.EN_ATTENTE,
    val adminNote: String = "",
    val dateCreation: String = "Aujourd'hui"
)

// 5. Recompense Entity
@Entity(tableName = "recompenses")
data class RecompenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titre: String,
    val description: String,
    val coutPoints: Int,
    val stock: Int
)

// 6. Bon d'Achat Entity (FK on Delete CASCADE)
@Entity(
    tableName = "bons_achat",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class BonAchatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val recompenseId: Long? = null,
    val code: String,
    val dateObtention: String = "Aujourd'hui",
    val amountTnd: Int = 100,
    val topBadge: String = "RÉCOMPENSE",
    val title: String,
    val description: String
)

// 7. Referentiels Entities
@Entity(tableName = "referentiel_categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "referentiel_blocs")
data class BlocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
