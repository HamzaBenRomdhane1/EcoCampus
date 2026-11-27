package com.example.espritapplication.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.data.model.ReportStatus
import com.example.espritapplication.data.model.UserRole
import com.example.espritapplication.ui.admin.*
import com.example.espritapplication.ui.components.EcoCampusDrawerContent
import com.example.espritapplication.ui.components.EcoCampusTopBar
import com.example.espritapplication.ui.components.NewReportDialog
import com.example.espritapplication.ui.screens.*
import com.example.espritapplication.ui.theme.EcoCampusTheme
import kotlinx.coroutines.launch

@Composable
fun MainAppScreen(
    viewModel: MainViewModel = viewModel()
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val authScreen by viewModel.authScreen.collectAsState()
    val currentRoute by viewModel.currentRoute.collectAsState()

    val student by viewModel.studentState.collectAsState()
    val activities by viewModel.activitiesState.collectAsState()
    val participations by viewModel.participationsState.collectAsState()
    val reports by viewModel.reportsState.collectAsState()
    val leaderboard by viewModel.leaderboardState.collectAsState()
    val vouchers by viewModel.vouchersState.collectAsState()
    val studentsList by viewModel.studentsListState.collectAsState()
    val categoriesList by viewModel.categoriesListState.collectAsState()
    val blocsList by viewModel.blocsListState.collectAsState()
    val showNewReportDialog by viewModel.showNewReportDialog.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    EcoCampusTheme {
        if (!isLoggedIn) {
            when (authScreen) {
                "signup" -> SignUpScreen(
                    onNavigateToLogin = { viewModel.navigateAuthTo("login") },
                    onSignUpSubmit = { nom, prenom, phone, email, username, password, onSuccess, onError ->
                        viewModel.signUpUser(nom, prenom, phone, email, username, password, onSuccess, onError)
                    }
                )
                else -> LoginScreen(
                    onStudentLoginSuccess = { email, pass, onSuccess, onError ->
                        viewModel.loginStudent(email, pass, onSuccess, onError)
                    },
                    onAdminLoginSuccess = { email, pass, onSuccess, onError ->
                        viewModel.loginAdmin(email, pass, onSuccess, onError)
                    },
                    onNavigateToSignUp = { viewModel.navigateAuthTo("signup") }
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        if (currentRole == UserRole.ADMIN) {
                            AdminDrawerContent(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    viewModel.navigateTo(route)
                                    scope.launch { drawerState.close() }
                                },
                                onLogout = {
                                    viewModel.logout()
                                    scope.launch { drawerState.close() }
                                }
                            )
                        } else {
                            EcoCampusDrawerContent(
                                currentRoute = currentRoute,
                                student = student,
                                onNavigate = { route ->
                                    viewModel.navigateTo(route)
                                    scope.launch { drawerState.close() }
                                },
                                onLogout = {
                                    viewModel.logout()
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    }
                }
            ) {
                Scaffold(
                    topBar = {
                        EcoCampusTopBar(
                            onMenuClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            },
                            onProfileClick = {
                                if (currentRole == UserRole.STUDENT) viewModel.navigateTo("profile")
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (currentRole == UserRole.ADMIN) {
                            // Admin Screens Navigation
                            when (currentRoute) {
                                "admin_dashboard" -> AdminDashboardScreen(
                                    studentCount = studentsList.size,
                                    pendingRequestsCount = participations.count { it.status == ParticipationStatus.EN_ATTENTE },
                                    pendingReportsCount = reports.count { it.status == ReportStatus.EN_ATTENTE },
                                    activitiesCount = activities.size,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                                "admin_referentiels" -> AdminReferentielsScreen(
                                    categories = categoriesList,
                                    blocs = blocsList,
                                    onAddCategory = { viewModel.addCategory(it) },
                                    onDeleteCategory = { viewModel.deleteCategory(it) },
                                    onAddBloc = { viewModel.addBloc(it) },
                                    onDeleteBloc = { viewModel.deleteBloc(it) }
                                )
                                "admin_students" -> AdminStudentsScreen(
                                    students = studentsList
                                )
                                "admin_participations" -> AdminParticipationsScreen(
                                    participations = participations
                                )
                                "admin_requests" -> AdminRequestsScreen(
                                    participations = participations,
                                    onUpdateStatus = { id, status -> viewModel.updateParticipationStatus(id, status) }
                                )
                                "admin_reports" -> AdminReportsScreen(
                                    reports = reports,
                                    onAcceptReport = { id -> viewModel.acceptIncidentReport(id) },
                                    onRejectReport = { id -> viewModel.rejectIncidentReport(id) }
                                )
                                "admin_activities" -> AdminActivitiesScreen(
                                    activities = activities,
                                    onAddActivity = { viewModel.addActivity(it) },
                                    onUpdateActivity = { viewModel.updateActivity(it) },
                                    onDeleteActivity = { viewModel.deleteActivity(it) }
                                )
                                "admin_vouchers" -> AdminVouchersRewardsScreen(
                                    vouchers = vouchers,
                                    onAddVoucher = { viewModel.addVoucher(it) },
                                    onUpdateVoucher = { viewModel.updateVoucher(it) },
                                    onDeleteVoucher = { viewModel.deleteVoucher(it) }
                                )
                                "admin_leaderboard" -> LeaderboardScreen(
                                    entries = leaderboard
                                )
                                else -> AdminDashboardScreen(
                                    studentCount = studentsList.size,
                                    pendingRequestsCount = participations.count { it.status == ParticipationStatus.EN_ATTENTE },
                                    pendingReportsCount = reports.count { it.status == ReportStatus.EN_ATTENTE },
                                    activitiesCount = activities.size,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                            }
                        } else {
                            // Student Screens Navigation
                            when (currentRoute) {
                                "dashboard" -> DashboardScreen(
                                    student = student,
                                    activities = activities,
                                    onNavigateToActivities = { viewModel.navigateTo("activities") },
                                    onNavigateToLeaderboard = { viewModel.navigateTo("leaderboard") },
                                    onParticipate = { id -> viewModel.requestParticipation(id) }
                                )
                                "activities" -> ActivitiesScreen(
                                    activities = activities,
                                    onOpenReportDialog = { viewModel.openNewReportDialog() },
                                    onRequestParticipation = { id -> viewModel.requestParticipation(id) }
                                )
                                "participations" -> ParticipationsScreen(
                                    participations = participations
                                )
                                "reports" -> ReportsScreen(
                                    reports = reports,
                                    onOpenNewReportDialog = { viewModel.openNewReportDialog() }
                                )
                                "community_photos" -> CommunityPhotosScreen()
                                "vouchers" -> VouchersScreen(
                                    student = student
                                )
                                "leaderboard" -> LeaderboardScreen(
                                    entries = leaderboard
                                )
                                "profile" -> ProfileScreen(
                                    student = student,
                                    onSaveProfile = { firstName, lastName, email, phone, formation, bloc, bio ->
                                        viewModel.updateProfile(firstName, lastName, email, phone, formation, bloc, bio)
                                    }
                                )
                                else -> DashboardScreen(
                                    student = student,
                                    activities = activities,
                                    onNavigateToActivities = { viewModel.navigateTo("activities") },
                                    onNavigateToLeaderboard = { viewModel.navigateTo("leaderboard") },
                                    onParticipate = { id -> viewModel.requestParticipation(id) }
                                )
                            }
                        }

                        if (showNewReportDialog) {
                            NewReportDialog(
                                onDismiss = { viewModel.closeNewReportDialog() },
                                onSubmit = { title, location, description, imageUri ->
                                    viewModel.submitIncidentReport(title, location, description, imageUri)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
