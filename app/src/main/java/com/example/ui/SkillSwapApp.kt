package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.RequestSwapDialog
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MySwapsScreen
import com.example.ui.screens.PostSkillScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.SkillSwapUiState
import com.example.ui.viewmodel.SkillSwapViewModel

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NavDestinations = listOf(
    NavDestination(AppTab.DISCOVER, R.string.nav_discover, Icons.Rounded.Explore, Icons.Outlined.Explore),
    NavDestination(AppTab.POST, R.string.nav_post, Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    NavDestination(AppTab.MATCHES, R.string.nav_matches, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(AppTab.SWAPS, R.string.nav_swaps, Icons.Rounded.SwapHoriz, Icons.Outlined.SwapHoriz),
    NavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
fun SkillSwapApp(viewModel: SkillSwapViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Back button from any secondary tab returns smoothly to Discover
    BackHandler(enabled = uiState.selectedTab != AppTab.DISCOVER) {
        viewModel.selectTab(AppTab.DISCOVER)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                SkillSwapNavigationRail(
                    selectedTab = uiState.selectedTab,
                    perfectMatchCount = uiState.perfectMatchCount,
                    pendingIncomingCount = uiState.pendingIncomingCount,
                    onTabSelected = viewModel::selectTab
                )
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SkillSwapSnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    SkillSwapScreenContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SkillSwapSnackbarHost(snackbarHostState) },
                bottomBar = {
                    SkillSwapBottomBar(
                        selectedTab = uiState.selectedTab,
                        perfectMatchCount = uiState.perfectMatchCount,
                        pendingIncomingCount = uiState.pendingIncomingCount,
                        onTabSelected = viewModel::selectTab
                    )
                }
            ) { innerPadding ->
                SkillSwapScreenContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }

    // Request Swap Modal
    uiState.swapModalPost?.let { targetPost ->
        RequestSwapDialog(
            post = targetPost,
            myOfferedSkills = uiState.profile.skillsOffered,
            onDismiss = viewModel::dismissSwapModal,
            onSend = { offer, message ->
                viewModel.sendSwapRequest(targetPost, offer, message)
            }
        )
    }
}

@Composable
private fun SkillSwapScreenContent(
    uiState: SkillSwapUiState,
    viewModel: SkillSwapViewModel,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Crossfade(
            targetState = uiState.selectedTab,
            animationSpec = tween(durationMillis = 200),
            label = "tab_crossfade"
        ) { tab ->
            when (tab) {
                AppTab.DISCOVER -> DiscoverScreen(
                    posts = uiState.filteredPosts,
                    totalPostCount = uiState.allPosts.size,
                    perfectMatchCount = uiState.perfectMatchCount,
                    searchQuery = uiState.searchQuery,
                    selectedCategory = uiState.selectedCategory,
                    activeRequestedPostIds = uiState.activeRequestedPostIds,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategorySelected = viewModel::selectCategory,
                    onResetFilters = viewModel::resetDiscoverFilters,
                    onRequestSwap = viewModel::openSwapModal,
                    onViewMySwaps = { viewModel.selectTab(AppTab.SWAPS) },
                    onViewMatches = { viewModel.selectTab(AppTab.MATCHES) }
                )

                AppTab.POST -> PostSkillScreen(
                    onSubmitPost = viewModel::submitSkillPost
                )

                AppTab.MATCHES -> MatchesScreen(
                    matches = uiState.matches,
                    activeRequestedPostIds = uiState.activeRequestedPostIds,
                    onRequestSwap = viewModel::openSwapModal,
                    onViewMySwaps = { viewModel.selectTab(AppTab.SWAPS) },
                    onGoToProfile = { viewModel.selectTab(AppTab.PROFILE) }
                )

                AppTab.SWAPS -> MySwapsScreen(
                    allSwaps = uiState.allSwaps,
                    filteredSwaps = uiState.filteredSwaps,
                    selectedFilter = uiState.selectedSwapFilter,
                    onFilterSelected = viewModel::selectSwapFilter,
                    onAcceptSwap = viewModel::acceptSwap,
                    onDeclineSwap = viewModel::declineSwap,
                    onCompleteSwap = viewModel::markSwapCompleted,
                    onCancelOutgoing = viewModel::cancelOutgoingSwap,
                    onExploreSkills = { viewModel.selectTab(AppTab.DISCOVER) }
                )

                AppTab.PROFILE -> ProfileScreen(
                    profile = uiState.profile,
                    totalCompletedSwaps = uiState.totalCompletedSwaps,
                    ownPostCount = uiState.ownPostCount,
                    onUpdateProfile = viewModel::updateProfileDetails,
                    onAddOfferedSkill = viewModel::addOfferedSkill,
                    onRemoveOfferedSkill = viewModel::removeOfferedSkill,
                    onAddWantedSkill = viewModel::addWantedSkill,
                    onRemoveWantedSkill = viewModel::removeWantedSkill
                )
            }
        }
    }
}

@Composable
private fun SkillSwapBottomBar(
    selectedTab: AppTab,
    perfectMatchCount: Int,
    pendingIncomingCount: Int,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        NavDestinations.forEach { dest ->
            val selected = selectedTab == dest.tab
            val badgeCount = when (dest.tab) {
                AppTab.MATCHES -> perfectMatchCount
                AppTab.SWAPS -> pendingIncomingCount
                else -> 0
            }

            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(dest.tab) },
                icon = {
                    NavIconWithBadge(
                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = stringResource(dest.labelRes),
                        badgeCount = badgeCount
                    )
                },
                label = {
                    Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_tab_${dest.tab.route}")
            )
        }
    }
}

@Composable
private fun SkillSwapNavigationRail(
    selectedTab: AppTab,
    perfectMatchCount: Int,
    pendingIncomingCount: Int,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavDestinations.forEach { dest ->
            val selected = selectedTab == dest.tab
            val badgeCount = when (dest.tab) {
                AppTab.MATCHES -> perfectMatchCount
                AppTab.SWAPS -> pendingIncomingCount
                else -> 0
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onTabSelected(dest.tab) },
                icon = {
                    NavIconWithBadge(
                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = stringResource(dest.labelRes),
                        badgeCount = badgeCount
                    )
                },
                label = {
                    Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("nav_rail_${dest.tab.route}")
            )
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(text = if (badgeCount > 9) "9+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

@Composable
private fun SkillSwapSnackbarHost(snackbarHostState: SnackbarHostState) {
    SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
            snackbarData = data,
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
