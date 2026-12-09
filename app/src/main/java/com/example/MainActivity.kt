package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BusData
import com.example.i18n.AppLanguage
import com.example.i18n.ThemePreference
import com.example.i18n.formatNumber
import com.example.i18n.stringsFor
import com.example.ui.AppDestination
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.screens.BusDetailsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.theme.TarakandhiTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            TarakandhiExpressApp(viewModel = viewModel)
        }
    }
}

@Composable
fun TarakandhiExpressApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val language = state.persisted.language
    val strings = remember(language) { stringsFor(language) }
    val systemDark = isSystemInDarkTheme()
    val isDark = when (state.persisted.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    TarakandhiTheme(
        darkTheme = isDark,
        isBangla = language == AppLanguage.BN,
    ) {
        val showBottomBar = state.destination is AppDestination.Tabs

        // If user is on a non-Home tab, hardware Back returns to Home tab
        if (state.destination is AppDestination.Tabs && state.selectedTab != MainTab.HOME) {
            BackHandler { viewModel.selectTab(MainTab.HOME) }
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            shape = RoundedCornerShape(14.dp),
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        TarakandhiBottomBar(
                            selectedTab = state.selectedTab,
                            favoritesCount = state.persisted.favoriteIds.size,
                            remindersCount = state.persisted.reminders.size,
                            language = language,
                            strings = strings,
                            onSelectTab = viewModel::selectTab,
                        )
                    }
                },
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
            ) { innerPadding ->
                AnimatedContent(
                    targetState = state.destination,
                    transitionSpec = {
                        when {
                            targetState is AppDestination.BusDetails ||
                                (targetState is AppDestination.SearchResults && initialState is AppDestination.Tabs) -> {
                                (slideInHorizontally(tween(240)) { it / 4 } + fadeIn(tween(220)))
                                    .togetherWith(fadeOut(tween(180)))
                            }
                            else -> {
                                fadeIn(tween(220)) togetherWith
                                    (slideOutHorizontally(tween(200)) { it / 5 } + fadeOut(tween(180)))
                            }
                        }
                    },
                    label = "rootDestination",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp),
                ) { dest ->
                    when (dest) {
                        is AppDestination.Tabs -> {
                            AnimatedContent(
                                targetState = state.selectedTab,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                                label = "tabSwitch",
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        searchState = state.search,
                                        language = language,
                                        strings = strings,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onSelectFrom = viewModel::setFromLocation,
                                        onSelectTo = viewModel::setToLocation,
                                        onSwapLocations = viewModel::swapLocations,
                                        onSelectDate = viewModel::setJourneyDate,
                                        onSelectBusType = viewModel::setBusTypeFilter,
                                        onSearchClick = viewModel::searchBuses,
                                        onPopularRouteClick = viewModel::searchPopularRoute,
                                    )

                                    MainTab.FAVORITES -> {
                                        val favBuses = remember(state.persisted.favoriteIds) {
                                            BusData.BUSES.filter { state.persisted.favoriteIds.contains(it.id) }
                                        }
                                        FavoritesScreen(
                                            favoriteBuses = favBuses,
                                            effectiveRating = { viewModel.effectiveRating(it, state.persisted.userReviews) },
                                            effectiveReviewCount = { viewModel.effectiveReviewCount(it, state.persisted.userReviews) },
                                            language = language,
                                            strings = strings,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onViewDetails = { id -> viewModel.openBusDetails(id, fromSearch = false) },
                                            onExploreClick = { viewModel.selectTab(MainTab.HOME) },
                                            onDialerError = { viewModel.showToast(strings.toastDialerError) },
                                        )
                                    }

                                    MainTab.REMINDERS -> RemindersScreen(
                                        reminders = state.persisted.reminders,
                                        language = language,
                                        strings = strings,
                                        onRemoveReminder = viewModel::removeReminder,
                                        onOpenBusDetails = { id -> viewModel.openBusDetails(id, fromSearch = false) },
                                        onExploreClick = { viewModel.selectTab(MainTab.HOME) },
                                        onDialerError = { viewModel.showToast(strings.toastDialerError) },
                                    )

                                    MainTab.MORE -> MoreScreen(
                                        language = language,
                                        themePreference = state.persisted.themePreference,
                                        strings = strings,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onSelectTheme = viewModel::setThemePreference,
                                        onDialerError = { viewModel.showToast(strings.toastDialerError) },
                                    )
                                }
                            }
                        }

                        is AppDestination.SearchResults -> {
                            val buses = remember(state.search, state.persisted.userReviews) {
                                viewModel.filteredBuses(state)
                            }
                            SearchResultsScreen(
                                searchState = state.search,
                                buses = buses,
                                favoriteIds = state.persisted.favoriteIds,
                                userReviews = state.persisted.userReviews,
                                effectiveRating = { viewModel.effectiveRating(it, state.persisted.userReviews) },
                                effectiveReviewCount = { viewModel.effectiveReviewCount(it, state.persisted.userReviews) },
                                language = language,
                                strings = strings,
                                onBack = viewModel::navigateBack,
                                onSelectTypeFilter = viewModel::setBusTypeFilter,
                                onSelectTimeFilter = viewModel::setTimeSlotFilter,
                                onSelectSort = viewModel::setSortOption,
                                onClearFilters = viewModel::clearSearchFilters,
                                onSwapRoute = viewModel::swapRouteAndReload,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onViewDetails = { id -> viewModel.openBusDetails(id, fromSearch = true) },
                                onDialerError = { viewModel.showToast(strings.toastDialerError) },
                            )
                        }

                        is AppDestination.BusDetails -> {
                            val bus = BusData.BUSES.firstOrNull { it.id == dest.busId } ?: BusData.BUSES.first()
                            val currentIso = state.search.selectedDate.toIsoString()
                            val isReminderSet = state.persisted.reminders.any {
                                it.busId == bus.id && it.dateIso == currentIso
                            }
                            val reviews = remember(bus.id, state.persisted.userReviews) {
                                viewModel.reviewsForBus(bus, state.persisted.userReviews)
                            }
                            BusDetailsScreen(
                                bus = bus,
                                journeyDate = state.search.selectedDate,
                                selectedSeats = state.selectedSeats,
                                isFavorite = state.persisted.favoriteIds.contains(bus.id),
                                isReminderSet = isReminderSet,
                                reviews = reviews,
                                effectiveRating = viewModel.effectiveRating(bus, state.persisted.userReviews),
                                effectiveReviewCount = viewModel.effectiveReviewCount(bus, state.persisted.userReviews),
                                isDarkTheme = isDark,
                                language = language,
                                strings = strings,
                                onBack = viewModel::navigateBack,
                                onToggleSeat = { seat -> viewModel.toggleSeat(seat, bus) },
                                onToggleFavorite = { viewModel.toggleFavorite(bus.id) },
                                onToggleReminder = { viewModel.toggleReminderForCurrentDate(bus.id) },
                                onSubmitReview = { rating, author, comment ->
                                    viewModel.submitReview(bus.id, rating, author, comment)
                                },
                                onDialerError = { viewModel.showToast(strings.toastDialerError) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarakandhiBottomBar(
    selectedTab: MainTab,
    favoritesCount: Int,
    remindersCount: Int,
    language: AppLanguage,
    strings: com.example.i18n.LocalizedStrings,
    onSelectTab: (MainTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.fillMaxWidth(),
    ) {
        val navColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.HOME,
            onClick = { onSelectTab(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = strings.navHome,
                )
            },
            label = { Text(strings.navHome, fontWeight = FontWeight.SemiBold) },
            colors = navColors,
            modifier = Modifier.testTag("nav_tab_home"),
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.FAVORITES,
            onClick = { onSelectTab(MainTab.FAVORITES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (favoritesCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color(0xFF1F1600),
                            ) {
                                Text(formatNumber(favoritesCount, language))
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (selectedTab == MainTab.FAVORITES) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.navFavorites,
                    )
                }
            },
            label = { Text(strings.navFavorites, fontWeight = FontWeight.SemiBold) },
            colors = navColors,
            modifier = Modifier.testTag("nav_tab_favorites"),
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.REMINDERS,
            onClick = { onSelectTab(MainTab.REMINDERS) },
            icon = {
                BadgedBox(
                    badge = {
                        if (remindersCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color(0xFF1F1600),
                            ) {
                                Text(formatNumber(remindersCount, language))
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (selectedTab == MainTab.REMINDERS) Icons.Filled.Notifications else Icons.Outlined.NotificationsNone,
                        contentDescription = strings.navReminders,
                    )
                }
            },
            label = { Text(strings.navReminders, fontWeight = FontWeight.SemiBold) },
            colors = navColors,
            modifier = Modifier.testTag("nav_tab_reminders"),
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.MORE,
            onClick = { onSelectTab(MainTab.MORE) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = strings.navMore,
                )
            },
            label = { Text(strings.navMore, fontWeight = FontWeight.SemiBold) },
            colors = navColors,
            modifier = Modifier.testTag("nav_tab_more"),
        )
    }
}
