package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusInfo
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.ui.components.BusInfoCard
import com.example.ui.components.openPhoneDialer

@Composable
fun FavoritesScreen(
    favoriteBuses: List<BusInfo>,
    effectiveRating: (BusInfo) -> Double,
    effectiveReviewCount: (BusInfo) -> Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    onToggleFavorite: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    onExploreClick: () -> Unit,
    onDialerError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .padding(top = statusTop + 14.dp, start = 20.dp, end = 20.dp, bottom = 14.dp),
            ) {
                Text(
                    text = strings.favoritesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.favoritesSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (favoriteBuses.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_bus),
                    contentDescription = strings.emptyFavoritesTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp)),
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = strings.emptyFavoritesTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.emptyFavoritesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onExploreClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(strings.exploreBuses, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(favoriteBuses, key = { it.id }) { bus ->
                    BusInfoCard(
                        bus = bus,
                        effectiveRating = effectiveRating(bus),
                        effectiveReviewCount = effectiveReviewCount(bus),
                        isFavorite = true,
                        language = language,
                        strings = strings,
                        showRouteLabel = true,
                        onToggleFavorite = { onToggleFavorite(bus.id) },
                        onViewDetails = { onViewDetails(bus.id) },
                        onCallToBook = {
                            openPhoneDialer(context, bus.supervisorPhone, onDialerError)
                        },
                    )
                }
            }
        }
    }
}
