package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AirlineSeatReclineExtra
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TripOrigin
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BusData
import com.example.data.CalendarDate
import com.example.data.LocationItem
import com.example.data.OfferBanner
import com.example.data.PopularRoute
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.i18n.formatFare
import com.example.i18n.formatJourneyDate
import com.example.i18n.formatNumber
import com.example.ui.BusTypeFilter
import com.example.ui.SearchState
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.TarakandhiLogo
import com.example.ui.components.pressScale
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldVibrant
import java.util.Calendar
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    searchState: SearchState,
    language: AppLanguage,
    strings: LocalizedStrings,
    onToggleLanguage: () -> Unit,
    onSelectFrom: (String) -> Unit,
    onSelectTo: (String) -> Unit,
    onSwapLocations: () -> Unit,
    onSelectDate: (CalendarDate) -> Unit,
    onSelectBusType: (BusTypeFilter) -> Unit,
    onSearchClick: () -> Unit,
    onPopularRouteClick: (fromId: String, toId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val greeting = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> strings.greetingMorning
            in 12..16 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 1. Gradient Hero + Overlapping Floating Search Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Emerald Gradient Hero
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp + statusTopPadding)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldVibrant),
                                start = Offset.Zero,
                                end = Offset(900f, 700f),
                            ),
                        )
                        .drawBehind {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.06f),
                                radius = size.width * 0.45f,
                                center = Offset(size.width * 0.9f, size.height * 0.15f),
                            )
                            drawCircle(
                                color = AmberAccent.copy(alpha = 0.08f),
                                radius = size.width * 0.28f,
                                center = Offset(size.width * 0.1f, size.height * 0.85f),
                            )
                        }
                        .padding(
                            top = statusTopPadding + 14.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TarakandhiLogo(language = language, onDarkBackground = true)
                            LanguageTogglePill(
                                language = language,
                                onToggle = onToggleLanguage,
                                onDarkBackground = true,
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.greetingSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Floating Search Card overlapping the Hero
                FloatingSearchCard(
                    searchState = searchState,
                    language = language,
                    strings = strings,
                    onSelectFrom = onSelectFrom,
                    onSelectTo = onSelectTo,
                    onSwapLocations = onSwapLocations,
                    onSelectDate = onSelectDate,
                    onOpenDatePicker = { showDatePicker = true },
                    onSelectBusType = onSelectBusType,
                    onSearchClick = onSearchClick,
                    modifier = Modifier
                        .padding(top = statusTopPadding + 150.dp, start = 16.dp, end = 16.dp),
                )
            }
        }

        // 2. Auto-Sliding Offers Carousel
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = strings.specialOffers,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OffersCarousel(
                offers = BusData.OFFERS,
                language = language,
            )
        }

        // 3. Popular Routes Horizontal Cards
        item {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(
                title = strings.popularRoutes,
                subtitle = strings.popularRoutesSubtitle,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(BusData.POPULAR_ROUTES) { route ->
                    PopularRouteCard(
                        route = route,
                        language = language,
                        strings = strings,
                        onClick = { onPopularRouteClick(route.fromId, route.toId) },
                    )
                }
            }
        }

        // 4. Why Tarakandhi Express
        item {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(
                title = strings.whyTitle,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                WhyFeatureCard(
                    icon = Icons.Rounded.VerifiedUser,
                    title = strings.whyTrustedTitle,
                    subtitle = strings.whyTrustedDesc,
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f),
                )
                WhyFeatureCard(
                    icon = Icons.Rounded.Call,
                    title = strings.whyPhoneTitle,
                    subtitle = strings.whyPhoneDesc,
                    accent = AmberAccent,
                    modifier = Modifier.weight(1f),
                )
                WhyFeatureCard(
                    icon = Icons.Rounded.AirlineSeatReclineExtra,
                    title = strings.whyComfortTitle,
                    subtitle = strings.whyComfortDesc,
                    accent = EmeraldVibrant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showDatePicker) {
        val todayMillis = remember { CalendarDate.today().toMillisUtc() }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = searchState.selectedDate.toMillisUtc(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayMillis
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(CalendarDate.fromMillisUtc(millis))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(strings.today.let { if (language == AppLanguage.BN) "নির্বাচন করুন" else "Select" })
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun FloatingSearchCard(
    searchState: SearchState,
    language: AppLanguage,
    strings: LocalizedStrings,
    onSelectFrom: (String) -> Unit,
    onSelectTo: (String) -> Unit,
    onSwapLocations: () -> Unit,
    onSelectDate: (CalendarDate) -> Unit,
    onOpenDatePicker: () -> Unit,
    onSelectBusType: (BusTypeFilter) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fromLoc = BusData.locationById(searchState.fromId)
    val toLoc = BusData.locationById(searchState.toId)
    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapCount * 180f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "swapRotation",
    )

    val today = remember { CalendarDate.today() }
    val tomorrow = remember { CalendarDate.tomorrow() }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // From + To with floating Swap button
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocationDropdownField(
                        label = strings.fromLabel,
                        location = fromLoc,
                        icon = Icons.Rounded.TripOrigin,
                        iconTint = MaterialTheme.colorScheme.primary,
                        language = language,
                        onSelectLocation = onSelectFrom,
                        testTag = "from_dropdown",
                    )
                    LocationDropdownField(
                        label = strings.toLabel,
                        location = toLoc,
                        icon = Icons.Rounded.LocationOn,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        language = language,
                        onSelectLocation = onSelectTo,
                        testTag = "to_dropdown",
                    )
                }

                // Swap Floating Button aligned on the right between From & To
                Surface(
                    onClick = {
                        swapCount++
                        onSwapLocations()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 14.dp)
                        .size(48.dp)
                        .testTag("swap_locations_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = strings.swapCities,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(swapRotation),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Journey Date selector + Today / Tomorrow quick chips
            Text(
                text = strings.journeyDate,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    onClick = onOpenDatePicker,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("date_picker_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatJourneyDate(searchState.selectedDate, language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                FilterChip(
                    selected = searchState.selectedDate == today,
                    onClick = { onSelectDate(today) },
                    label = { Text(strings.today, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("chip_today"),
                )
                FilterChip(
                    selected = searchState.selectedDate == tomorrow,
                    onClick = { onSelectDate(tomorrow) },
                    label = { Text(strings.tomorrow, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("chip_tomorrow"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bus Type Chips
            Text(
                text = strings.busType,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(
                    BusTypeFilter.ALL to strings.typeAll,
                    BusTypeFilter.AC to strings.typeAc,
                    BusTypeFilter.NON_AC to strings.typeNonAc,
                ).forEach { (filter, label) ->
                    FilterChip(
                        selected = searchState.busTypeFilter == filter,
                        onClick = { onSelectBusType(filter) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("home_type_${filter.name.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Big Search Buses CTA
            Button(
                onClick = onSearchClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .pressScale()
                    .testTag("search_buses_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.searchBuses,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun LocationDropdownField(
    label: String,
    location: LocationItem,
    icon: ImageVector,
    iconTint: Color,
    language: AppLanguage,
    onSelectLocation: (String) -> Unit,
    testTag: String,
) {
    var expanded by remember { mutableStateOf(false) }
    val cityName = if (language == AppLanguage.BN) location.nameBn else location.nameEn
    val hubName = if (language == AppLanguage.BN) location.hubBn else location.hubEn

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag(testTag),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .padding(end = 38.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = hubName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            BusData.LOCATIONS.forEach { item ->
                val itemCity = if (language == AppLanguage.BN) item.nameBn else item.nameEn
                val itemHub = if (language == AppLanguage.BN) item.hubBn else item.hubEn
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = itemCity,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = itemHub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectLocation(item.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun OffersCarousel(
    offers: List<OfferBanner>,
    language: AppLanguage,
) {
    val pagerState = rememberPagerState(pageCount = { offers.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000L)
            if (offers.isNotEmpty()) {
                val next = (pagerState.currentPage + 1) % offers.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { index ->
            val offer = offers[index]
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = offer.imageRes),
                        contentDescription = if (language == AppLanguage.BN) offer.titleBn else offer.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE6052D1B),
                                        Color(0x99064A2C),
                                        Color(0x33000000),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmberAccent,
                        ) {
                            Text(
                                text = if (language == AppLanguage.BN) offer.badgeBn else offer.badgeEn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F1600),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Column {
                            Text(
                                text = if (language == AppLanguage.BN) offer.titleBn else offer.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (language == AppLanguage.BN) offer.subtitleBn else offer.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(offers.size) { idx ->
                val selected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (selected) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                        ),
                )
            }
        }
    }
}

@Composable
private fun PopularRouteCard(
    route: PopularRoute,
    language: AppLanguage,
    strings: LocalizedStrings,
    onClick: () -> Unit,
) {
    val from = BusData.locationById(route.fromId)
    val to = BusData.locationById(route.toId)
    val fromName = if (language == AppLanguage.BN) from.nameBn else from.nameEn
    val toName = if (language == AppLanguage.BN) to.nameBn else to.nameEn

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(198.dp)
            .clickable(onClick = onClick)
            .pressScale()
            .testTag("popular_route_${route.fromId}_${route.toId}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = fromName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = toName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${if (language == AppLanguage.BN) route.durationBn else route.durationEn} • ${formatNumber(route.busCount, language)} ${strings.typeAll}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formatFare(route.startingFare, language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = strings.tapToSearch,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WhyFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
