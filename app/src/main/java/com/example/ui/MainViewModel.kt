package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferencesRepository
import com.example.data.BusData
import com.example.data.BusInfo
import com.example.data.BusReview
import com.example.data.BusType
import com.example.data.CalendarDate
import com.example.data.PersistedState
import com.example.i18n.AppLanguage
import com.example.i18n.ThemePreference
import com.example.i18n.stringsFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    FAVORITES,
    REMINDERS,
    MORE,
}

sealed interface AppDestination {
    data object Tabs : AppDestination
    data object SearchResults : AppDestination
    data class BusDetails(val busId: String, val fromSearch: Boolean) : AppDestination
}

enum class BusTypeFilter { ALL, AC, NON_AC }
enum class TimeSlotFilter { ALL, MORNING, AFTERNOON, NIGHT }
enum class SortOption { TIME, PRICE, RATING }

data class SearchState(
    val fromId: String = "dhaka",
    val toId: String = "tarakandi",
    val selectedDate: CalendarDate = CalendarDate.today(),
    val busTypeFilter: BusTypeFilter = BusTypeFilter.ALL,
    val timeSlotFilter: TimeSlotFilter = TimeSlotFilter.ALL,
    val sortOption: SortOption = SortOption.TIME,
    val isLoading: Boolean = false,
)

