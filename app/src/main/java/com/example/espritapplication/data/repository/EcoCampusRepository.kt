package com.example.espritapplication.data.repository

import android.content.Context
import android.net.Uri
import com.example.espritapplication.R
import com.example.espritapplication.data.local.*
import com.example.espritapplication.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.io.File

class EcoCampusRepository(private val context: Context) {

    private val db = EcoCampusDatabase.getInstance(context)
    val sessionManager = SessionManager(context)

    private val _currentUserIdState = MutableStateFlow(sessionManager.getUserId())
    val currentUserIdState: StateFlow<Long> = _currentUserIdState.asStateFlow()

    private val _currentUserRoleState = MutableStateFlow(sessionManager.getUserRole())
    val currentUserRoleState: StateFlow<UserRole> = _currentUserRoleState.asStateFlow()

    // 1. Current Student Profile Flow from Room DB
    val studentState: Flow<Student> = _currentUserIdState.flatMapLatest { userId ->
        if (userId <= 0L) {
            flowOf(Student(id = "0", firstName = "", lastName = "", email = "", points = 0))
        } else {
            combine(
                db.userDao().getUserByIdFlow(userId),
                db.userDao().getUsersByRoleFlow(UserRole.STUDENT),
                db.participationDao().getParticipationsByUserIdFlow(userId),
                db.signalementDao().getSignalementsByUserIdFlow(userId)
            ) { user, allStudents, userParticipations, userSignalements ->
                if (user == null) {
                    Student(id = "0", firstName = "", lastName = "", email = "", points = 0)
                } else {
                    val rank = (allStudents.indexOfFirst { it.id == user.id } + 1).let { if (it <= 0) 1 else it }
                    val validatedParts = userParticipations.count { it.statut == ParticipationStatus.VALIDE }
                    val validatedReps = userSignalements.count { it.statut == ReportStatus.VALIDE }

                    Student(
                        id = user.id.toString(),
                        firstName = user.prenom,
                        lastName = user.nom,
                        email = user.email,
                        phone = user.phone,
                        formation = user.formation,
                        blocReference = user.blocReference,
                        bio = user.bio,
                        points = user.ecoPoints,
                        rank = rank,
                        totalStudents = allStudents.size.coerceAtLeast(1),
                        completedActivities = validatedParts,
                        validatedReports = validatedReps
                    )
                }
            }
        }
    }

    // 2. Active Green Activities Flow from Room DB with Places Restantes
    val activitiesState: Flow<List<ActivityItem>> = combine(
        db.actionEcologiqueDao().getAllActiveActionsFlow(),
        db.participationDao().getAllParticipationsFlow(),
        _currentUserIdState.flatMapLatest { userId ->
            if (userId <= 0L) flowOf(emptyList())
            else db.participationDao().getParticipationsByUserIdFlow(userId)
        }
    ) { actions, allParticipations, userParticipations ->
        actions.map { action ->
            val validatedCount = allParticipations.count { it.actionId == action.id && it.statut == ParticipationStatus.VALIDE }
            val userPart = userParticipations.find { it.actionId == action.id }
            val statusStr = when (userPart?.statut) {
                ParticipationStatus.EN_ATTENTE, ParticipationStatus.VALIDE -> "REQUESTED"
                else -> "AVAILABLE"
            }
            ActivityItem(
                id = action.id.toString(),
                title = action.titre,
                description = action.description,
                category = action.categorie,
                points = action.points,
                date = action.date,
                time = action.time,
                location = action.lieu,
                currentPlaces = validatedCount,
                maxPlaces = action.maxPlaces,
                userStatus = statusStr,
                imageResId = action.imageResId,
                photoPath = action.photoPath
            )
        }
    }

