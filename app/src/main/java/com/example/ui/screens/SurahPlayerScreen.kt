package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.Juz30SeedData
import com.example.data.local.RecordingEntity
import com.example.data.local.UserStatsEntity
import com.example.data.model.AyahItem
import com.example.data.model.NumberUtils
import com.example.data.model.NumberUtils.toArabicDigits
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.data.model.accentColor
import com.example.media.AudioPlaybackState
import com.example.media.PlaybackSource
import com.example.media.RecordingState
import com.example.ui.components.AudioEqualizerBars
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GentleFloatBox
import com.example.ui.components.JoyfulAnimatedBackground
import com.example.ui.components.LiveVoiceWaveform
import com.example.ui.components.RainbowStickerConfetti
import com.example.ui.components.ThreeStarRating
import com.example.ui.components.VoicePracticeCard
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.RoseRecord
import com.example.ui.viewmodel.ActiveSurahUiState
import com.example.ui.viewmodel.SurahLoadState

import com.example.data.model.SurahDownloadState
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySparkle

@Composable
fun SurahPlayerScreen(
    uiState: ActiveSurahUiState,
    userStats: UserStatsEntity,
    isMemorized: Boolean,
    starsEarned: Int,
    audioState: AudioPlaybackState,
    recordingState: RecordingState,
    downloadState: SurahDownloadState,
    favoriteAyahNumbers: Set<Int>,
    surahRecordings: List<RecordingEntity>,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onSelectAyah: (Int, Boolean) -> Unit,
    onPlayPauseAyah: () -> Unit,
    onPlaySpecificAyah: (AyahItem) -> Unit,
    onSetRepeatTarget: (Int) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onToggleContinuousLoop: () -> Unit,
    onToggleRepeatPause: () -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onClearAyahRange: () -> Unit,
    onToggleFavoriteAyah: (AyahItem) -> Unit,
    onDownloadSurahAudio: () -> Unit,
    onDeleteSurahAudio: () -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleHideArabic: () -> Unit,
    onToggleTranslation: () -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSelectReciter: (String) -> Unit,
    onToggleMemorized: () -> Unit,
    onToggleRecording: () -> Unit,
    onPlayRecording: (RecordingEntity) -> Unit,
    onCompareSimultaneous: (RecordingEntity) -> Unit,
    onCompareSequential: (RecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onSetQariVolume: (Float) -> Unit,
    onSetKidVolume: (Float) -> Unit,
    onDeleteRecording: (RecordingEntity) -> Unit,
    onClearError: () -> Unit,
    onClearBanner: () -> Unit,
    onDismissCelebration: () -> Unit,
    onStartSurahQuiz: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMicRationale by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleRecording()
        }
    }

    val requestMicOrRecord: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onToggleRecording()
        } else {
            showMicRationale = true
        }
    }

    val meta = uiState.surahMeta
    val accent = meta.accentColor()

    JoyfulAnimatedBackground(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "سوره ${meta.arabicName}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${meta.persianName} • ${meta.ayahCount.toPersianDigits()} آیه",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                            ThreeStarRating(earnedStars = starsEarned, starSize = 14.dp)
                        }
                    }

                    IconButton(
                        onClick = onToggleViewMode,
                        modifier = Modifier.testTag("player_view_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (uiState.isFlashcardMode) Icons.Rounded.ViewAgenda else Icons.Rounded.ViewCarousel,
                            contentDescription = if (uiState.isFlashcardMode) "نمای کل سوره" else "نمای کارت‌به‌کارت",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Content
            when (val load = uiState.loadState) {
                is SurahLoadState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = accent)
                            Text(
                                text = stringResource(R.string.loading_surah),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                is SurahLoadState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "نیاز به اینترنت",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = load.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onRetryLoad,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("retry_load_surah_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.retry))
                                }
                            }
                        }
                    }
                }

                is SurahLoadState.Success -> {
                    val ayahs = load.ayahs
                    val activeIdx = uiState.selectedAyahIndex.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))
                    val activeAyah = ayahs[activeIdx]
                    val ayahRecordings = surahRecordings.filter { it.ayahNumber == activeAyah.ayahNumber }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Error / Status Banner
                        if (audioState.errorMessage != null || recordingState.errorMessage != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = CoralContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onClearError() }
                                ) {
                                    Text(
                                        text = audioState.errorMessage ?: recordingState.errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF7C2D12),
                                        modifier = Modifier.padding(12.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        if (uiState.statusBanner != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = LeafContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onClearBanner() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LeafSuccess, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = uiState.statusBanner,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LeafSuccess
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Tools Row: Memorized button, Translation, Font Size
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = isMemorized,
                                    onClick = onToggleMemorized,
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            if (isMemorized) stringResource(R.string.memorized_badge)
                                            else stringResource(R.string.mark_memorized)
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LeafContainer,
                                        selectedLabelColor = LeafSuccess,
                                        selectedLeadingIconColor = LeafSuccess
                                    ),
                                    modifier = Modifier.testTag("toggle_memorized_button")
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = onToggleTranslation,
                                        modifier = Modifier.testTag("toggle_translation_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Translate,
                                            contentDescription = "نمایش یا مخفی کردن ترجمه فارسی",
                                            tint = if (userStats.showTranslation) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    }
                                    IconButton(onClick = { onAdjustFontScale(-0.1f) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "کوچک کردن فونت")
                                    }
                                    IconButton(onClick = { onAdjustFontScale(0.1f) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "بزرگ کردن فونت")
                                    }
                                }
                            }
                        }

                        // Offline Audio Download Bar
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    downloadState.isFullyDownloaded -> SkyContainer.copy(alpha = 0.72f)
                                    downloadState.isDownloading -> HoneyContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(enabled = !downloadState.isDownloading) {
                                        if (downloadState.isFullyDownloaded) onDeleteSurahAudio() else onDownloadSurahAudio()
                                    }
                                    .testTag("download_surah_audio_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (downloadState.isDownloading) {
                                            CircularProgressIndicator(
                                                color = HoneyGold,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (downloadState.isFullyDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.DownloadForOffline,
                                                contentDescription = null,
                                                tint = if (downloadState.isFullyDownloaded) SkySparkle else accent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Text(
                                            text = when {
                                                downloadState.isDownloading -> "در حال دانلود صوت... ${downloadState.downloadedCount.toPersianDigits()} از ${downloadState.totalCount.toPersianDigits()}"
                                                downloadState.isFullyDownloaded -> "صوت سوره آفلاین آماده است"
                                                else -> "دانلود صوت سوره برای حالت آفلاین"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    if (downloadState.isFullyDownloaded) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف صوت آفلاین",
                                            tint = RoseRecord.copy(alpha = 0.8f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Bismillah Banner (all Juz 30 surahs have Bismillah)
                        item {
                            Text(
                                text = Juz30SeedData.BISMILLAH,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = (24 * userStats.fontSizeScale).sp,
                                    color = accent
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (uiState.isFlashcardMode) {
                            // Big Glowing Interactive Flashcard for Memorization
                            item {
                                AnimatedContent(
                                    targetState = activeAyah,
                                    transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut() },
                                    label = "ayah_card_anim"
                                ) { ayah ->
                                    val isThisPlaying = audioState.isPlaying &&
                                        audioState.source == PlaybackSource.QARI &&
                                        audioState.currentSurah == ayah.surahNumber &&
                                        audioState.currentAyah == ayah.ayahNumber

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(30.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(
                                            width = if (isThisPlaying) 2.5.dp else 1.5.dp,
                                            color = if (isThisPlaying) HoneyGold else accent.copy(alpha = 0.35f)
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (isThisPlaying) 6.dp else 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            if (isThisPlaying) HoneyContainer.copy(alpha = 0.35f) else accent.copy(alpha = 0.05f),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                                .padding(horizontal = 22.dp, vertical = 24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = accent.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = "آیه ${ayah.ayahNumber.toPersianDigits()} از ${ayahs.size.toPersianDigits()}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = accent,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                                    )
                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    val isFav = ayah.ayahNumber in favoriteAyahNumbers
                                                    IconButton(
                                                        onClick = { onToggleFavoriteAyah(ayah) },
                                                        modifier = Modifier.testTag("favorite_ayah_button_${ayah.ayahNumber}")
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                            contentDescription = if (isFav) "حذف از علاقه‌مندی" else "افزودن به آیات برگزیده",
                                                            tint = if (isFav) RoseRecord else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                        )
                                                    }
                                                    AudioEqualizerBars(
                                                        isPlaying = isThisPlaying,
                                                        barColor = if (isThisPlaying) HoneyGold else accent.copy(alpha = 0.3f)
                                                    )
                                                }
                                            }

                                            // Arabic Ayah Text or Hidden Test Mode
                                            if (uiState.isArabicHiddenForTest) {
                                                Surface(
                                                    shape = RoundedCornerShape(22.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(110.dp)
                                                        .clickable { onToggleHideArabic() }
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(16.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Visibility,
                                                            contentDescription = null,
                                                            tint = accent,
                                                            modifier = Modifier.size(30.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text(
                                                            text = "حالا از حفظ بخوان! برای دیدن آیه لمس کن.",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.onBackground,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            } else {
                                                Text(
                                                    text = "${ayah.arabicText} ﴿${ayah.ayahNumber.toArabicDigits()}﴾",
                                                    style = MaterialTheme.typography.headlineLarge.copy(
                                                        fontFamily = AmiriQuranFontFamily,
                                                        fontSize = (31 * userStats.fontSizeScale).sp,
                                                        lineHeight = (54 * userStats.fontSizeScale).sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }

                                            AnimatedVisibility(visible = userStats.showTranslation && ayah.persianText.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = ayah.persianText,
                                                        style = MaterialTheme.typography.bodyLarge.copy(
                                                            fontSize = (15 * userStats.fontSizeScale.coerceAtMost(1.25f)).sp,
                                                            lineHeight = (26 * userStats.fontSizeScale.coerceAtMost(1.25f)).sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                    )
                                                }
                                            }

                                            // Hide / Reveal Memory Test Chip
                                            OutlinedButton(
                                                onClick = onToggleHideArabic,
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                                modifier = Modifier.testTag("hide_arabic_test_button")
                                            ) {
                                                Icon(
                                                    imageVector = if (uiState.isArabicHiddenForTest) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    if (uiState.isArabicHiddenForTest) stringResource(R.string.show_text)
                                                    else stringResource(R.string.hide_text_test)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Ayah Jump Pills
                            item {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    itemsIndexed(ayahs) { index, ayah ->
                                        val isSelected = index == activeIdx
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, if (isSelected) accent else MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .clickable { onSelectAyah(index, true) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = ayah.ayahNumber.toPersianDigits(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Full Surah Reading View
                            itemsIndexed(ayahs, key = { _, a -> a.ayahNumber }) { index, ayah ->
                                val isSelected = index == activeIdx
                                val isPlayingThis = audioState.isPlaying &&
                                    audioState.source == PlaybackSource.QARI &&
                                    audioState.currentSurah == ayah.surahNumber &&
                                    audioState.currentAyah == ayah.ayahNumber
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPlaySpecificAyah(ayah) },
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isPlayingThis) HoneyContainer.copy(alpha = 0.5f)
                                        else if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected || isPlayingThis) 1.5.dp else 1.dp,
                                        color = if (isPlayingThis) HoneyGold else if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${ayah.arabicText} ﴿${ayah.ayahNumber.toArabicDigits()}﴾",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = AmiriQuranFontFamily,
                                                fontSize = (26 * userStats.fontSizeScale).sp,
                                                lineHeight = (46 * userStats.fontSizeScale).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (userStats.showTranslation && ayah.persianText.isNotBlank()) {
                                            Text(
                                                text = ayah.persianText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Reciter Selector Row
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = stringResource(R.string.reciter_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(Juz30SeedData.reciters, key = { it.id }) { reciter ->
                                        val isSelected = userStats.selectedReciterId == reciter.id
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onSelectReciter(reciter.id) },
                                            label = { Text(reciter.nameFa) },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldPrimary,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("reciter_chip_${reciter.id}")
                                        )
                                    }
                                }
                            }
                        }

                        // Kids Voice Recording & Qari Comparison Studio Card
                        item {
                            VoicePracticeCard(
                                ayahNumber = activeAyah.ayahNumber,
                                recordingState = recordingState,
                                ayahRecordings = ayahRecordings,
                                audioState = audioState,
                                onListenQari = onPlayPauseAyah,
                                onToggleRecord = requestMicOrRecord,
                                onPlayRecording = onPlayRecording,
                                onCompareSimultaneous = onCompareSimultaneous,
                                onCompareSequential = onCompareSequential,
                                onStopAudio = onStopAudio,
                                onSetQariVolume = onSetQariVolume,
                                onSetKidVolume = onSetKidVolume,
                                onDeleteRecording = onDeleteRecording
                            )
                        }

                        // Direct Quiz Shortcut
                        item {
                            Button(
                                onClick = { onStartSurahQuiz(meta.number) },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HoneyContainer,
                                    contentColor = Color(0xFF5C3A00)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("player_start_quiz_button")
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = HoneyGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "آزمون شاد سوره ${meta.persianName}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    // Bottom Audio Player, Speed & Continuous Repetition Control Bar
                    TarteelControlBar(
                        activeAyahNumber = activeAyah.ayahNumber,
                        totalAyahs = ayahs.size,
                        audioState = audioState,
                        autoAdvance = uiState.autoAdvance,
                        rangeStartAyah = uiState.rangeStartAyah,
                        rangeEndAyah = uiState.rangeEndAyah,
                        accent = accent,
                        onPrev = { onSelectAyah((activeIdx - 1).coerceAtLeast(0), true) },
                        onPlayPause = onPlayPauseAyah,
                        onNext = { onSelectAyah((activeIdx + 1).coerceAtMost(ayahs.lastIndex), true) },
                        onSetRepeat = onSetRepeatTarget,
                        onSetSpeed = onSetPlaybackSpeed,
                        onToggleContinuousLoop = onToggleContinuousLoop,
                        onToggleRepeatPause = onToggleRepeatPause,
                        onOpenRangeDialog = { showRangeDialog = true },
                        onToggleAutoAdvance = onToggleAutoAdvance
                    )
                }
            }
        }

        // Custom Ayah Range Loop Picker Dialog
        if (showRangeDialog && uiState.loadState is SurahLoadState.Success) {
            val totalAyahs = uiState.loadState.ayahs.size.coerceAtLeast(1)
            var pickStart by remember(uiState.rangeStartAyah) {
                mutableStateOf((uiState.rangeStartAyah ?: 1).coerceIn(1, totalAyahs))
            }
            var pickEnd by remember(uiState.rangeEndAyah) {
                mutableStateOf((uiState.rangeEndAyah ?: totalAyahs).coerceIn(1, totalAyahs))
            }
            AlertDialog(
                onDismissRequest = { showRangeDialog = false },
                shape = RoundedCornerShape(28.dp),
                title = { Text("تکرار بازه‌ی دلخواه آیات") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "اگر چند آیه برایت سخت‌تر است، اینجا انتخاب کن تا فقط همان آیات پیاپی تکرار شوند:",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("از آیه:", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { pickStart = (pickStart - 1).coerceAtLeast(1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "کاهش شروع")
                                }
                                Text(
                                    text = pickStart.toPersianDigits(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent
                                )
                                IconButton(onClick = { pickStart = (pickStart + 1).coerceAtMost(totalAyahs) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "افزایش شروع")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تا آیه:", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { pickEnd = (pickEnd - 1).coerceAtLeast(1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "کاهش پایان")
                                }
                                Text(
                                    text = pickEnd.toPersianDigits(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent
                                )
                                IconButton(onClick = { pickEnd = (pickEnd + 1).coerceAtMost(totalAyahs) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "افزایش پایان")
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onSetAyahRange(pickStart, pickEnd)
                            showRangeDialog = false
                        },
                        shape = RoundedCornerShape(50)
                    ) { Text("فعال کن") }
                },
                dismissButton = {
                    Row {
                        if (uiState.rangeStartAyah != null) {
                            TextButton(onClick = {
                                onClearAyahRange()
                                showRangeDialog = false
                            }) { Text("پاک کردن") }
                        }
                        TextButton(onClick = { showRangeDialog = false }) { Text("بستن") }
                    }
                }
            )
        }

        // Celebration Dialog + Rainbow Confetti
        if (uiState.showCelebrationDialog) {
            Box(modifier = Modifier.fillMaxSize()) {
                RainbowStickerConfetti()
                AlertDialog(
                    onDismissRequest = onDismissCelebration,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(30.dp),
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GentleFloatBox(amplitude = 4.dp, durationMs = 1500) {
                                ThreeStarRating(earnedStars = 3, starSize = 40.dp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.celebration_title),
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    text = {
                        Text(
                            text = "ماشاالله! سوره ${meta.persianName} را با عشق تمرین کردی. حالا دوست داری آزمونش را بازی کنی؟",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onDismissCelebration()
                                onStartSurahQuiz(meta.number)
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(stringResource(R.string.take_surah_quiz))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onDismissCelebration) {
                            Text(stringResource(R.string.close))
                        }
                    }
                )
            }
        }

        // Friendly Microphone Permission Rationale Dialog
        if (showMicRationale) {
            AlertDialog(
                onDismissRequest = { showMicRationale = false },
                shape = RoundedCornerShape(28.dp),
                title = { Text(stringResource(R.string.mic_permission_title)) },
                text = { Text(stringResource(R.string.mic_permission_desc)) },
                confirmButton = {
                    Button(
                        onClick = {
                            showMicRationale = false
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(stringResource(R.string.mic_permission_allow))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMicRationale = false }) {
                        Text(stringResource(R.string.mic_permission_cancel))
                    }
                }
            )
        }
        }
    }
}

@Composable
private fun TarteelControlBar(
    activeAyahNumber: Int,
    totalAyahs: Int,
    audioState: AudioPlaybackState,
    autoAdvance: Boolean,
    rangeStartAyah: Int?,
    rangeEndAyah: Int?,
    accent: Color,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSetRepeat: (Int) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onToggleContinuousLoop: () -> Unit,
    onToggleRepeatPause: () -> Unit,
    onOpenRangeDialog: () -> Unit,
    onToggleAutoAdvance: () -> Unit
) {
    val isQariPlaying = audioState.isPlaying && audioState.source == PlaybackSource.QARI
    val repeatOptions = listOf(1, 3, 5, 7, 0) // 0 = ∞
    val speedOptions = listOf(
        0.65f to "۰.۶۵×",
        0.8f to "۰.۸×",
        1.0f to "۱×",
        1.2f to "۱.۲×"
    )
    val speedLabelFa = when {
        audioState.playbackSpeed <= 0.7f -> "خیلی کند"
        audioState.playbackSpeed < 0.95f -> "کند"
        audioState.playbackSpeed <= 1.05f -> "عادی"
        else -> "تند"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Playback Speed row (tailored for kids' slow Tarteel practice!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = stringResource(R.string.playback_speed_label),
                        tint = if (audioState.playbackSpeed < 1.0f) HoneyGold else accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.playback_speed_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                    if (audioState.playbackSpeed < 1.0f) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HoneyContainer
                        ) {
                            Text(
                                text = speedLabelFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5C3A00),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    speedOptions.forEach { (speed, label) ->
                        val isSelected = kotlin.math.abs(audioState.playbackSpeed - speed) < 0.04f
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) HoneyGold else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(32.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSetSpeed(speed) }
                                .testTag("speed_chip_${label}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) Color(0xFF3E2600) else MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Ayah Repeat & Continuous Sequential Loop row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Icon(
                        Icons.Rounded.Repeat,
                        contentDescription = stringResource(R.string.repeat_label),
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                items(repeatOptions) { count ->
                    val isSelected = audioState.repeatTarget == count
                    val label = if (count == 0) "∞" else "${count.toPersianDigits()}×"
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSetRepeat(count) }
                            .testTag("repeat_chip_$count")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 11.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
                item {
                    FilterChip(
                        selected = audioState.continuousSurahLoop,
                        onClick = onToggleContinuousLoop,
                        leadingIcon = {
                            Icon(
                                imageVector = if (audioState.continuousSurahLoop) Icons.Rounded.RepeatOn else Icons.Rounded.Repeat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.continuous_loop_label),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            selectedLeadingIconColor = accent
                        ),
                        modifier = Modifier.testTag("continuous_loop_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = audioState.repeatPauseEnabled,
                        onClick = onToggleRepeatPause,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.repeat_pause_label),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HoneyContainer,
                            selectedLabelColor = Color(0xFF5C3A00),
                            selectedLeadingIconColor = HoneyGold
                        ),
                        modifier = Modifier.testTag("repeat_pause_chip")
                    )
                }
                item {
                    val hasRange = rangeStartAyah != null && rangeEndAyah != null
                    FilterChip(
                        selected = hasRange,
                        onClick = onOpenRangeDialog,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (hasRange) "بازه ${rangeStartAyah!!.toPersianDigits()}-${rangeEndAyah!!.toPersianDigits()}" else "بازه آیه",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("custom_range_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = autoAdvance,
                        onClick = onToggleAutoAdvance,
                        label = { Text("ادامه", style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("auto_advance_chip")
                    )
                }
            }

            // Playback controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = onPrev,
                    enabled = activeAyahNumber > 1,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("player_prev_ayah_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.prev_ayah),
                        modifier = Modifier.size(34.dp)
                    )
                }

                // Big Joyful Play/Pause Button
                Surface(
                    shape = CircleShape,
                    color = accent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable { onPlayPause() }
                        .testTag("player_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            audioState.isPreparing && audioState.source == PlaybackSource.QARI -> {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            isQariPlaying -> {
                                Icon(
                                    Icons.Rounded.Pause,
                                    contentDescription = stringResource(R.string.pause_audio),
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.play_ayah),
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onNext,
                    enabled = activeAyahNumber < totalAyahs,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("player_next_ayah_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.next_ayah),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Live playback feedback badge (echo pause prompt, repeat progress, Surah loop cycle, speed)
            AnimatedVisibility(
                visible = audioState.isWaitingBetweenRepeats ||
                    audioState.continuousSurahLoop ||
                    (audioState.repeatTarget != 1 && (audioState.isPlaying || audioState.repeatDone > 0))
            ) {
                val statusParts = mutableListOf<String>()
                if (audioState.repeatTarget != 1) {
                    val targetText = if (audioState.repeatTarget == 0) "∞" else audioState.repeatTarget.toPersianDigits()
                    statusParts += "تکرار ${audioState.repeatDone.toPersianDigits()} از $targetText"
                }
                if (audioState.continuousSurahLoop) {
                    statusParts += "پیاپی • دور ${audioState.surahCycleCount.toPersianDigits()}"
                }
                if (audioState.playbackSpeed != 1.0f) {
                    statusParts += "سرعت $speedLabelFa"
                }
                val message = if (audioState.isWaitingBetweenRepeats) {
                    stringResource(R.string.repeat_echo_prompt)
                } else {
                    statusParts.joinToString(" • ")
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (audioState.isWaitingBetweenRepeats) HoneyContainer else accent.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (audioState.isWaitingBetweenRepeats) Color(0xFF5C3A00) else accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