data class MainUiState(
    val selectedTab: MainTab = MainTab.HOME,
    val destination: AppDestination = AppDestination.Tabs,
    val search: SearchState = SearchState(),
    val selectedSeats: List<String> = emptyList(),
    val persisted: PersistedState = PersistedState(),
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppPreferencesRepository(application.applicationContext)

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    private val _destination = MutableStateFlow<AppDestination>(AppDestination.Tabs)
    private val _searchState = MutableStateFlow(SearchState())
    private val _selectedSeats = MutableStateFlow<List<String>>(emptyList())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        _selectedTab,
        _destination,
        _searchState,
        _selectedSeats,
        repository.stateFlow,
    ) { tab, dest, search, seats, persisted ->
        MainUiState(
            selectedTab = tab,
            destination = dest,
            search = search,
            selectedSeats = seats,
            persisted = persisted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private fun currentStrings() = stringsFor(uiState.value.persisted.language)

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _destination.value = AppDestination.Tabs
    }

    fun navigateBack() {
        when (val current = _destination.value) {
            is AppDestination.BusDetails -> {
                _selectedSeats.value = emptyList()
                _destination.value = if (current.fromSearch) {
                    AppDestination.SearchResults
                } else {
                    AppDestination.Tabs
                }
            }
            is AppDestination.SearchResults -> {
                _destination.value = AppDestination.Tabs
            }
            is AppDestination.Tabs -> {
                if (_selectedTab.value != MainTab.HOME) {
                    _selectedTab.value = MainTab.HOME
                }
            }
        }
    }

    fun setFromLocation(id: String) {
        _searchState.update { state ->
            if (id == state.toId) {
                state.copy(fromId = id, toId = state.fromId)
            } else {
                state.copy(fromId = id)
            }
        }
    }

    fun setToLocation(id: String) {
        _searchState.update { state ->
            if (id == state.fromId) {
                state.copy(toId = id, fromId = state.toId)
            } else {
                state.copy(toId = id)
            }
        }
    }

    fun swapLocations() {
        _searchState.update { state ->
            state.copy(fromId = state.toId, toId = state.fromId)
        }
    }

    fun setJourneyDate(date: CalendarDate) {
        _searchState.update { it.copy(selectedDate = date) }
    }

    fun setBusTypeFilter(filter: BusTypeFilter) {
        _searchState.update { it.copy(busTypeFilter = filter) }
    }

    fun setTimeSlotFilter(filter: TimeSlotFilter) {
        _searchState.update { it.copy(timeSlotFilter = filter) }
    }

    fun setSortOption(option: SortOption) {
        _searchState.update { it.copy(sortOption = option) }
    }

    fun clearSearchFilters() {
        _searchState.update {
            it.copy(
                busTypeFilter = BusTypeFilter.ALL,
                timeSlotFilter = TimeSlotFilter.ALL,
            )
        }
    }

    fun searchBuses() {
        val state = _searchState.value
        if (state.fromId == state.toId) {
            showToast(currentStrings().sameRouteError)
            return
        }
        _destination.value = AppDestination.SearchResults
        triggerSkeletonLoading()
    }

    fun searchPopularRoute(fromId: String, toId: String) {
        _searchState.update {
            it.copy(
                fromId = fromId,
                toId = toId,
                selectedDate = CalendarDate.today(),
                busTypeFilter = BusTypeFilter.ALL,
                timeSlotFilter = TimeSlotFilter.ALL,
            )
        }
        _destination.value = AppDestination.SearchResults
        triggerSkeletonLoading()
    }

    fun swapRouteAndReload() {
        swapLocations()
        clearSearchFilters()
        triggerSkeletonLoading()
    }

    private fun triggerSkeletonLoading() {
        viewModelScope.launch {
            _searchState.update { it.copy(isLoading = true) }
            delay(420L)
            _searchState.update { it.copy(isLoading = false) }
        }
    }

    fun openBusDetails(busId: String, fromSearch: Boolean) {
        _selectedSeats.value = emptyList()
        _destination.value = AppDestination.BusDetails(busId = busId, fromSearch = fromSearch)
    }

    fun toggleSeat(seatCode: String, bus: BusInfo) {
        if (bus.bookedSeats.contains(seatCode)) return
        _selectedSeats.update { current ->
            if (current.contains(seatCode)) {
                current - seatCode
            } else {
                (current + seatCode).sorted()
            }
        }
    }

    fun toggleFavorite(busId: String) {
        viewModelScope.launch {
            val added = repository.toggleFavorite(busId)
            val s = currentStrings()
            showToast(if (added) s.toastFavoriteAdded else s.toastFavoriteRemoved)
        }
    }

    fun toggleReminderForCurrentDate(busId: String) {
        val dateIso = _searchState.value.selectedDate.toIsoString()
        val existing = uiState.value.persisted.reminders
            .firstOrNull { it.busId == busId && it.dateIso == dateIso }
        viewModelScope.launch {
            val s = currentStrings()
            if (existing != null) {
                repository.removeReminder(existing.id)
                showToast(s.toastReminderRemoved)
            } else {
                repository.setReminder(busId, dateIso)
                showToast(s.toastReminderSet)
            }
        }
    }

    fun removeReminder(reminderId: String) {
        viewModelScope.launch {
            repository.removeReminder(reminderId)
            showToast(currentStrings().toastReminderRemoved)
        }
    }

    fun submitReview(busId: String, rating: Int, author: String, comment: String) {
        val trimmed = comment.trim()
        if (trimmed.isEmpty()) {
            showToast(currentStrings().toastReviewEmpty)
            return
        }
        val authorDisplay = author.trim().ifEmpty {
            if (uiState.value.persisted.language == AppLanguage.BN) "যাত্রী" else "Passenger"
        }
        val dateLabel = if (uiState.value.persisted.language == AppLanguage.BN) "এইমাত্র" else "Just now"
        val review = BusReview(
            id = "usr_${System.currentTimeMillis()}",
            busId = busId,
            author = authorDisplay,
            rating = rating.coerceIn(1, 5),
            comment = trimmed,
            dateLabel = dateLabel,
        )
        viewModelScope.launch {
            repository.addReview(review)
            showToast(currentStrings().toastReviewSubmitted)
        }
    }

    fun toggleLanguage() {
        val next = if (uiState.value.persisted.language == AppLanguage.EN) {
            AppLanguage.BN
        } else {
            AppLanguage.EN
        }
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(theme)
        }
    }

    fun filteredBuses(state: MainUiState): List<BusInfo> {
        val search = state.search
        val base = BusData.BUSES.filter { bus ->
            bus.fromId == search.fromId && bus.toId == search.toId
        }.filter { bus ->
            when (search.busTypeFilter) {
                BusTypeFilter.ALL -> true
                BusTypeFilter.AC -> bus.type == BusType.AC
                BusTypeFilter.NON_AC -> bus.type == BusType.NON_AC
            }
        }.filter { bus ->
            val mins = bus.departureMinutes
            when (search.timeSlotFilter) {
                TimeSlotFilter.ALL -> true
                TimeSlotFilter.MORNING -> mins in (5 * 60) until (12 * 60)
                TimeSlotFilter.AFTERNOON -> mins in (12 * 60) until (17 * 60)
                TimeSlotFilter.NIGHT -> mins >= (17 * 60) || mins < (5 * 60)
            }
        }

        return when (search.sortOption) {
            SortOption.TIME -> base.sortedBy { it.departureMinutes }
            SortOption.PRICE -> base.sortedBy { it.fare }
            SortOption.RATING -> base.sortedByDescending { effectiveRating(it, state.persisted.userReviews) }
        }
    }

    fun reviewsForBus(bus: BusInfo, userReviews: List<BusReview>): List<BusReview> {
        val custom = userReviews.filter { it.busId == bus.id }
        return custom + bus.defaultReviews
    }

    fun effectiveRating(bus: BusInfo, userReviews: List<BusReview>): Double {
        val custom = userReviews.filter { it.busId == bus.id }
        if (custom.isEmpty()) return bus.rating
        val baseSum = bus.rating * bus.reviewCount
        val customSum = custom.sumOf { it.rating.toDouble() }
        val totalCount = bus.reviewCount + custom.size
        return (baseSum + customSum) / totalCount.coerceAtLeast(1)
    }

    fun effectiveReviewCount(bus: BusInfo, userReviews: List<BusReview>): Int =
        bus.reviewCount + userReviews.count { it.busId == bus.id }
}