    // 3. ALL Participations Flow for Admin (All students)
    val allParticipationsAdminState: Flow<List<Participation>> = combine(
        db.participationDao().getAllParticipationsFlow(),
        db.actionEcologiqueDao().getAllActiveActionsFlow(),
        db.userDao().getUsersByRoleFlow(UserRole.STUDENT)
    ) { participations, actions, students ->
        participations.map { part ->
            val action = actions.find { it.id == part.actionId }
            val studentUser = students.find { it.id == part.userId }
            Participation(
                id = part.id.toString(),
                studentName = "${studentUser?.prenom ?: "Étudiant"} ${studentUser?.nom ?: ""}",
                studentEmail = studentUser?.email ?: "",
                activityTitle = action?.titre ?: "Action écologique",
                category = action?.categorie?.name ?: "Nettoyage",
                date = action?.date ?: "Date à préciser",
                location = action?.lieu ?: "Campus",
                points = action?.points ?: 100,
                status = part.statut,
                imageResId = action?.imageResId ?: R.drawable.cour_dechets_png
            )
        }
    }

    // 4. Participations Flow: Returns ALL student participations when role == ADMIN, or current student's participations when role == STUDENT
    val participationsState: Flow<List<Participation>> = combine(_currentUserIdState, _currentUserRoleState) { userId, role ->
        Pair(userId, role)
    }.flatMapLatest { (userId, role) ->
        if (role == UserRole.ADMIN) {
            allParticipationsAdminState
        } else {
            if (userId <= 0L) flowOf(emptyList())
            else combine(
                db.participationDao().getParticipationsByUserIdFlow(userId),
                db.actionEcologiqueDao().getAllActiveActionsFlow(),
                db.userDao().getUserByIdFlow(userId)
            ) { userParticipations, actions, user ->
                userParticipations.map { part ->
                    val action = actions.find { it.id == part.actionId }
                    Participation(
                        id = part.id.toString(),
                        studentName = "${user?.prenom ?: "Mariem"} ${user?.nom ?: "Somai"}",
                        studentEmail = user?.email ?: "",
                        activityTitle = action?.titre ?: "Action écologique",
                        category = action?.categorie?.name ?: "Nettoyage",
                        date = action?.date ?: "Date à préciser",
                        location = action?.lieu ?: "Campus",
                        points = action?.points ?: 100,
                        status = part.statut,
                        imageResId = action?.imageResId ?: R.drawable.cour_dechets_png
                    )
                }
            }
        }
    }

    // 5. ALL Incident Reports Flow for Admin (All students)
    val allReportsAdminState: Flow<List<IncidentReport>> = combine(
        db.signalementDao().getAllSignalementsFlow(),
        db.userDao().getUsersByRoleFlow(UserRole.STUDENT)
    ) { reports, students ->
        reports.map { rep ->
            val studentUser = students.find { it.id == rep.userId }
            IncidentReport(
                id = rep.id.toString(),
                studentName = "${studentUser?.prenom ?: "Étudiant"} ${studentUser?.nom ?: ""}",
                title = rep.titre,
                description = rep.description,
                location = rep.lieu,
                date = rep.dateCreation,
                status = rep.statut,
                adminNote = rep.adminNote,
                imageResId = rep.imageResId,
                imageUri = rep.imageUri
            )
        }
    }

    // 6. Incident Reports Flow: Returns ALL student reports when role == ADMIN, or current student's reports when role == STUDENT
    val reportsState: Flow<List<IncidentReport>> = combine(_currentUserIdState, _currentUserRoleState) { userId, role ->
        Pair(userId, role)
    }.flatMapLatest { (userId, role) ->
        if (role == UserRole.ADMIN) {
            allReportsAdminState
        } else {
            if (userId <= 0L) flowOf(emptyList())
            else combine(
                db.signalementDao().getSignalementsByUserIdFlow(userId),
                db.userDao().getUserByIdFlow(userId)
            ) { userReports, user ->
                userReports.map { rep ->
                    IncidentReport(
                        id = rep.id.toString(),
                        studentName = "${user?.prenom ?: "Mariem"} ${user?.nom ?: "Somai"}",
                        title = rep.titre,
                        description = rep.description,
                        location = rep.lieu,
                        date = rep.dateCreation,
                        status = rep.statut,
                        adminNote = rep.adminNote,
                        imageResId = rep.imageResId,
                        imageUri = rep.imageUri
                    )
                }
            }
        }
    }

