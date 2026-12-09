package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AirlineSeatReclineNormal
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.SportsMotorsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.data.CalendarDate
import com.example.data.RouteStop
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.i18n.formatBusTime
import com.example.i18n.formatDuration
import com.example.i18n.formatFare
import com.example.i18n.formatJourneyDate
import com.example.i18n.formatNumber
import com.example.i18n.formatRating
import com.example.i18n.localizeDigits
import com.example.ui.components.CoachTypeBadge
import com.example.ui.components.openPhoneDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.components.pressScale
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SeatBookedDark
import com.example.ui.theme.SeatBookedLight
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusDetailsScreen(
    bus: BusInfo,
    journeyDate: CalendarDate,
    selectedSeats: List<String>,
    isFavorite: Boolean,
    isReminderSet: Boolean,
    reviews: List<BusReview>,
    effectiveRating: Double,
    effectiveReviewCount: Int,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onToggleSeat: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleReminder: () -> Unit,
    onSubmitReview: (rating: Int, author: String, comment: String) -> Unit,
    onDialerError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showReviewSheet by remember { mutableStateOf(false) }

    val fromLoc = BusData.locationById(bus.fromId)
    val toLoc = BusData.locationById(bus.toId)
    val busTitle = if (language == AppLanguage.BN) bus.nameBn else bus.name
    val routeText = if (language == AppLanguage.BN) {
        "${fromLoc.nameBn} → ${toLoc.nameBn}"
    } else {
        "${fromLoc.nameEn} → ${toLoc.nameEn}"
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StickyBookingBottomBar(
                bus = bus,
                selectedSeats = selectedSeats,
                language = language,
                strings = strings,
                navBottomPadding = navBottom,
                onCallSupervisor = {
                    openPhoneDialer(context, bus.supervisorPhone, onDialerError)
                },
            )
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 24.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 1. Header Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(top = statusTop + 6.dp, start = 8.dp, end = 12.dp, bottom = 14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("details_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.back,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = busTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "$routeText • ${formatJourneyDate(journeyDate, language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            IconButton(
                                onClick = onToggleReminder,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("details_reminder_button"),
                            ) {
                                Icon(
                                    imageVector = if (isReminderSet) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsNone,
                                    contentDescription = strings.setReminder,
                                    tint = if (isReminderSet) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("details_favorite_button"),
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = strings.navFavorites,
                                    tint = if (isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Schedule + Fare + Rating Summary Strip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CoachTypeBadge(type = bus.type, strings = strings)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = StarGold,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${formatRating(effectiveRating, language)} (${formatNumber(effectiveReviewCount, language)})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${formatBusTime(bus.departureTime, language)} → ${formatBusTime(bus.arrivalTime, language)} (${formatDuration(bus.durationMinutes, language)})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatFare(bus.fare, language),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${formatNumber(bus.availableSeatsCount, language)} ${strings.seatsLeftSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Reminder Pill
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                        ) {
                            Surface(
                                onClick = onToggleReminder,
                                shape = RoundedCornerShape(50),
                                color = if (isReminderSet) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.testTag("details_reminder_pill"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isReminderSet) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsNone,
                                        contentDescription = null,
                                        tint = if (isReminderSet) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isReminderSet) strings.reminderActive else strings.setReminder,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isReminderSet) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Supervisor Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                SupervisorCard(
                    bus = bus,
                    journeyDate = journeyDate,
                    selectedSeats = selectedSeats,
                    language = language,
                    strings = strings,
                    onCallNow = {
                        openPhoneDialer(context, bus.supervisorPhone, onDialerError)
                    },
                    onWhatsApp = {
                        val seatPart = if (selectedSeats.isNotEmpty()) {
                            " Seats: ${selectedSeats.joinToString(", ")}."
                        } else {
                            ""
                        }
                        val msg = "Assalamu Alaikum, I would like to inquire about ${bus.name} (${bus.departureTime}) on ${journeyDate.toIsoString()}.$seatPart"
                        openWhatsApp(context, bus.supervisorPhone, msg, onDialerError)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // 3. Tabs: Seat Plan | Boarding & Dropping | Reviews
            item {
                Spacer(modifier = Modifier.height(16.dp))
                val tabTitles = listOf(
                    strings.tabSeatPlan,
                    strings.tabBoardingDropping,
                    "${strings.tabReviews} (${formatNumber(reviews.size, language)})",
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = MaterialTheme.colorScheme.primary,
                                height = 3.dp,
                            )
                        }
                    },
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("details_tab_$idx"),
                        )
                    }
                }
            }

            // 4. Tab Content
            when (selectedTab) {
                0 -> {
                    item {
                        SeatPlanSection(
                            bus = bus,
                            selectedSeats = selectedSeats,
                            isDarkTheme = isDarkTheme,
                            language = language,
                            strings = strings,
                            onToggleSeat = onToggleSeat,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                1 -> {
                    item {
                        BoardingDroppingSection(
                            boardingPoints = bus.boardingPoints,
                            droppingPoints = bus.droppingPoints,
                            language = language,
                            strings = strings,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                2 -> {
                    item {
                        ReviewsOverviewSection(
                            effectiveRating = effectiveRating,
                            reviews = reviews,
                            totalReviewCount = effectiveReviewCount,
                            language = language,
                            strings = strings,
                            onWriteReviewClick = { showReviewSheet = true },
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    if (reviews.isEmpty()) {
                        item {
                            Text(
                                text = strings.noReviewsYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            )
                        }
                    } else {
                        items(reviews, key = { it.id }) { review ->
                            ReviewItemCard(
                                review = review,
                                language = language,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReviewSheet) {
        WriteReviewBottomSheet(
            strings = strings,
            onDismiss = { showReviewSheet = false },
            onSubmit = { rating, author, comment ->
                onSubmitReview(rating, author, comment)
                if (comment.trim().isNotEmpty()) {
                    showReviewSheet = false
                }
            },
        )
    }
}

@Composable
private fun SupervisorCard(
    bus: BusInfo,
    journeyDate: CalendarDate,
    selectedSeats: List<String>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onCallNow: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val supName = if (language == AppLanguage.BN) bus.supervisorNameBn else bus.supervisorName
    val displayPhone = localizeDigits(bus.supervisorPhone, language)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_supervisor_avatar),
                    contentDescription = supName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.supervisorLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = strings.verifiedSupervisor,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = supName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = displayPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onCallNow,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .pressScale()
                        .testTag("supervisor_call_now_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.callNow, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onWhatsApp,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("supervisor_whatsapp_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.whatsapp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SeatPlanSection(
    bus: BusInfo,
    selectedSeats: List<String>,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onToggleSeat: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember { ('A'..'J').toList() }
    val bookedSet = remember(bus.bookedSeats) { bus.bookedSeats.toSet() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Legend
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .padding(vertical = 10.dp, horizontal = 12.dp),
        ) {
            SeatLegendItem(
                label = strings.seatAvailable,
                boxColor = MaterialTheme.colorScheme.surface,
                borderColor = MaterialTheme.colorScheme.primary,
            )
            SeatLegendItem(
                label = strings.seatBooked,
                boxColor = if (isDarkTheme) SeatBookedDark else SeatBookedLight,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
            )
            SeatLegendItem(
                label = strings.seatSelected,
                boxColor = MaterialTheme.colorScheme.primary,
                borderColor = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Coach Chassis Outline
        Card(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp),
            ) {
                // Front windshield & Driver seat row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsBus,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.frontLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SportsMotorsports,
                            contentDescription = strings.driverLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.driverLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 10 Rows (A - J), 2+2 layout
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowLetter ->
                        val seat1 = "${rowLetter}1"
                        val seat2 = "${rowLetter}2"
                        val seat3 = "${rowLetter}3"
                        val seat4 = "${rowLetter}4"

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SeatButton(
                                    seatCode = seat1,
                                    isBooked = bookedSet.contains(seat1),
                                    isSelected = selectedSeats.contains(seat1),
                                    isDarkTheme = isDarkTheme,
                                    onClick = { onToggleSeat(seat1) },
                                )
                                SeatButton(
                                    seatCode = seat2,
                                    isBooked = bookedSet.contains(seat2),
                                    isSelected = selectedSeats.contains(seat2),
                                    isDarkTheme = isDarkTheme,
                                    onClick = { onToggleSeat(seat2) },
                                )
                            }

                            // Center Aisle
                            Text(
                                text = rowLetter.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp),
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SeatButton(
                                    seatCode = seat3,
                                    isBooked = bookedSet.contains(seat3),
                                    isSelected = selectedSeats.contains(seat3),
                                    isDarkTheme = isDarkTheme,
                                    onClick = { onToggleSeat(seat3) },
                                )
                                SeatButton(
                                    seatCode = seat4,
                                    isBooked = bookedSet.contains(seat4),
                                    isSelected = selectedSeats.contains(seat4),
                                    isDarkTheme = isDarkTheme,
                                    onClick = { onToggleSeat(seat4) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Selection Summary
        AnimatedVisibility(visible = selectedSeats.isNotEmpty()) {
            val totalFare = selectedSeats.size * bus.fare
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.selectedSeatsPrefix}: ${selectedSeats.joinToString(", ")}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = strings.noOnlineBookingNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${strings.totalLabel}\n${formatFare(totalFare, language)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatLegendItem(
    label: String,
    boxColor: Color,
    borderColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(boxColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(4.dp)),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SeatButton(
    seatCode: String,
    isBooked: Boolean,
    isSelected: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = when {
        isBooked -> if (isDarkTheme) SeatBookedDark else SeatBookedLight
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isBooked -> MaterialTheme.colorScheme.outlineVariant
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    }
    val textColor = when {
        isBooked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        isSelected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        enabled = !isBooked,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .size(width = 52.dp, height = 46.dp)
            .testTag("seat_$seatCode"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AirlineSeatReclineNormal,
                contentDescription = seatCode,
                tint = textColor,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = seatCode,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
        }
    }
}

@Composable
private fun BoardingDroppingSection(
    boardingPoints: List<RouteStop>,
    droppingPoints: List<RouteStop>,
    language: AppLanguage,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        TimelineStopsCard(
            title = strings.boardingPoints,
            stops = boardingPoints,
            dotColor = MaterialTheme.colorScheme.primary,
            language = language,
        )
        TimelineStopsCard(
            title = strings.droppingPoints,
            stops = droppingPoints,
            dotColor = MaterialTheme.colorScheme.secondary,
            language = language,
        )
    }
}

@Composable
private fun TimelineStopsCard(
    title: String,
    stops: List<RouteStop>,
    dotColor: Color,
    language: AppLanguage,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(14.dp))
            stops.forEachIndexed { index, stop ->
                val isLast = index == stops.lastIndex
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(20.dp)
                            .height(if (isLast) 20.dp else 46.dp),
                    ) {
                        val cx = size.width / 2f
                        val r = 5.dp.toPx()
                        drawCircle(
                            color = dotColor,
                            radius = r,
                            center = Offset(cx, 10.dp.toPx()),
                        )
                        if (!isLast) {
                            drawLine(
                                color = dotColor.copy(alpha = 0.35f),
                                start = Offset(cx, 18.dp.toPx()),
                                end = Offset(cx, size.height),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 0.dp else 14.dp),
                    ) {
                        Text(
                            text = if (language == AppLanguage.BN) stop.nameBn else stop.nameEn,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = formatBusTime(stop.time, language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewsOverviewSection(
    effectiveRating: Double,
    reviews: List<BusReview>,
    totalReviewCount: Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    onWriteReviewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val starCounts = remember(reviews) {
        val map = mutableMapOf(5 to 0, 4 to 0, 3 to 0, 2 to 0, 1 to 0)
        reviews.forEach { r ->
            val key = r.rating.coerceIn(1, 5)
            map[key] = (map[key] ?: 0) + 1
        }
        map
    }
    val totalSample = reviews.size.coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 18.dp),
                ) {
                    Text(
                        text = formatRating(effectiveRating, language),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.ratingOutOf5,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${formatNumber(totalReviewCount, language)} ${strings.reviewsLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    for (star in 5 downTo 1) {
                        val fraction = (starCounts[star] ?: 0).toFloat() / totalSample.toFloat()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatNumber(star, language),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(14.dp),
                            )
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            LinearProgressIndicator(
                                progress = { fraction.coerceIn(0.05f, 1f) },
                                color = StarGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onWriteReviewClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("write_review_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RateReview,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.writeReview, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ReviewItemCard(
    review: BusReview,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = review.author,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = review.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                repeat(5) { idx ->
                    Icon(
                        imageVector = if (idx < review.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WriteReviewBottomSheet(
    strings: LocalizedStrings,
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, author: String, comment: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rating by remember { mutableIntStateOf(5) }
    var author by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = strings.reviewSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.yourRating,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (star in 1..5) {
                    IconButton(
                        onClick = { rating = star },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "$star",
                            tint = StarGold,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text(strings.yourNameOptional) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text(strings.yourComment) },
                placeholder = { Text(strings.commentPlaceholder) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = { onSubmit(rating, author, comment) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_review_button"),
            ) {
                Text(strings.submitReview, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StickyBookingBottomBar(
    bus: BusInfo,
    selectedSeats: List<String>,
    language: AppLanguage,
    strings: LocalizedStrings,
    navBottomPadding: androidx.compose.ui.unit.Dp,
    onCallSupervisor: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = navBottomPadding),
        ) {
            val noteText = if (selectedSeats.isNotEmpty()) {
                val seatsJoined = selectedSeats.joinToString(", ")
                val total = formatFare(selectedSeats.size * bus.fare, language)
                "${strings.mentionSeatsNotePrefix} $seatsJoined ${strings.mentionSeatsNoteSuffix} • $total"
            } else {
                strings.noOnlineBookingNote
            }
            Text(
                text = noteText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selectedSeats.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selectedSeats.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onCallSupervisor,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .pressScale()
                    .testTag("sticky_call_supervisor_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.callSupervisorToBook,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
