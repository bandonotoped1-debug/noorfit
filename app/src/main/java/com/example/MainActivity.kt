package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.NoorFitRepository
import com.example.notifications.HydrationReminderScheduler
import com.example.ui.NoorFitViewModel
import com.example.ui.UiState
import com.example.ui.components.IslamicGeometricBackdrop
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.SmoothTabTransition
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GuideProfileScreen
import com.example.ui.screens.HydrationFastingScreen
import com.example.ui.screens.NutritionWorkoutScreen
import com.example.ui.screens.attemptAutoSignIn
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.NoorFitTheme
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PearlText
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class NoorFitTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    BERANDA("Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    KALKULATOR("Kalkulator", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    HIDRASI("Hidrasi", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop),
    RENCANA("Rencana", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    PANDUAN("Panduan", Icons.Filled.MenuBook, Icons.Outlined.MenuBook)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorFitTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkingAutoSignIn = false
                },
                onUnauthenticated = {
                    checkingAutoSignIn = false
                },
                scope = scope
            )
        } else {
            checkingAutoSignIn = false
        }
    }

    val user = currentUser
    when {
        checkingAutoSignIn -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                IslamicGeometricBackdrop()
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = LuxuryGold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Menyiapkan NoorFit...", style = MaterialTheme.typography.titleMedium, color = LuminousGold)
                }
            }
        }
        user == null -> {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
        else -> {
            val uid = user.uid
            key(uid) {
                NoorFitAuthenticatedApp(
                    currentUserId = uid,
                    userDisplayName = user.displayName ?: "Muslim Sehat",
                    userEmail = user.email,
                    onSignOut = {
                        scope.launch {
                            withContext(NonCancellable) {
                                try {
                                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                                } catch (_: Exception) { }
                                finally {
                                    Firebase.auth.signOut()
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NoorFitAuthenticatedApp(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: NoorFitViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NoorFitViewModel(
                    repository = NoorFitRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(NoorFitTab.BERANDA) }
    val snackbarHostState = remember { SnackbarHostState() }

    if (activeTab != NoorFitTab.BERANDA) {
        BackHandler { activeTab = NoorFitTab.BERANDA }
    }

    LaunchedEffect(viewModel) {
        viewModel.statusMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Keep system hydration reminders synchronized with user's prayer & fasting settings
    val successData = (uiState as? UiState.Success)?.data
    LaunchedEffect(
        successData?.profile?.remindersEnabled,
        successData?.profile?.fastingActive,
        successData?.profile?.cityName,
        successData?.profile?.dailyWaterTargetMl
    ) {
        if (successData != null) {
            val notifPermOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
            if (notifPermOk || !successData.profile.remindersEnabled) {
                HydrationReminderScheduler.scheduleForSchedule(
                    context = context,
                    schedule = successData.schedule,
                    targetWaterMl = successData.profile.dailyWaterTargetMl.toInt(),
                    fastingActive = successData.profile.fastingActive,
                    enabled = successData.profile.remindersEnabled
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Box(modifier = Modifier.fillMaxSize()) {
            IslamicGeometricBackdrop()

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = ObsidianSurface.copy(alpha = 0.96f),
                            contentColor = PearlText,
                            tonalElevation = 0.dp
                        ) {
                            NoorFitTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = LuminousGold,
                                        indicatorColor = LuxuryGold,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = ObsidianSurface.copy(alpha = 0.92f),
                            contentColor = PearlText,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            NoorFitTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = LuminousGold,
                                        indicatorColor = LuxuryGold,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (val current = uiState) {
                            is UiState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = LuxuryGold, modifier = Modifier.size(44.dp))
                                }
                            }
                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LuxuryGlassCard {
                                        Text(
                                            text = "Kendala Koneksi Data",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = LuminousGold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = current.message,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = PearlText
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = onSignOut,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = LuxuryGold,
                                                contentColor = ObsidianVoid
                                            )
                                        ) {
                                            Text("Masuk Ulang")
                                        }
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val data = current.data
                                SmoothTabTransition(
                                    targetState = activeTab,
                                    transitionStyle = data.transitionStyle,
                                    modifier = Modifier.fillMaxSize()
                                ) { tab ->
                                    when (tab) {
                                        NoorFitTab.BERANDA -> DashboardScreen(
                                            state = data,
                                            onQuickWater = { ml, window -> viewModel.logWater(ml, window) },
                                            onToggleFasting = { active, fType -> viewModel.updateFastingMode(active, fType) },
                                            onToggleSunnahHabit = { id -> viewModel.toggleSunnahHabit(id) },
                                            onNavigateToHydration = { activeTab = NoorFitTab.HIDRASI },
                                            onNavigateToCalculators = { activeTab = NoorFitTab.KALKULATOR },
                                            onNavigateToNutrition = { activeTab = NoorFitTab.RENCANA }
                                        )
                                        NoorFitTab.KALKULATOR -> CalculatorScreen(
                                            state = data,
                                            isSaving = isSaving,
                                            onSaveBiometrics = { g, a, h, w, n, wa, hip, act, goal ->
                                                viewModel.saveBiometricsAndSnapshot(g, a, h, w, n, wa, hip, act, goal)
                                            }
                                        )
                                        NoorFitTab.HIDRASI -> HydrationFastingScreen(
                                            state = data,
                                            onLogWater = { ml, win, note -> viewModel.logWater(ml, win, note) },
                                            onDeleteLog = { id -> viewModel.deleteWaterLog(id) },
                                            onUpdateWaterTarget = { target -> viewModel.updateWaterTarget(target) },
                                            onToggleFasting = { active, fType -> viewModel.updateFastingMode(active, fType) },
                                            onToggleFastingCompleted = { done -> viewModel.toggleFastingCompleted(done) },
                                            onToggleReminders = { on -> viewModel.updateRemindersEnabled(on) }
                                        )
                                        NoorFitTab.RENCANA -> NutritionWorkoutScreen(
                                            state = data,
                                            onToggleMeal = { meal -> viewModel.toggleMealCompleted(meal) },
                                            onToggleWorkout = { wo -> viewModel.toggleWorkoutCompleted(wo) }
                                        )
                                        NoorFitTab.PANDUAN -> GuideProfileScreen(
                                            state = data,
                                            userEmail = userEmail,
                                            onSelectCity = { city -> viewModel.updateCity(city) },
                                            onUpdateCoordinates = { name, lat, lon ->
                                                viewModel.updateCoordinates(name, lat, lon)
                                            },
                                            onChangeTransitionStyle = { style -> viewModel.updateTransitionStyle(style) },
                                            onSignOut = onSignOut
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