    // 7. Vouchers Flow for Current Student
    val vouchersState: Flow<List<Voucher>> = _currentUserIdState.flatMapLatest { userId ->
        if (userId <= 0L) flowOf(emptyList())
        else db.bonAchatDao().getBonsAchatByUserIdFlow(userId).map { list ->
            list.map { bon ->
                Voucher(
                    id = bon.id.toString(),
                    rankLabel = bon.topBadge,
                    topBadge = bon.topBadge,
                    title = bon.title,
                    description = bon.description,
                    amountTnd = bon.amountTnd
                )
            }
        }
    }

    // 8. Leaderboard Flow from Room DB
    val leaderboardState: Flow<List<LeaderboardEntry>> = db.userDao().getUsersByRoleFlow(UserRole.STUDENT).map { students ->
        students.mapIndexed { index, user ->
            LeaderboardEntry(
                rank = index + 1,
                initials = "${user.prenom.take(1)}${user.nom.take(1)}",
                name = "${user.prenom} ${user.nom}",
                classLevel = user.formation,
                points = user.ecoPoints,
                voucherReward = when (index) {
                    0 -> "300 TND"
                    1 -> "200 TND"
                    2 -> "100 TND"
                    else -> null
                },
                isCurrentUser = (user.id == _currentUserIdState.value)
            )
        }
    }

    // 9. All Students Flow for Admin
    val studentsListState: Flow<List<Student>> = db.userDao().getUsersByRoleFlow(UserRole.STUDENT).map { list ->
        list.mapIndexed { index, user ->
            Student(
                id = user.id.toString(),
                firstName = user.prenom,
                lastName = user.nom,
                email = user.email,
                phone = user.phone,
                formation = user.formation,
                blocReference = user.blocReference,
                bio = user.bio,
                points = user.ecoPoints,
                rank = index + 1
            )
        }
    }

    val categoriesListState: Flow<List<String>> = db.referentielDao().getAllCategoriesFlow()
    val blocsListState: Flow<List<String>> = db.referentielDao().getAllBlocsFlow()

    suspend fun loginUser(email: String, pass: String, role: UserRole): Result<UserEntity> = withContext(Dispatchers.IO) {
        val user = db.userDao().getUserByEmail(email.trim())
            ?: return@withContext Result.failure(Exception("Ce compte n'existe pas. Veuillez créer un compte."))

        if (user.role != role) {
            val roleName = if (role == UserRole.ADMIN) "Administrateur" else "Étudiant"
            return@withContext Result.failure(Exception("Ce compte n'a pas les droits d'accès $roleName."))
        }

        if (!PasswordHasher.verifyPassword(pass, user.passwordHash)) {
            return@withContext Result.failure(Exception("Mot de passe incorrect."))
        }

        sessionManager.saveSession(user.id, user.email, user.role)
        _currentUserIdState.value = user.id
        _currentUserRoleState.value = user.role
        Result.success(user)
    }

    suspend fun registerUser(
        nom: String,
        prenom: String,
        phone: String,
        email: String,
        username: String,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val emailTrimmed = email.trim()
        val existing = db.userDao().getUserByEmail(emailTrimmed)
        if (existing != null) {
            return@withContext Result.failure(Exception("Ce compte existe déjà."))
        }

        val newUser = UserEntity(
            nom = nom,
            prenom = prenom,
            phone = phone,
            email = emailTrimmed,
            username = username,
            passwordHash = PasswordHasher.hashPassword(password),
            role = UserRole.STUDENT,
            ecoPoints = 0
        )

        val newId = db.userDao().insertUser(newUser)
        sessionManager.saveSession(newId, emailTrimmed, UserRole.STUDENT)
        _currentUserIdState.value = newId
        _currentUserRoleState.value = UserRole.STUDENT
        Result.success(Unit)
    }

    fun logout() {
        sessionManager.clearSession()
        _currentUserIdState.value = -1L
        _currentUserRoleState.value = UserRole.STUDENT
    }

    suspend fun updateStudentProfile(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        formation: String,
        blocReference: String,
        bio: String
    ) = withContext(Dispatchers.IO) {
        val userId = _currentUserIdState.value
        val user = db.userDao().getUserById(userId)
        if (user != null) {
            db.userDao().updateUser(
                user.copy(
                    prenom = firstName,
                    nom = lastName,
                    email = email,
                    phone = phone,
                    formation = formation,
                    blocReference = blocReference,
                    bio = bio
                )
            )
        }
    }

