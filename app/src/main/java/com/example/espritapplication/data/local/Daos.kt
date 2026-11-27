package com.example.espritapplication.data.local

import androidx.room.*
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.data.model.ReportStatus
import com.example.espritapplication.data.model.UserRole
import kotlinx.coroutines.flow.Flow

// 1. UserDao
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY ecoPoints DESC")
    fun getUsersByRoleFlow(role: UserRole = UserRole.STUDENT): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertUser(user: UserEntity): Long

    @Update
    fun updateUser(user: UserEntity): Int

    @Query("UPDATE users SET ecoPoints = ecoPoints + :points WHERE id = :userId")
    fun addPointsToUser(userId: Long, points: Int): Int

    @Query("UPDATE users SET ecoPoints = :points WHERE id = :userId")
    fun updateUserPoints(userId: Long, points: Int): Int

    @Delete
    fun deleteUser(user: UserEntity): Int
}

// 2. ActionEcologiqueDao
@Dao
interface ActionEcologiqueDao {
    @Query("SELECT * FROM actions_ecologiques WHERE active = 1 ORDER BY id DESC")
    fun getAllActiveActionsFlow(): Flow<List<ActionEcologiqueEntity>>

    @Query("SELECT * FROM actions_ecologiques WHERE id = :id LIMIT 1")
    fun getActionById(id: Long): ActionEcologiqueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAction(action: ActionEcologiqueEntity): Long

    @Update
    fun updateAction(action: ActionEcologiqueEntity): Int

    @Query("DELETE FROM actions_ecologiques WHERE id = :id")
    fun deleteActionById(id: Long): Int
}

// 3. ParticipationDao
@Dao
interface ParticipationDao {
    @Query("SELECT * FROM participations WHERE userId = :userId ORDER BY id DESC")
    fun getParticipationsByUserIdFlow(userId: Long): Flow<List<ParticipationEntity>>

    @Query("SELECT * FROM participations ORDER BY id DESC")
    fun getAllParticipationsFlow(): Flow<List<ParticipationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertParticipation(participation: ParticipationEntity): Long

    @Query("UPDATE participations SET statut = :status WHERE id = :id")
    fun updateStatus(id: Long, status: ParticipationStatus): Int

    @Query("SELECT * FROM participations WHERE id = :id LIMIT 1")
    fun getParticipationById(id: Long): ParticipationEntity?

    @Query("DELETE FROM participations WHERE id = :id")
    fun deleteParticipationById(id: Long): Int
}

// 4. SignalementDao
@Dao
interface SignalementDao {
    @Query("SELECT * FROM signalements WHERE userId = :userId ORDER BY id DESC")
    fun getSignalementsByUserIdFlow(userId: Long): Flow<List<SignalementEntity>>

    @Query("SELECT * FROM signalements ORDER BY id DESC")
    fun getAllSignalementsFlow(): Flow<List<SignalementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSignalement(signalement: SignalementEntity): Long

    @Query("UPDATE signalements SET statut = :status, adminNote = :adminNote WHERE id = :id")
    fun updateStatusAndNote(id: Long, status: ReportStatus, adminNote: String): Int

    @Query("SELECT * FROM signalements WHERE id = :id LIMIT 1")
    fun getSignalementById(id: Long): SignalementEntity?

    @Query("DELETE FROM signalements WHERE id = :id")
    fun deleteSignalementById(id: Long): Int
}

// 5. RecompenseDao
@Dao
interface RecompenseDao {
    @Query("SELECT * FROM recompenses ORDER BY coutPoints ASC")
    fun getAllRecompensesFlow(): Flow<List<RecompenseEntity>>

    @Query("SELECT * FROM recompenses WHERE id = :id LIMIT 1")
    fun getRecompenseById(id: Long): RecompenseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRecompense(recompense: RecompenseEntity): Long

    @Update
    fun updateRecompense(recompense: RecompenseEntity): Int

    @Query("UPDATE recompenses SET stock = stock - 1 WHERE id = :id AND stock > 0")
    fun decrementStock(id: Long): Int

    @Query("DELETE FROM recompenses WHERE id = :id")
    fun deleteRecompenseById(id: Long): Int
}

// 6. BonAchatDao
@Dao
interface BonAchatDao {
    @Query("SELECT * FROM bons_achat WHERE userId = :userId ORDER BY id DESC")
    fun getBonsAchatByUserIdFlow(userId: Long): Flow<List<BonAchatEntity>>

    @Query("SELECT * FROM bons_achat ORDER BY id DESC")
    fun getAllBonsAchatFlow(): Flow<List<BonAchatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBonAchat(bonAchat: BonAchatEntity): Long

    @Query("DELETE FROM bons_achat WHERE id = :id")
    fun deleteBonAchatById(id: Long): Int
}

// 7. ReferentielDao
@Dao
interface ReferentielDao {
    @Query("SELECT name FROM referentiel_categories ORDER BY id ASC")
    fun getAllCategoriesFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCategory(category: CategoryEntity): Long

    @Query("DELETE FROM referentiel_categories WHERE name = :name")
    fun deleteCategoryByName(name: String): Int

    @Query("SELECT name FROM referentiel_blocs ORDER BY id ASC")
    fun getAllBlocsFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertBloc(bloc: BlocEntity): Long

    @Query("DELETE FROM referentiel_blocs WHERE name = :name")
    fun deleteBlocByName(name: String): Int
}
