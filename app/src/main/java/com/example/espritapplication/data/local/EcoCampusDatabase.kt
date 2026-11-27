package com.example.espritapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.espritapplication.R
import com.example.espritapplication.data.model.Category
import com.example.espritapplication.data.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ActionEcologiqueEntity::class,
        ParticipationEntity::class,
        SignalementEntity::class,
        RecompenseEntity::class,
        BonAchatEntity::class,
        CategoryEntity::class,
        BlocEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EcoCampusDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun actionEcologiqueDao(): ActionEcologiqueDao
    abstract fun participationDao(): ParticipationDao
    abstract fun signalementDao(): SignalementDao
    abstract fun recompenseDao(): RecompenseDao
    abstract fun bonAchatDao(): BonAchatDao
    abstract fun referentielDao(): ReferentielDao

    companion object {
        @Volatile
        private var INSTANCE: EcoCampusDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE actions_ecologiques ADD COLUMN photoPath TEXT")
            }
        }

        fun getInstance(context: Context): EcoCampusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EcoCampusDatabase::class.java,
                    "ecocampus_database"
                )
                    .addMigrations(MIGRATION_3_4)
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        database.runInTransaction {
                            seedDatabase(database)
                        }
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        database.runInTransaction {
                            val adminEmail = "admin@esprit.tn"
                            val existingAdmin = database.userDao().getUserByEmail(adminEmail)
                            if (existingAdmin == null) {
                                val adminPasswordHash = PasswordHasher.hashPassword("admin123")
                                database.userDao().insertUser(
                                    UserEntity(
                                        nom = "Campus",
                                        prenom = "Admin",
                                        phone = "+216 71 000 000",
                                        email = adminEmail,
                                        username = "admin",
                                        passwordHash = adminPasswordHash,
                                        role = UserRole.ADMIN,
                                        ecoPoints = 0
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        private fun seedDatabase(db: EcoCampusDatabase) {
            // 1. Seed Default Admin Account
            val adminPasswordHash = PasswordHasher.hashPassword("admin123")
            db.userDao().insertUser(
                UserEntity(
                    nom = "Campus",
                    prenom = "Admin",
                    phone = "+216 71 000 000",
                    email = "admin@esprit.tn",
                    username = "admin",
                    passwordHash = adminPasswordHash,
                    role = UserRole.ADMIN,
                    ecoPoints = 0
                )
            )

            // 2. Seed Default Actions Ecologiques
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Fuite d'eau dans les toilettes",
                    description = "Intervention et sensibilisation pour réparer et économiser l'eau au campus.",
                    categorie = Category.NETTOYAGE,
                    points = 120,
                    lieu = "Bloc B — Toilettes du 1er étage",
                    date = "22 juin 2025",
                    time = "09:00 – 12:00",
                    currentPlaces = 21,
                    maxPlaces = 30,
                    imageResId = R.drawable.fuite_toilettes_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Salle de classe à nettoyer",
                    description = "Session de nettoyage et de rangement collaboratif des salles de cours.",
                    categorie = Category.SENSIBILISATION,
                    points = 90,
                    lieu = "Bloc A — Salle A102",
                    date = "27 juin 2025",
                    time = "14:00 – 16:30",
                    currentPlaces = 15,
                    maxPlaces = 20,
                    imageResId = R.drawable.salle_classe_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Cour de la fac pleine de déchets",
                    description = "Nettoyage général et grand rassemblement éco-citoyen dans la cour de l'université.",
                    categorie = Category.NETTOYAGE,
                    points = 100,
                    lieu = "Cour principale — Bloc central",
                    date = "04 juillet 2025",
                    time = "10:00 – 12:00",
                    currentPlaces = 18,
                    maxPlaces = 25,
                    imageResId = R.drawable.cour_dechets_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Jardin de la fac sale",
                    description = "Atelier de remise en état des espaces verts et désherbage du jardin du campus.",
                    categorie = Category.BIODIVERSITE,
                    points = 80,
                    lieu = "Jardin central — Bâtiment rouge",
                    date = "08 juillet 2025",
                    time = "12:00 – 14:00",
                    currentPlaces = 19,
                    maxPlaces = 35,
                    imageResId = R.drawable.cour_dechets_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Poubelles pleines au milieu de la fac",
                    description = "Action collective de tri sélectif et vidage des bacs de recyclage débordants.",
                    categorie = Category.RECYCLAGE,
                    points = 110,
                    lieu = "Hall principal — Couloir des blocs",
                    date = "12 juillet 2025",
                    time = "11:00 – 13:00",
                    currentPlaces = 12,
                    maxPlaces = 30,
                    imageResId = R.drawable.poubelles_pleines_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Plantation d'arbres et de fleurs",
                    description = "Embellissement des espaces verts et des abords des blocs d'enseignement.",
                    categorie = Category.BIODIVERSITE,
                    points = 130,
                    lieu = "Espaces verts — Bloc C",
                    date = "15 juillet 2025",
                    time = "09:30 – 11:30",
                    currentPlaces = 10,
                    maxPlaces = 25,
                    imageResId = R.drawable.cour_dechets_png
                )
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Sensibilisation au tri sélectif",
                    description = "Atelier d'information et distribution de guides sur le recyclage pour les étudiants.",
                    categorie = Category.SENSIBILISATION,
                    points = 95,
                    lieu = "Amphithéâtre principal",
                    date = "20 juillet 2025",
                    time = "13:30 – 15:30",
                    currentPlaces = 8,
                    maxPlaces = 40,
                    imageResId = R.drawable.salle_classe_png
                )
            )

            // 3. Seed Default Recompenses
            db.recompenseDao().insertRecompense(
                RecompenseEntity(
                    titre = "Bon d'achat 100 TND",
                    description = "Bon d'achat valable auprès des partenaires de l'école",
                    coutPoints = 500,
                    stock = 50
                )
            )
            db.recompenseDao().insertRecompense(
                RecompenseEntity(
                    titre = "Gourde Isotherme EcoCampus",
                    description = "Gourde écologique en inox 750ml certifiée sans BPA",
                    coutPoints = 300,
                    stock = 25
                )
            )

            // 4. Seed Categories & Blocs
            listOf("Nettoyage", "Biodiversité", "Sensibilisation", "Recyclage", "Mobilité", "Numérique responsable").forEach {
                db.referentielDao().insertCategory(CategoryEntity(name = it))
            }
            listOf("Bloc A", "Bloc B", "Bloc C", "Bloc D", "Bloc E").forEach {
                db.referentielDao().insertBloc(BlocEntity(name = it))
            }
        }
    }
}