    suspend fun requestParticipation(actionIdLong: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val userId = _currentUserIdState.value
        if (userId <= 0L) return@withContext Result.failure(Exception("Veuillez vous connecter."))

        val action = db.actionEcologiqueDao().getActionById(actionIdLong)
            ?: return@withContext Result.failure(Exception("Activité introuvable."))

        val userParts = db.participationDao().getParticipationsByUserIdFlow(userId).first()
        val existingPart = userParts.find { it.actionId == actionIdLong && (it.statut == ParticipationStatus.EN_ATTENTE || it.statut == ParticipationStatus.VALIDE) }
        if (existingPart != null) {
            return@withContext Result.failure(Exception("Demande déjà envoyée."))
        }

        val allParts = db.participationDao().getAllParticipationsFlow().first()
        val validatedCount = allParts.count { it.actionId == actionIdLong && it.statut == ParticipationStatus.VALIDE }
        if (validatedCount >= action.maxPlaces) {
            return@withContext Result.failure(Exception("Cette activité est complète."))
        }

        db.participationDao().insertParticipation(
            ParticipationEntity(
                userId = userId,
                actionId = actionIdLong,
                statut = ParticipationStatus.EN_ATTENTE
            )
        )
        Result.success(Unit)
    }

    suspend fun addIncidentReport(title: String, location: String, description: String, imageUri: String? = null) = withContext(Dispatchers.IO) {
        val userId = _currentUserIdState.value
        if (userId > 0L) {
            val titleLower = title.lowercase()
            val descLower = description.lowercase()
            val imgRes = when {
                titleLower.contains("eau") || titleLower.contains("fuite") || descLower.contains("eau") || descLower.contains("fuite") -> R.drawable.fuite_toilettes_png
                titleLower.contains("classe") || titleLower.contains("salle") || descLower.contains("classe") || descLower.contains("salle") -> R.drawable.salle_classe_png
                titleLower.contains("poubelle") || descLower.contains("poubelle") -> R.drawable.poubelles_pleines_png
                titleLower.contains("plastique") || descLower.contains("plastique") -> R.drawable.plastique
                titleLower.contains("jardin") || titleLower.contains("plante") || descLower.contains("jardin") || descLower.contains("plante") -> R.drawable.jardin_sale_png
                else -> R.drawable.cour_dechets_png
            }

            var savedUri = imageUri
            if (!imageUri.isNullOrEmpty()) {
                try {
                    val uri = Uri.parse(imageUri)
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val file = File(context.filesDir, "report_${System.currentTimeMillis()}.jpg")
                        file.outputStream().use { output ->
                            inputStream.copyTo(output)
                        }
                        inputStream.close()
                        savedUri = file.absolutePath
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            db.signalementDao().insertSignalement(
                SignalementEntity(
                    userId = userId,
                    titre = title,
                    description = description,
                    lieu = location,
                    imageUri = savedUri,
                    imageResId = imgRes,
                    statut = ReportStatus.EN_ATTENTE
                )
            )
        }
    }

    suspend fun updateParticipationStatus(idLong: Long, newStatus: ParticipationStatus): Result<Unit> = withContext(Dispatchers.IO) {
        val part = db.participationDao().getParticipationById(idLong)
            ?: return@withContext Result.failure(Exception("Demande introuvable."))

        val previousStatus = part.statut

        if (newStatus == ParticipationStatus.VALIDE && previousStatus != ParticipationStatus.VALIDE) {
            val action = db.actionEcologiqueDao().getActionById(part.actionId)
                ?: return@withContext Result.failure(Exception("Activité introuvable."))

            val allParts = db.participationDao().getAllParticipationsFlow().first()
            val validatedCount = allParts.count { it.actionId == part.actionId && it.statut == ParticipationStatus.VALIDE }

            if (validatedCount >= action.maxPlaces) {
                return@withContext Result.failure(Exception("Cette activité est complète."))
            }

            db.participationDao().updateStatus(idLong, ParticipationStatus.VALIDE)
            db.userDao().addPointsToUser(part.userId, action.points)
        } else {
            db.participationDao().updateStatus(idLong, newStatus)
        }
        Result.success(Unit)
    }

    suspend fun acceptIncidentReport(idLong: Long) = withContext(Dispatchers.IO) {
        val rep = db.signalementDao().getSignalementById(idLong)
        if (rep != null) {
            db.signalementDao().updateStatusAndNote(
                idLong,
                ReportStatus.VALIDE,
                "Accepté par l'administration - Converti en action écologique."
            )
            db.actionEcologiqueDao().insertAction(
                ActionEcologiqueEntity(
                    titre = "Action: ${rep.titre}",
                    description = "Action issue du signalement accepté: ${rep.description}",
                    categorie = Category.NETTOYAGE,
                    points = 100,
                    lieu = rep.lieu,
                    date = "Prochainement",
                    time = "09:00 – 12:00",
                    currentPlaces = 0,
                    maxPlaces = 20,
                    imageResId = rep.imageResId,
                    photoPath = rep.imageUri
                )
            )
        }
    }

    suspend fun rejectIncidentReport(idLong: Long) = withContext(Dispatchers.IO) {
        db.signalementDao().updateStatusAndNote(
            idLong,
            ReportStatus.REFUSE,
            "Refusé par l'administration."
        )
    }

    suspend fun addActivity(activity: ActivityItem) = withContext(Dispatchers.IO) {
        db.actionEcologiqueDao().insertAction(
            ActionEcologiqueEntity(
                titre = activity.title,
                description = activity.description,
                categorie = activity.category,
                points = activity.points,
                lieu = activity.location,
                date = activity.date,
                time = activity.time,
                currentPlaces = activity.currentPlaces,
                maxPlaces = activity.maxPlaces,
                imageResId = activity.imageResId
            )
        )
    }

    suspend fun updateActivity(activity: ActivityItem) = withContext(Dispatchers.IO) {
        val idLong = activity.id.toLongOrNull() ?: return@withContext
        val existing = db.actionEcologiqueDao().getActionById(idLong)
        if (existing != null) {
            db.actionEcologiqueDao().updateAction(
                existing.copy(
                    titre = activity.title,
                    description = activity.description,
                    categorie = activity.category,
                    points = activity.points,
                    lieu = activity.location,
                    date = activity.date,
                    time = activity.time,
                    maxPlaces = activity.maxPlaces
                )
            )
        }
    }

    suspend fun deleteActivity(idLong: Long) = withContext(Dispatchers.IO) {
        db.actionEcologiqueDao().deleteActionById(idLong)
    }

    suspend fun addVoucher(voucher: Voucher) = withContext(Dispatchers.IO) {
        val userId = _currentUserIdState.value
        if (userId > 0L) {
            db.bonAchatDao().insertBonAchat(
                BonAchatEntity(
                    userId = userId,
                    code = "ECO-${System.currentTimeMillis().toString().takeLast(6)}",
                    amountTnd = voucher.amountTnd,
                    topBadge = voucher.topBadge,
                    title = voucher.title,
                    description = voucher.description
                )
            )
        }
    }

    suspend fun deleteVoucher(idLong: Long) = withContext(Dispatchers.IO) {
        db.bonAchatDao().deleteBonAchatById(idLong)
    }

    suspend fun addCategory(categoryName: String) = withContext(Dispatchers.IO) {
        if (categoryName.isNotBlank()) {
            db.referentielDao().insertCategory(CategoryEntity(name = categoryName.trim()))
        }
    }

    suspend fun deleteCategory(categoryName: String) = withContext(Dispatchers.IO) {
        db.referentielDao().deleteCategoryByName(categoryName)
    }

    suspend fun addBloc(blocName: String) = withContext(Dispatchers.IO) {
        if (blocName.isNotBlank()) {
            db.referentielDao().insertBloc(BlocEntity(name = blocName.trim()))
        }
    }

    suspend fun deleteBloc(blocName: String) = withContext(Dispatchers.IO) {
        db.referentielDao().deleteBlocByName(blocName)
    }
}
