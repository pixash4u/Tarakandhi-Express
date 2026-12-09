package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusData
import com.example.data.BusInfo
import com.example.data.BusReview
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.i18n.formatJourneyDate
import com.example.i18n.formatNumber
import com.example.ui.BusTypeFilter
import com.example.ui.SearchState
import com.example.ui.SortOption
import com.example.ui.TimeSlotFilter
import com.example.ui.components.BusCardSkeleton
import com.example.ui.components.BusInfoCard
import com.example.ui.components.openPhoneDialer

@Composable
fun SearchResultsScreen(
    searchState: SearchState,
    buses: List<BusInfo>,
    favoriteIds: Set<String>,
    userReviews: List<BusReview>,
    effectiveRating: (BusInfo) -> Double,
    effectiveReviewCount: (BusInfo) -> Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onSelectTypeFilter: (BusTypeFilter) -> Unit,
    onSelectTimeFilter: (TimeSlotFilter) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onClearFilters: () -> Unit,
    onSwapRoute: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    onDialerError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val fromLoc = BusData.locationById(searchState.fromId)
    val toLoc = BusData.locationById(searchState.toId)
    val routeTitle = if (language == AppLanguage.BN) {
        "${fromLoc.nameBn} → ${toLoc.nameBn}"
    } else {
        "${fromLoc.nameEn} → ${toLoc.nameEn}"
    }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Sticky Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(top = statusTop)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("search_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${formatJourneyDate(searchState.selectedDate, language)} • ${formatNumber(buses.size, language)} ${strings.busesFoundSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onSwapRoute,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = strings.swapCities,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Filter Chips (Type + Departure Time)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = searchState.busTypeFilter == BusTypeFilter.ALL,
                            onClick = { onSelectTypeFilter(BusTypeFilter.ALL) },
                            label = { Text(strings.typeAll) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                    item {
                        FilterChip(
                            selected = searchState.busTypeFilter == BusTypeFilter.AC,
                            onClick = { onSelectTypeFilter(BusTypeFilter.AC) },
                            label = { Text(strings.typeAc) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                    item {
                        FilterChip(
                            selected = searchState.busTypeFilter == BusTypeFilter.NON_AC,
                            onClick = { onSelectTypeFilter(BusTypeFilter.NON_AC) },
                            label = { Text(strings.typeNonAc) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                    item {
                        val timeOptions = listOf(
                            TimeSlotFilter.ALL to strings.timeAll,
                            TimeSlotFilter.MORNING to strings.timeMorning,
                            TimeSlotFilter.AFTERNOON to strings.timeAfternoon,
                            TimeSlotFilter.NIGHT to strings.timeNight,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            timeOptions.forEach { (slot, label) ->
                                FilterChip(
                                    selected = searchState.timeSlotFilter == slot,
                                    onClick = { onSelectTimeFilter(slot) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Sort Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = strings.sortBy,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${strings.sortBy}:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf(
                        SortOption.TIME to strings.sortTime,
                        SortOption.PRICE to strings.sortPrice,
                        SortOption.RATING to strings.sortRating,
                    ).forEach { (option, label) ->
                        val active = searchState.sortOption == option
                        Surface(
                            onClick = { onSelectSort(option) },
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = if (active) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Results List / Skeleton / Empty State
        if (searchState.isLoading) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(3) {
                    BusCardSkeleton()
                }
            }
        } else if (buses.isEmpty()) {
            EmptySearchResults(
                strings = strings,
                onClearFilters = onClearFilters,
                onSwapRoute = onSwapRoute,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(buses, key = { it.id }) { bus ->
                    BusInfoCard(
                        bus = bus,
                        effectiveRating = effectiveRating(bus),
                        effectiveReviewCount = effectiveReviewCount(bus),
                        isFavorite = favoriteIds.contains(bus.id),
                        language = language,
                        strings = strings,
                        onToggleFavorite = { onToggleFavorite(bus.id) },
                        onViewDetails = { onViewDetails(bus.id) },
                        onCallToBook = {
                            openPhoneDialer(context, bus.supervisorPhone, onDialerError)
                        },
                    )
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun EmptySearchResults(
    strings: LocalizedStrings,
    onClearFilters: () -> Unit,
    onSwapRoute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(32.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_bus),
            contentDescription = strings.noBusesTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(170.dp)
                .clip(RoundedCornerShape(20.dp)),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = strings.noBusesTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.noBusesSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onClearFilters,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(strings.clearFilters)
            }
            Button(
                onClick = onSwapRoute,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(strings.swapAndRetry)
            }
        }
    }
}
