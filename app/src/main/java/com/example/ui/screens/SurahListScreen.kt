package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.data.model.SurahWithProgress
import com.example.data.model.accentColor
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.JoyfulAnimatedBackground
import com.example.ui.components.ThreeStarRating
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafSuccess
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.SkySparkle

private enum class SurahFilter(val labelFa: String) {
    ALL("همه (۳۷)"),
    EASY("ساده و کوتاه"),
    MEDIUM("متوسط"),
    MEMORIZED("حفظ‌شده"),
    PRACTICED("تمرین‌شده")
}

@Composable
fun SurahListScreen(
    surahs: List<SurahWithProgress>,
    downloadedSurahNumbers: Set<Int>,
    onOpenSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(SurahFilter.ALL) }

    val filteredSurahs = remember(surahs, searchQuery, selectedFilter) {
        val q = searchQuery.trim()
        surahs.filter { item ->
            val matchesFilter = when (selectedFilter) {
                SurahFilter.ALL -> true
                SurahFilter.EASY -> item.meta.difficulty == 1
                SurahFilter.MEDIUM -> item.meta.difficulty == 2
                SurahFilter.MEMORIZED -> item.isMemorized
                SurahFilter.PRACTICED -> item.practicedCount > 0 || item.isMemorized
            }
            val matchesQuery = q.isEmpty() ||
                item.meta.persianName.contains(q, ignoreCase = true) ||
                item.meta.arabicName.contains(q, ignoreCase = true) ||
                item.meta.meaningFa.contains(q, ignoreCase = true) ||
                item.meta.number.toString() == q ||
                item.meta.number.toPersianDigits() == q
            matchesFilter && matchesQuery
        }
    }

    JoyfulAnimatedBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.juz_30_title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "از سوره‌های کوتاه شروع کن و ستاره بگیر",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${surahs.count { it.isMemorized }.toPersianDigits()}/۳۷",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.search_surah_hint)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "جستجو")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("surah_search_input")
            )
        }

        // Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SurahFilter.entries) { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = filter.labelFa,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                )
            }
        }

        if (filteredSurahs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "سوره‌ای پیدا نشد!",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "نام دیگری را جستجو کن یا فیلتر «همه» را بزن.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSurahs, key = { it.meta.number }) { item ->
                    SurahCatalogRow(
                        item = item,
                        isAudioOffline = item.meta.number in downloadedSurahNumbers,
                        onClick = { onOpenSurah(item.meta.number) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
        }
    }
}

@Composable
private fun SurahCatalogRow(
    item: SurahWithProgress,
    isAudioOffline: Boolean,
    onClick: () -> Unit
) {
    val accent = item.meta.accentColor()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick)
            .testTag("surah_row_${item.meta.number}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (item.isMemorized) 1.8.dp else 1.2.dp,
            color = if (item.isMemorized) LeafSuccess.copy(alpha = 0.55f)
            else accent.copy(alpha = 0.28f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            (if (item.isMemorized) LeafSuccess else accent).copy(alpha = 0.07f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IslamicStarBadge(
                    number = item.meta.number,
                    accentColor = if (item.isMemorized) LeafSuccess else accent,
                    size = 50.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.meta.arabicName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = 23.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        if (item.isMemorized) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = LeafContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "حفظ‌شده",
                                        tint = LeafSuccess,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "حفظ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LeafSuccess
                                    )
                                }
                            }
                        } else if (isAudioOffline) {
                            Icon(
                                Icons.Rounded.OfflinePin,
                                contentDescription = "صوت آفلاین آماده است",
                                tint = SkySparkle,
                                modifier = Modifier.size(17.dp)
                            )
                        } else if (item.meta.hasOfflineSeed) {
                            Icon(
                                Icons.Rounded.CloudDone,
                                contentDescription = "متن آماده بدون اینترنت",
                                tint = EmeraldPrimary.copy(alpha = 0.7f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Text(
                        text = "${item.meta.persianName} (${item.meta.meaningFa}) • ${item.meta.ayahCount.toPersianDigits()} آیه • ${if (item.meta.isMeccan) "مکی" else "مدنی"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThreeStarRating(earnedStars = item.starsEarned, starSize = 16.dp)
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "باز کردن سوره",
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (item.practicedCount > 0 && !item.isMemorized) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accent,
                        trackColor = accent.copy(alpha = 0.16f)
                    )
                    Text(
                        text = "${item.practicedCount.toPersianDigits()} از ${item.meta.ayahCount.toPersianDigits()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                    )
                }
            }
        }
    }
}
