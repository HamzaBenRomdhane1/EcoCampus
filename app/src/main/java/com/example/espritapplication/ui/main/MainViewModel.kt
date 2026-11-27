package com.example.espritapplication.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.example.espritapplication.data.model.*
import com.example.espritapplication.data.repository.EcoCampusRepository
import com.example.espritapplication.ui.components.FirestoreReportHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EcoCampusRepository(application.applicationContext)

    val studentState: StateFlow<Student> = repository.studentState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Student(id = "0", firstName = "", lastName = "", email = "", points = 0)
    )

    val activitiesState: StateFlow<List<ActivityItem>> = repository.activitiesState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val participationsState: StateFlow<List<Participation>> = repository.participationsState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reportsState: StateFlow<List<IncidentReport>> = repository.reportsState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allParticipationsAdminState: StateFlow<List<Participation>> = repository.allParticipationsAdminState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allReportsAdminState: StateFlow<List<IncidentReport>> = repository.allReportsAdminState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val leaderboardState: StateFlow<List<LeaderboardEntry>> = repository.leaderboardState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val vouchersState: StateFlow<List<Voucher>> = repository.vouchersState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val studentsListState: StateFlow<List<Student>> = repository.studentsListState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val categoriesListState: StateFlow<List<String>> = repository.categoriesListState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val blocsListState: StateFlow<List<String>> = repository.blocsListState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Session State (persisted via SessionManager)
    private val _isLoggedIn = MutableStateFlow(repository.sessionManager.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentRole = MutableStateFlow(repository.sessionManager.getUserRole())
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _authScreen = MutableStateFlow("login")
    val authScreen: StateFlow<String> = _authScreen.asStateFlow()

    private val _currentRoute = MutableStateFlow(
        if (repository.sessionManager.getUserRole() == UserRole.ADMIN) "admin_dashboard" else "dashboard"
    )
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    private val _showNewReportDialog = MutableStateFlow(false)
    val showNewReportDialog: StateFlow<Boolean> = _showNewReportDialog.asStateFlow()

    fun loginStudent(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.loginUser(email, pass, UserRole.STUDENT)
            if (result.isSuccess) {
                _currentRole.value = UserRole.STUDENT
                _isLoggedIn.value = true
                _currentRoute.value = "dashboard"
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Échec de la connexion.")
            }
        }
    }

    fun loginAdmin(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.loginUser(email, pass, UserRole.ADMIN)
            if (result.isSuccess) {
                _currentRole.value = UserRole.ADMIN
                _isLoggedIn.value = true
                _currentRoute.value = "admin_dashboard"
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Échec de la connexion.")
            }
        }
    }

    fun logout() {
        repository.logout()
        _isLoggedIn.value = false
        _currentRole.value = UserRole.STUDENT
        _authScreen.value = "login"
        _currentRoute.value = "dashboard"
    }

    fun navigateAuthTo(screen: String) {
        _authScreen.value = screen
    }

    fun signUpUser(
        nom: String,
        prenom: String,
        phone: String,
        email: String,
        username: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.registerUser(nom, prenom, phone, email, username, password)
            if (result.isSuccess) {
                _currentRole.value = UserRole.STUDENT
                _isLoggedIn.value = true
                _currentRoute.value = "dashboard"
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Erreur lors de l'inscription.")
            }
        }
    }

    fun navigateTo(route: String) {
        _currentRoute.value = route
    }

    fun openNewReportDialog() {
        _showNewReportDialog.value = true
    }

    fun closeNewReportDialog() {
        _showNewReportDialog.value = false
    }

    // Student Actions
    fun requestParticipation(activityId: String) {
        viewModelScope.launch {
            activityId.toLongOrNull()?.let { repository.requestParticipation(it) }
        }
    }

    fun submitIncidentReport(title: String, location: String, description: String, imageUri: String? = null) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val student = studentState.value
            val studentName = "${student.firstName} ${student.lastName}".trim().ifEmpty { "Étudiant Esprit" }
            FirestoreReportHelper.processAndUploadReport(
                context = context,
                title = title,
                description = description,
                location = location,
                date = "Aujourd'hui",
                studentName = studentName,
                userId = student.id,
                imageUri = imageUri?.let { Uri.parse(it) }
            )
            repository.addIncidentReport(title, location, description, imageUri)
            _showNewReportDialog.value = false
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        formation: String,
        bloc: String,
        bio: String
    ) {
        viewModelScope.launch {
            repository.updateStudentProfile(firstName, lastName, email, phone, formation, bloc, bio)
        }
    }

    // Admin Actions
    fun updateParticipationStatus(id: String, status: ParticipationStatus) {
        viewModelScope.launch {
            id.toLongOrNull()?.let { repository.updateParticipationStatus(it, status) }
        }
    }

    fun acceptIncidentReport(id: String) {
        viewModelScope.launch {
            id.toLongOrNull()?.let { repository.acceptIncidentReport(it) }
        }
    }

    fun rejectIncidentReport(id: String) {
        viewModelScope.launch {
            id.toLongOrNull()?.let { repository.rejectIncidentReport(it) }
        }
    }

    fun addActivity(activity: ActivityItem) {
        viewModelScope.launch {
            repository.addActivity(activity)
        }
    }

    fun updateActivity(activity: ActivityItem) {
        viewModelScope.launch {
            repository.updateActivity(activity)
        }
    }

    fun deleteActivity(id: String) {
        viewModelScope.launch {
            id.toLongOrNull()?.let { repository.deleteActivity(it) }
        }
    }

    fun addVoucher(voucher: Voucher) {
        viewModelScope.launch {
            repository.addVoucher(voucher)
        }
    }

    fun updateVoucher(voucher: Voucher) {
        viewModelScope.launch {
            repository.addVoucher(voucher)
        }
    }

    fun deleteVoucher(id: String) {
        viewModelScope.launch {
            id.toLongOrNull()?.let { repository.deleteVoucher(it) }
        }
    }

    // Referentiels
    fun addCategory(categoryName: String) {
        viewModelScope.launch {
            repository.addCategory(categoryName)
        }
    }

    fun deleteCategory(categoryName: String) {
        viewModelScope.launch {
            repository.deleteCategory(categoryName)
        }
    }

    fun addBloc(blocName: String) {
        viewModelScope.launch {
            repository.addBloc(blocName)
        }
    }

    fun deleteBloc(blocName: String) {
        viewModelScope.launch {
            repository.deleteBloc(blocName)
        }
    }
}
