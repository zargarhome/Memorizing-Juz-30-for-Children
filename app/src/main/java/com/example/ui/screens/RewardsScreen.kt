package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.Juz30SeedData
import com.example.data.local.KidProfileEntity
import com.example.data.local.RecordingEntity
import com.example.data.local.UserStatsEntity
import com.example.data.model.BadgeInfo
import com.example.data.model.NumberUtils
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.media.AudioPlaybackState
import com.example.ui.components.JoyfulAnimatedBackground
import com.example.ui.components.RecordingComparisonCard
import com.example.ui.components.RewardSticker
import com.example.ui.components.RewardStickerTile
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.StickerCelebrationDialog
import com.example.ui.components.bouncyClickable
import com.example.ui.components.formatRecordingSurahTitle
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.RoseRecord

private val avatarPalette = listOf(
    0xFF0D9488L,
    0xFFF59E0BL,
    0xFFF97316L,
    0xFF0EA5E9L,
    0xFF7C3AEDL,
    0xFFEC4899L
)

@Composable
fun RewardsScreen(
    userStats: UserStatsEntity,
    activeProfile: KidProfileEntity,
    allProfiles: List<KidProfileEntity>,
    favoriteAyahs: List<FavoriteAyahEntity>,
    totalStars: Int,
    badges: List<BadgeInfo>,
    stickers: List<RewardSticker>,
    recordings: List<RecordingEntity>,
    audioState: AudioPlaybackState,
    onPlayRecording: (RecordingEntity) -> Unit,
    onCompareSimultaneous: (RecordingEntity) -> Unit,
    onCompareSequential: (RecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onSetQariVolume: (Float) -> Unit,
    onSetKidVolume: (Float) -> Unit,
    onDeleteRecording: (RecordingEntity) -> Unit,
    onOpenFavoriteAyah: (Int, Int) -> Unit,
    onRemoveFavorite: (FavoriteAyahEntity) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onAddProfile: (String, Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onSelectReciter: (String) -> Unit,
    onToggleDarkTheme: () -> Unit,
    onUpdateKidName: (String) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val level = NumberUtils.kidLevelForStars(totalStars)
    val levelSpan = (level.nextLevelStars - level.minStars).coerceAtLeast(1)
    val levelProgress = ((totalStars - level.minStars).toFloat() / levelSpan).coerceIn(0f, 1f)
    var editingName by remember(activeProfile.name) { mutableStateOf(activeProfile.name) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var selectedSticker by remember { mutableStateOf<RewardSticker?>(null) }

    JoyfulAnimatedBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Illustrated Star & Level Banner
            item {
            Card(
                shape = RoundedCornerShape(30.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rewards_badge),
                        contentDescription = "آسمان پرستاره جوایز",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x55091B1F), Color(0xCC091B1F))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = HoneyGold
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFF3E2600), modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${totalStars.toPersianDigits()} ستاره",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF3E2600)
                                    )
                                }
                            }
                            Text(
                                text = "${activeProfile.totalPoints.toPersianDigits()} امتیاز",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${activeProfile.name} • سطح ${level.levelNumber.toPersianDigits()}: ${level.titleFa}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = "تا سطح بعدی ${(level.nextLevelStars - totalStars).coerceAtLeast(0).toPersianDigits()} ستاره دیگر باقی مانده!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = HoneyGold,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }

        // Multiple Kid Profiles Card (Siblings!)
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "پروفایل کودکان",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        OutlinedButton(
                            onClick = { showAddProfileDialog = true },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_kid_profile_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("افزودن کودک", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(allProfiles, key = { it.id }) { prof ->
                            val isActive = prof.id == activeProfile.id
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isActive) Color(prof.avatarHex).copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) Color(prof.avatarHex) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSwitchProfile(prof.id) }
                                    .testTag("profile_chip_${prof.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(prof.avatarHex))
                                    ) {
                                        if (isActive) {
                                            Icon(Icons.Rounded.Check, contentDescription = "فعال", tint = Color.White, modifier = Modifier.size(18.dp))
                                        } else {
                                            Text(
                                                text = prof.name.take(1),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = prof.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "${prof.totalPoints.toPersianDigits()} امتیاز",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                    if (allProfiles.size > 1 && !isActive) {
                                        IconButton(onClick = { onDeleteProfile(prof.id) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف پروفایل",
                                                tint = RoseRecord.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collectible Reward Sticker Album Section
        item {
            StaggeredReveal(delayMillis = 70) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_banner),
                            contentDescription = "آلبوم استیکرهای جایزه",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0x220F3D39),
                                            Color(0xC80F3D39),
                                            Color(0xEA0F3D39)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "آلبوم استیکرهای جایزه",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${stickers.count { it.isUnlocked }.toPersianDigits()} از ${stickers.size.toPersianDigits()} استیکر باز شده! روی هر کدام بزن",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }

        items(stickers.chunked(2), key = { it.first().id }) { rowStickers ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowStickers.forEach { sticker ->
                    RewardStickerTile(
                        sticker = sticker,
                        onClick = { selectedSticker = sticker },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowStickers.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Achievement Badges Grid
        item {
            Text(
                text = "نشان‌های افتخار من",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(badges.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { badge ->
                    BadgeCard(badge = badge, modifier = Modifier.weight(1f))
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Favorite Ayahs Section
        item {
            Text(
                text = "آیات برگزیده من",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (favoriteAyahs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = RoseRecord.copy(alpha = 0.6f), modifier = Modifier.size(28.dp))
                        Text(
                            text = "در هر سوره می‌توانی روی قلب کنار آیه بزنی تا آیه‌های مورد علاقه‌ات اینجا ذخیره شوند!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        } else {
            items(favoriteAyahs, key = { "${it.surahNumber}:${it.ayahNumber}" }) { fav ->
                val meta = Juz30SeedData.getSurahMeta(fav.surahNumber)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RoseRecord.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenFavoriteAyah(fav.surahNumber, fav.ayahNumber) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "سوره ${meta.persianName} • آیه ${fav.ayahNumber.toPersianDigits()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = fav.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onRemoveFavorite(fav) }) {
                            Icon(Icons.Rounded.Favorite, contentDescription = "حذف از برگزیده‌ها", tint = RoseRecord)
                        }
                    }
                }
            }
        }

        // My Voice Recordings Library
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.recordings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (audioState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CoralContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = audioState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF7C2D12),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        if (recordings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mic_practice),
                            contentDescription = "میکروفون تمرین",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "هنوز صدایی ضبط نکردی!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "وارد هر سوره شو و دکمه میکروفون را بزن تا صدای قشنگت اینجا ذخیره شود.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        } else {
            items(recordings, key = { it.id }) { rec ->
                RecordingComparisonCard(
                    recording = rec,
                    title = formatRecordingSurahTitle(rec),
                    isFeatured = false,
                    audioState = audioState,
                    onPlaySolo = { onPlayRecording(rec) },
                    onCompareSimultaneous = { onCompareSimultaneous(rec) },
                    onCompareSequential = { onCompareSequential(rec) },
                    onStopCompare = onStopAudio,
                    onSetQariVolume = onSetQariVolume,
                    onSetKidVolume = onSetKidVolume,
                    onDelete = { onDeleteRecording(rec) },
                    onJumpToAyah = { onOpenFavoriteAyah(rec.surahNumber, rec.ayahNumber) }
                )
            }
        }

        // Settings Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editingName,
                            onValueChange = { editingName = it },
                            label = { Text(stringResource(R.string.kid_name_label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kid_name_input")
                        )
                        Button(
                            onClick = { onUpdateKidName(editingName) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("save_kid_name_button")
                        ) {
                            Text("ذخیره")
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "قاری پیش‌فرض:",
                            style = MaterialTheme.typography.titleSmall
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(Juz30SeedData.reciters, key = { it.id }) { reciter ->
                                FilterChip(
                                    selected = userStats.selectedReciterId == reciter.id,
                                    onClick = { onSelectReciter(reciter.id) },
                                    label = { Text(reciter.nameFa) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "هدف تمرین روزانه: ${userStats.dailyGoalMinutes.toPersianDigits()} دقیقه",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Slider(
                            value = userStats.dailyGoalMinutes.toFloat(),
                            onValueChange = { onUpdateDailyGoal(it.toInt()) },
                            valueRange = 5f..30f,
                            steps = 4
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = EmeraldPrimary)
                            Text(
                                text = stringResource(R.string.dark_mode_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Switch(
                            checked = userStats.darkThemeEnabled,
                            onCheckedChange = { onToggleDarkTheme() },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }
                }
            }
        }
        }
    }

    selectedSticker?.let { activeSticker ->
        StickerCelebrationDialog(
            sticker = activeSticker,
            onDismiss = { selectedSticker = null }
        )
    }

    if (showAddProfileDialog) {
        var newName by remember { mutableStateOf("") }
        var pickedColor by remember { mutableLongStateOf(avatarPalette[1]) }
        AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("افزودن کودک جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("نام کودک") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("رنگ نشان را انتخاب کن:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        avatarPalette.forEach { hex ->
                            val selected = pickedColor == hex
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .clickable { pickedColor = hex }
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddProfile(newName.ifBlank { "قهرمان کوچک" }, pickedColor)
                        showAddProfileDialog = false
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("ایجاد پروفایل") }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeInfo,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (badge.iconKey) {
        "menu_book" -> Icons.Rounded.MenuBook
        "star" -> Icons.Rounded.Star
        "mic" -> Icons.Rounded.Mic
        "repeat" -> Icons.Rounded.Repeat
        "trophy" -> Icons.Rounded.EmojiEvents
        else -> Icons.Rounded.WorkspacePremium
    }
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked) HoneyContainer.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (badge.isUnlocked) 1.6.dp else 1.dp,
            color = if (badge.isUnlocked) HoneyGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (badge.isUnlocked) HoneyGold else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = badge.titleFa,
                        tint = if (badge.isUnlocked) Color.White else CoralJoy.copy(alpha = 0.45f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Text(
                text = badge.titleFa,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = badge.descFa,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (badge.isUnlocked) EmeraldPrimary else CoralContainer
            ) {
                Text(
                    text = if (badge.isUnlocked) "باز شد!" else badge.progressText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (badge.isUnlocked) Color.White else Color(0xFF7C2D12),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}
