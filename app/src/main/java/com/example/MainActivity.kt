package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.AppShell
import com.example.ui.components.TopTab
import com.example.ui.screens.AdventureScreen
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SummonScreen
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CodyQuestTheme
import com.example.viewmodel.GameViewModel
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object AdventureRoute
@Serializable object QuestsRoute
@Serializable object SummonRoute
@Serializable object CollectionRoute
@Serializable object ProfileRoute
@Serializable data class LessonRoute(val lessonId: String)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            CodyQuestTheme {
                CodyQuestApp(windowSizeClass.widthSizeClass)
            }
        }
    }
}

@Composable
private fun CodyQuestApp(
    widthSizeClass: androidx.compose.material3.windowsizeclass.WindowWidthSizeClass,
    gameViewModel: GameViewModel = viewModel()
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val toastMsg by gameViewModel.toastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            gameViewModel.clearToast()
        }
    }

    val isLessonScreen = currentRoute.contains("LessonRoute")
    val activeTab = when {
        currentRoute.contains("AdventureRoute") -> TopTab.ADVENTURE
        currentRoute.contains("QuestsRoute") -> TopTab.QUESTS
        currentRoute.contains("SummonRoute") -> TopTab.SUMMON
        currentRoute.contains("CollectionRoute") -> TopTab.COLLECTION
        currentRoute.contains("ProfileRoute") -> TopTab.PROFILE
        else -> TopTab.HOME
    }

    fun navigateTop(tab: TopTab) {
        val dest: Any = when (tab) {
            TopTab.HOME -> HomeRoute
            TopTab.ADVENTURE -> AdventureRoute
            TopTab.QUESTS -> QuestsRoute
            TopTab.SUMMON -> SummonRoute
            TopTab.COLLECTION -> CollectionRoute
            TopTab.PROFILE -> ProfileRoute
        }
        navController.navigate(dest) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    AppShell(
        activeTab = activeTab,
        onSelectTab = ::navigateTop,
        profile = uiState.profile,
        widthSizeClass = widthSizeClass,
        snackbarHostState = snackbarHostState,
        showChrome = !isLessonScreen
    ) { innerPadding ->
        val profile = uiState.profile
        if (uiState.isLoading || profile == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AccentCyan)
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        profile = profile,
                        canIgnite = uiState.canIgnite,
                        onIgnite = { gameViewModel.igniteStreak() },
                        onOpenLesson = { id -> navController.navigate(LessonRoute(id)) },
                        onOpenAdventure = { navigateTop(TopTab.ADVENTURE) },
                        onOpenSummon = { navigateTop(TopTab.SUMMON) },
                        onOpenCollection = { navigateTop(TopTab.COLLECTION) }
                    )
                }
                composable<AdventureRoute> {
                    AdventureScreen(
                        profile = profile,
                        onOpenLesson = { id -> navController.navigate(LessonRoute(id)) }
                    )
                }
                composable<QuestsRoute> {
                    QuestsScreen(
                        profile = profile,
                        onClaimQuest = { id -> gameViewModel.claimQuest(id) }
                    )
                }
                composable<SummonRoute> {
                    SummonScreen(
                        profile = profile,
                        onSummon = { gameViewModel.summonCharacter() },
                        onMarkRaritySeen = { rarity -> gameViewModel.markRaritySeen(rarity) }
                    )
                }
                composable<CollectionRoute> {
                    CollectionScreen(
                        profile = profile,
                        onEquipCharacter = { id -> gameViewModel.equipCharacter(id) }
                    )
                }
                composable<ProfileRoute> {
                    ProfileScreen(
                        profile = profile,
                        onBuyHeart = { onErr -> gameViewModel.buyHeart(onErr) },
                        onSaveName = { name, onDone -> gameViewModel.updateDisplayName(name, onDone) },
                        onToggleSound = { gameViewModel.toggleSound() }
                    )
                }
                composable<LessonRoute> { entry ->
                    val args = entry.toRoute<LessonRoute>()
                    LessonScreen(
                        lessonId = args.lessonId,
                        profile = profile,
                        onStartLesson = { gameViewModel.startLesson() },
                        onCompleteLesson = { id, stars -> gameViewModel.completeLesson(id, stars) },
                        onBackToTrail = {
                            if (!navController.popBackStack()) {
                                navigateTop(TopTab.ADVENTURE)
                            }
                        },
                        onOpenProfile = {
                            navController.popBackStack()
                            navigateTop(TopTab.PROFILE)
                        }
                    )
                }
            }
        }
    }
}
