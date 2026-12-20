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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.Juz30SeedData
import com.example.data.local.UserStatsEntity
import com.example.data.model.NumberUtils
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.data.model.SurahWithProgress
import com.example.data.model.accentColor
import com.example.ui.components.GentleFloatBox
import com.example.ui.components.GentlePulseBox
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.JoyfulAnimatedBackground
import com.example.ui.components.RewardSticker
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.StickerPreviewStrip
import com.example.ui.components.ThreeStarRating
import com.example.ui.components.TwinklingStarsBackdrop
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySparkle

import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.local.KidProfileEntity

@Composable
fun HomeScreen(
    userStats: UserStatsEntity,
    activeProfile: KidProfileEntity,
    allProfiles: List<KidProfileEntity>,
    totalStars: Int,
    surahs: List<SurahWithProgress>,
    stickers: List<RewardSticker>,
    onOpenSurah: (Int) -> Unit,
    onOpenAllSurahs: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenRewards: () -> Unit,
    onSwitchProfile: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    val memorizedCount = surahs.count { it.isMemorized }
    val kidLevel = NumberUtils.kidLevelForStars(totalStars)
    val continueSurah = surahs.firstOrNull { it.meta.number == activeProfile.lastSurahNumber }
        ?: surahs.firstOrNull()
    val starterSurahs = surahs.filter { it.meta.number in listOf(114, 113, 112, 108, 110, 103) }
    val selectedReciter = Juz30SeedData.getReciter(userStats.selectedReciterId)

    JoyfulAnimatedBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Playful Illustrated Hero Banner
            item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_garden),
                    contentDescription = "باغ زیبای قرآن",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Soft gradient overlay on the right side (RTL start) so Persian text pops crisply
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xD9FFFDF6),
                                    Color(0xF5FFFDF6)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top status pills: Stars & Streak
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GentlePulseBox(maxScale = 1.07f, durationMs = 1500) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.94f),
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "ستاره‌ها",
                                        tint = HoneyGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${totalStars.toPersianDigits()} ستاره",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF5C3A00)
                                    )
                                }
                            }
                        }

                        GentlePulseBox(maxScale = 1.06f, durationMs = 1200) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralContainer.copy(alpha = 0.96f),
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "روزهای تمرین پیاپی",
                                        tint = CoralJoy,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${activeProfile.streakDays.toPersianDigits()} روز",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF7C2D12)
                                    )
                                }
                            }
                        }
                    }

                    // Friendly Persian Greeting + Profile Switcher Pill
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "سلام ${activeProfile.name}!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F3D39)
                                )
                            )
                            if (allProfiles.size > 1) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(activeProfile.avatarHex).copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showProfileDialog = true }
                                        .testTag("home_profile_switcher_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Group,
                                            contentDescription = "تغییر کودک",
                                            tint = Color(activeProfile.avatarHex),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "تغییر",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF0F3D39)
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = Color(0xFF134E4A),
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldPrimary.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "سطح ${kidLevel.levelNumber.toPersianDigits()}: ${kidLevel.titleFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF0F3D39)
                                )
                            }
                        }
                    }
                }
            }
            if (showProfileDialog) {
                AlertDialog(
                    onDismissRequest = { showProfileDialog = false },
                    shape = RoundedCornerShape(28.dp),
                    title = { Text("انتخاب کودک") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allProfiles.forEach { prof ->
                                val isCurrent = prof.id == activeProfile.id
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            onSwitchProfile(prof.id)
                                            showProfileDialog = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(prof.avatarHex))
                                        )
                                        Text(
                                            text = prof.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${prof.totalPoints.toPersianDigits()} امتیاز",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showProfileDialog = false }) { Text("بستن") }
                    }
                )
            }
        }

        // Continue Memorizing Card with joyful gradient & twinkling stars
        if (continueSurah != null) {
            item {
                StaggeredReveal(delayMillis = 60) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .testTag("continue_surah_card")
                            .bouncyClickable { onOpenSurah(continueSurah.meta.number) },
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF14B8A6),
                                            EmeraldPrimary,
                                            Color(0xFF0F766E)
                                        )
                                    )
                                )
                        ) {
                            TwinklingStarsBackdrop(
                                color = Color(0xFFFEF08A),
                                modifier = Modifier.matchParentSize()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                GentleFloatBox(amplitude = 3.dp, durationMs = 2400) {
                                    IslamicStarBadge(
                                        number = continueSurah.meta.number,
                                        accentColor = HoneyGold,
                                        size = 58.dp
                                    )
                                }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.continue_learning),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "سوره ${continueSurah.meta.arabicName}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriQuranFontFamily,
                                    color = Color.White,
                                    fontSize = 26.sp
                                )
                            )
                            Text(
                                text = "${continueSurah.meta.persianName} • ${continueSurah.meta.ayahCount.toPersianDigits()} آیه • ${continueSurah.meta.meaningFa}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { continueSurah.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = HoneyGold,
                                trackColor = Color.White.copy(alpha = 0.28f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "شروع پخش",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Kid-Friendly Action Grid
        item {
            StaggeredReveal(delayMillis = 120) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_quiz),
                        subtitle = "ستاره بگیر!",
                        icon = Icons.Rounded.Quiz,
                        containerColor = HoneyContainer,
                        iconTint = HoneyGold,
                        onClick = onOpenQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_quiz_button")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.my_voice),
                        subtitle = "ضبط و تمرین",
                        icon = Icons.Rounded.Mic,
                        containerColor = CoralContainer,
                        iconTint = CoralJoy,
                        onClick = { onOpenSurah(continueSurah?.meta?.number ?: 114) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_record_voice_button")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.teacher_mode),
                        subtitle = selectedReciter.nameFa.substringBefore(" "),
                        icon = Icons.Rounded.RecordVoiceOver,
                        containerColor = SkyContainer,
                        iconTint = SkySparkle,
                        onClick = { onOpenSurah(continueSurah?.meta?.number ?: 114) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_teacher_mode_button")
                    )
                }
            }
        }

        // Juz 30 Progress Overview Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clickable { onOpenRewards() },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "سفر نورانی در جزء ۳۰",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${memorizedCount.toPersianDigits()} سوره حفظ‌شده از ۳۷ سوره • ${activeProfile.totalPoints.toPersianDigits()} امتیاز",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        LinearProgressIndicator(
                            progress = { (memorizedCount / 37f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EmeraldPrimary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${((memorizedCount * 100) / 37).toPersianDigits()}٪",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }
        }

        // Collectible Reward Stickers Preview Strip
        item {
            StaggeredReveal(delayMillis = 170) {
                StickerPreviewStrip(
                    stickers = stickers,
                    onOpenAlbum = onOpenRewards
                )
            }
        }

        // Recommended Starter Surahs Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.recommended_surahs),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Button(
                    onClick = onOpenAllSurahs,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("home_see_all_surahs_button")
                ) {
                    Text(text = "همه ۳۷ سوره", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(starterSurahs, key = { it.meta.number }) { item ->
                    StarterSurahCard(
                        surah = item,
                        onClick = { onOpenSurah(item.meta.number) }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(24.dp))
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, iconTint.copy(alpha = 0.28f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = Color(0xFF1E293B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF475569),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StarterSurahCard(
    surah: SurahWithProgress,
    onClick: () -> Unit
) {
    val accent = surah.meta.accentColor()
    Card(
        modifier = Modifier
            .width(154.dp)
            .bouncyClickable(onClick = onClick)
            .testTag("starter_surah_${surah.meta.number}"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.6.dp, accent.copy(alpha = 0.42f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IslamicStarBadge(
                number = surah.meta.number,
                accentColor = accent,
                size = 46.dp
            )
            Text(
                text = surah.meta.arabicName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 22.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = "${surah.meta.persianName} • ${surah.meta.ayahCount.toPersianDigits()} آیه",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                maxLines = 1
            )
            ThreeStarRating(earnedStars = surah.starsEarned, starSize = 18.dp)
        }
    }
}
