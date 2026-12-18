package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CardCatalog
import com.example.data.CollectionRepository
import com.example.data.MissionCatalog
import com.example.model.CollectedCard
import com.example.model.PackOpeningRecord
import com.example.model.UserProfile
import com.example.ui.components.CardDetailDialog
import com.example.ui.components.DropRatesBottomSheet
import com.example.ui.components.ImpactFrameOverlay
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PackOpeningScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SobresTcgTheme
import com.example.ui.theme.VaultBackground
import com.example.ui.theme.VaultSurface
import com.example.viewmodel.CollectorViewModel
import com.example.viewmodel.UiState

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PACKS("packs", "Sobres", Icons.Rounded.Style, Icons.Outlined.Style, "nav_packs"),
    MISSIONS("missions", "Misiones", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_missions"),
    ALBUMS("albums", "Álbumes", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_albums"),
    PROFILE("profile", "Perfil", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SobresTcgTheme {
                CollectorApp()
            }
        }
    }
}

@Composable
private fun CollectorApp() {
    val viewModel: CollectorViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                CollectorViewModel(
                    repository = CollectionRepository(app)
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val cardsState by viewModel.collectedCardsState.collectAsStateWithLifecycle()
    val historyState by viewModel.packHistoryState.collectAsStateWithLifecycle()
    val characterImages by viewModel.characterImagesState.collectAsStateWithLifecycle()
    val uiMeta by viewModel.uiMeta.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.PACKS.route

    LaunchedEffect(currentRoute) {
        viewModel.ensureImagesLoaded()
    }

    LaunchedEffect(uiMeta.feedbackMessage) {
        val msg = uiMeta.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val profile: UserProfile? = (profileState as? UiState.Success)?.data
    val collectedCards: Map<String, CollectedCard> =
        (cardsState as? UiState.Success)?.data ?: emptyMap()
    val packHistory: List<PackOpeningRecord> =
        (historyState as? UiState.Success)?.data ?: emptyList()

    val isInitialLoading = profileState is UiState.Loading && cardsState is UiState.Loading
    val claimableMissionsCount = remember(profile) {
        MissionCatalog.evaluateMissions(profile).count { it.canClaim }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VaultBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = VaultSurface) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    if (dest == AppDestination.MISSIONS && claimableMissionsCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(claimableMissionsCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GoldPrimary,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldPrimary.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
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
                if (useNavRail) {
                    NavigationRail(containerColor = VaultSurface) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    if (dest == AppDestination.MISSIONS && claimableMissionsCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(claimableMissionsCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GoldPrimary,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldPrimary.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                if (isInitialLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldPrimary)
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.PACKS.route,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(AppDestination.PACKS.route) {
                            PackOpeningScreen(
                                profile = profile,
                                uiMeta = uiMeta,
                                characterImages = characterImages,
                                onSelectPackType = viewModel::selectPackType,
                                onOpenPack = viewModel::openSelectedPack,
                                onCardAction = viewModel::onCurrentCardAction,
                                onSkipToSummary = viewModel::skipToSummary,
                                onInspectCard = viewModel::inspectCard,
                                onFinishOpening = viewModel::finishPackOpening,
                                onShowDropRates = { viewModel.setShowDropRatesSheet(true) },
                                onClaimBonusCoins = viewModel::claimBonusCoins
                            )
                        }
                        composable(AppDestination.MISSIONS.route) {
                            MissionsScreen(
                                profile = profile,
                                claimingMissionId = uiMeta.claimingMissionId,
                                onClaimMission = viewModel::claimMission,
                                onGoToPacks = {
                                    navController.navigate(AppDestination.PACKS.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable(AppDestination.ALBUMS.route) {
                            AlbumsScreen(
                                collectedCards = collectedCards,
                                characterImages = characterImages,
                                uiMeta = uiMeta,
                                onSelectAlbum = viewModel::selectAlbum,
                                onSelectRarityFilter = viewModel::setRarityFilter,
                                onToggleOwnedOnly = viewModel::toggleOwnedOnly,
                                onInspectCard = viewModel::inspectCard
                            )
                        }
                        composable(AppDestination.PROFILE.route) {
                            ProfileScreen(
                                profile = profile,
                                collectedCards = collectedCards,
                                packHistory = packHistory,
                                onResetCollection = viewModel::resetCollection
                            )
                        }
                    }
                }
            }
        }
    }

    ImpactFrameOverlay(
        event = uiMeta.impactEvent,
        onFinished = viewModel::dismissImpactEvent
    )

    if (uiMeta.showDropRatesSheet) {
        DropRatesBottomSheet(
            onDismiss = { viewModel.setShowDropRatesSheet(false) }
        )
    }

    uiMeta.inspectedCardId?.let { cardId ->
        CardCatalog.findById(cardId)?.let { card ->
            val ownedCount = collectedCards[card.id]?.count ?: 0L
            CardDetailDialog(
                card = card,
                ownedCount = ownedCount,
                imageUrl = characterImages[card.id],
                onDismiss = { viewModel.inspectCard(null) }
            )
        }
    }
}
