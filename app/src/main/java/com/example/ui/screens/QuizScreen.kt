package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.QuizResultEntity
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.data.model.QuizMode
import com.example.data.model.VisualWordIcon
import com.example.media.AudioPlaybackState
import com.example.media.PlaybackSource
import com.example.ui.components.AudioEqualizerBars
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GentleFloatBox
import com.example.ui.components.GentlePulseBox
import com.example.ui.components.JoyfulAnimatedBackground
import com.example.ui.components.RainbowStickerConfetti
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.ThreeStarRating
import com.example.ui.components.VisualWordIllustration
import com.example.ui.components.VisualWordOptionCard
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.BerryContainer
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseRecord
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySparkle
import com.example.ui.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    audioState: AudioPlaybackState,
    recentResults: List<QuizResultEntity>,
    onStartQuiz: (QuizMode, Int?) -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onToggleOrderOption: (Int) -> Unit,
    onReplayQuizAudio: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (quizState.isPlayingQuiz) {
        BackHandler { onExitToMenu() }
    }

    JoyfulAnimatedBackground(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
        when {
            !quizState.isPlayingQuiz -> {
                QuizMenuContent(
                    recentResults = recentResults,
                    onStartQuiz = { mode -> onStartQuiz(mode, null) }
                )
            }

            quizState.isFinished -> {
                QuizResultContent(
                    quizState = quizState,
                    onReplay = { onStartQuiz(quizState.selectedMode, quizState.focusSurahNumber) },
                    onExit = onExitToMenu
                )
            }

            else -> {
                QuizActiveContent(
                    quizState = quizState,
                    audioState = audioState,
                    onSubmitAnswer = onSubmitAnswer,
                    onToggleOrderOption = onToggleOrderOption,
                    onReplayQuizAudio = onReplayQuizAudio,
                    onNextQuestion = onNextQuestion,
                    onExit = onExitToMenu
                )
            }
        }
        }
    }
}

@Composable
private fun QuizMenuContent(
    recentResults: List<QuizResultEntity>,
    onStartQuiz: (QuizMode) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = HoneyContainer.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.quiz_title),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5C3A00)
                            )
                        )
                        Text(
                            text = stringResource(R.string.quiz_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF78350F)
                        )
                    }
                    GentleFloatBox(amplitude = 4.dp, durationMs = 2200) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quiz_trophy),
                            contentDescription = "جام طلایی آزمون قرآنی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "یک بازی انتخاب کن:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            StaggeredReveal(delayMillis = 20) {
                FeaturedVisualCompetitionCard(
                    onClick = { onStartQuiz(QuizMode.VISUAL_WORDS) }
                )
            }
        }

        item {
            StaggeredReveal(delayMillis = 60) {
                QuizModeCard(
                    mode = QuizMode.AUDIO_QUIZ,
                    icon = Icons.Rounded.Hearing,
                    containerColor = BerryContainer.copy(alpha = 0.9f),
                    accentColor = BerryPurple,
                    onClick = { onStartQuiz(QuizMode.AUDIO_QUIZ) }
                )
            }
        }

        item {
            StaggeredReveal(delayMillis = 90) {
                QuizModeCard(
                    mode = QuizMode.ORDER_AYAHS,
                    icon = Icons.Rounded.FormatListNumbered,
                    containerColor = LeafContainer.copy(alpha = 0.9f),
                    accentColor = LeafSuccess,
                    onClick = { onStartQuiz(QuizMode.ORDER_AYAHS) }
                )
            }
        }

        item {
            StaggeredReveal(delayMillis = 140) {
                QuizModeCard(
                    mode = QuizMode.GUESS_SURAH,
                    icon = Icons.Rounded.AutoStories,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                    accentColor = EmeraldPrimary,
                    onClick = { onStartQuiz(QuizMode.GUESS_SURAH) }
                )
            }
        }

        item {
            StaggeredReveal(delayMillis = 190) {
                QuizModeCard(
                    mode = QuizMode.COMPLETE_AYAH,
                    icon = Icons.Rounded.EditNote,
                    containerColor = CoralContainer.copy(alpha = 0.88f),
                    accentColor = CoralJoy,
                    onClick = { onStartQuiz(QuizMode.COMPLETE_AYAH) }
                )
            }
        }

        item {
            StaggeredReveal(delayMillis = 240) {
                QuizModeCard(
                    mode = QuizMode.MEANING_MATCH,
                    icon = Icons.Rounded.Translate,
                    containerColor = SkyContainer.copy(alpha = 0.9f),
                    accentColor = SkySparkle,
                    onClick = { onStartQuiz(QuizMode.MEANING_MATCH) }
                )
            }
        }

        if (recentResults.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "نتایج اخیر تو:",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(recentResults.take(4), key = { it.id }) { res ->
                val modeTitle = runCatching { QuizMode.valueOf(res.modeName).titleFa }.getOrDefault("آزمون قرآنی")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = modeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "امتیاز ${res.score.toPersianDigits()} از ${res.totalQuestions.toPersianDigits()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        ThreeStarRating(earnedStars = res.starsEarned, starSize = 20.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizModeCard(
    mode: QuizMode,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick)
            .testTag("quiz_mode_${mode.name.lowercase()}"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.4.dp, accentColor.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = mode.titleFa,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.titleFa,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = mode.subtitleFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155)
                )
            }
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "شروع",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedVisualCompetitionCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick)
            .testTag("quiz_mode_visual_words"),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0EA5E9),
                            Color(0xFF8B5CF6),
                            Color(0xFFEC4899)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFEF08A)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF713F12),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "جدید • مسابقه تصویری",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF713F12)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            VisualWordIcon.SUN to Color(0xFFFBBF24),
                            VisualWordIcon.FIG to Color(0xFFA855F7),
                            VisualWordIcon.KAABA to Color(0xFFF59E0B)
                        ).forEachIndexed { idx, (icon, color) ->
                            GentleFloatBox(amplitude = 3.dp, durationMs = 1700 + idx * 250) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.92f),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        VisualWordIllustration(
                                            icon = icon,
                                            accentColor = color,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = QuizMode.VISUAL_WORDS.titleFa,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = QuizMode.VISUAL_WORDS.subtitleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "شروع مسابقه تصویری",
                                tint = Color(0xFF7C3AED),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizActiveContent(
    quizState: QuizUiState,
    audioState: AudioPlaybackState,
    onSubmitAnswer: (Int) -> Unit,
    onToggleOrderOption: (Int) -> Unit,
    onReplayQuizAudio: () -> Unit,
    onNextQuestion: () -> Unit,
    onExit: () -> Unit
) {
    val question = quizState.questions.getOrNull(quizState.currentIndex) ?: return
    val progress = (quizState.currentIndex + 1).toFloat() / quizState.questions.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "خروج از آزمون")
            }
            Text(
                text = "سؤال ${(quizState.currentIndex + 1).toPersianDigits()} از ${quizState.questions.size.toPersianDigits()}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (quizState.comboStreak >= 2) {
                    GentlePulseBox {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CoralJoy
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "زنجیره پاسخ درست",
                                    tint = Color(0xFFFEF08A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${quizState.comboStreak.toPersianDigits()}×",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HoneyContainer
                ) {
                    Text(
                        text = "${quizState.score.toPersianDigits()} درست",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF5C3A00),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
            color = EmeraldPrimary,
            trackColor = MaterialTheme.colorScheme.primaryContainer
        )

        AnimatedContent(
            targetState = question,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.95f)) togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "quiz_q_anim"
        ) { q ->
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when (q.mode) {
                                    QuizMode.AUDIO_QUIZ -> BerryContainer
                                    QuizMode.VISUAL_WORDS -> Color(0xFFF3E8FF)
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = q.mode.titleFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (q.mode) {
                                        QuizMode.AUDIO_QUIZ -> BerryPurple
                                        QuizMode.VISUAL_WORDS -> Color(0xFF6D28D9)
                                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            if (q.mode == QuizMode.AUDIO_QUIZ) {
                                val isQuizAudioPlaying = audioState.isPlaying && audioState.source == PlaybackSource.QUIZ_AUDIO
                                val isQuizPreparing = audioState.isPreparing && audioState.source == PlaybackSource.QUIZ_AUDIO
                                Button(
                                    onClick = onReplayQuizAudio,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = BerryPurple),
                                    modifier = Modifier
                                        .height(58.dp)
                                        .testTag("quiz_replay_audio_button")
                                ) {
                                    if (isQuizPreparing) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isQuizAudioPlaying) "در حال پخش..." else "پخش تلاوت")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AudioEqualizerBars(isPlaying = isQuizAudioPlaying, barColor = Color.White)
                                }
                                if (quizState.isAnswerRevealed) {
                                    Text(
                                        text = q.promptArabic,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = AmiriQuranFontFamily,
                                            fontSize = 24.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                if (audioState.errorMessage != null) {
                                    Text(
                                        text = audioState.errorMessage,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseRecord,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Text(
                                    text = q.promptArabic,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 27.sp,
                                        lineHeight = 46.sp
                                    ),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            Text(
                                text = q.promptFa,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )

                            if (q.mode == QuizMode.VISUAL_WORDS && !q.audioUrl.isNullOrBlank()) {
                                val isHintPlaying = audioState.isPlaying && audioState.source == PlaybackSource.QUIZ_AUDIO
                                val isHintPreparing = audioState.isPreparing && audioState.source == PlaybackSource.QUIZ_AUDIO
                                OutlinedButton(
                                    onClick = onReplayQuizAudio,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.4.dp, BerryPurple.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BerryPurple),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("quiz_visual_audio_hint_button")
                                ) {
                                    if (isHintPreparing) {
                                        CircularProgressIndicator(
                                            color = BerryPurple,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.VolumeUp,
                                            contentDescription = "پخش صوت راهنما",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHintPlaying) "در حال پخش آیه..." else "پخش صوت آیه (راهنما)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    if (isHintPlaying) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        AudioEqualizerBars(isPlaying = true, barColor = BerryPurple)
                                    }
                                }
                            }
                        }
                    }
                }

                if (q.mode == QuizMode.ORDER_AYAHS) {
                    items(q.options.indices.toList()) { idx ->
                        val ayahText = q.options[idx]
                        val pickedOrder = quizState.selectedOrderIndices.indexOf(idx)
                        val isPicked = pickedOrder >= 0
                        val revealed = quizState.isAnswerRevealed
                        val trueIndex = q.orderedAyahsCorrect.indexOf(ayahText)
                        val isSlotCorrect = revealed && pickedOrder == trueIndex

                        val bgColor = when {
                            revealed && isSlotCorrect -> LeafContainer
                            revealed && !isSlotCorrect -> RoseContainer
                            isPicked -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderColor = when {
                            revealed && isSlotCorrect -> LeafSuccess
                            revealed && !isSlotCorrect -> RoseRecord
                            isPicked -> EmeraldPrimary
                            else -> MaterialTheme.colorScheme.outline
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = bgColor,
                            border = BorderStroke(if (isPicked || revealed) 2.dp else 1.2.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !revealed) { onToggleOrderOption(idx) }
                                .testTag("quiz_order_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        revealed && isSlotCorrect -> LeafSuccess
                                        revealed && !isSlotCorrect -> RoseRecord
                                        isPicked -> EmeraldPrimary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isPicked) (pickedOrder + 1).toPersianDigits() else "؟",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isPicked || revealed) Color.White else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                                Text(
                                    text = ayahText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 22.sp,
                                        lineHeight = 36.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                if (revealed && !isSlotCorrect && trueIndex >= 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = LeafContainer
                                    ) {
                                        Text(
                                            text = "درست: ${(trueIndex + 1).toPersianDigits()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LeafSuccess,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (q.mode == QuizMode.VISUAL_WORDS && q.visualOptions.isNotEmpty()) {
                    val rows = q.visualOptions.withIndex().toList().chunked(2)
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { (idx, visualOption) ->
                                val revealed = quizState.isAnswerRevealed
                                val isSelected = quizState.selectedOptionIndex == idx
                                val isCorrect = idx == q.correctIndex
                                StaggeredReveal(
                                    delayMillis = idx * 65,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    VisualWordOptionCard(
                                        option = visualOption,
                                        isSelected = isSelected,
                                        isCorrect = isCorrect,
                                        revealed = revealed,
                                        onClick = { onSubmitAnswer(idx) },
                                        modifier = Modifier.testTag("quiz_visual_option_$idx")
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(q.options.indices.toList()) { idx ->
                        val optionText = q.options[idx]
                        val revealed = quizState.isAnswerRevealed
                        val isSelected = quizState.selectedOptionIndex == idx
                        val isCorrect = idx == q.correctIndex

                        val bgColor = when {
                            !revealed -> MaterialTheme.colorScheme.surface
                            isCorrect -> LeafContainer
                            isSelected && !isCorrect -> RoseContainer
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                        }
                        val borderColor = when {
                            !revealed -> MaterialTheme.colorScheme.outline
                            isCorrect -> LeafSuccess
                            isSelected && !isCorrect -> RoseRecord
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = bgColor,
                            border = BorderStroke(if (revealed && (isCorrect || isSelected)) 2.dp else 1.2.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !revealed) { onSubmitAnswer(idx) }
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = optionText,
                                    style = if (q.mode == QuizMode.COMPLETE_AYAH) {
                                        MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriQuranFontFamily, fontSize = 24.sp)
                                    } else {
                                        MaterialTheme.typography.titleMedium
                                    },
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                if (revealed && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "درست", tint = LeafSuccess)
                                } else if (revealed && isSelected && !isCorrect) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = "نادرست", tint = RoseRecord)
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = quizState.isAnswerRevealed) {
                        val correct = if (q.mode == QuizMode.ORDER_AYAHS) {
                            quizState.isLastOrderCorrect
                        } else {
                            quizState.selectedOptionIndex == q.correctIndex
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (correct) LeafContainer else HoneyContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    correct && quizState.comboStreak >= 2 ->
                                        "${q.encouragementFa}  🔥 زنجیره ${quizState.comboStreak.toPersianDigits()} پاسخ درست پیاپی!"
                                    correct -> q.encouragementFa
                                    q.mode == QuizMode.VISUAL_WORDS ->
                                        "نزدیک بود! کلمه درست و معنی آن با قاب سبز مشخص شد."
                                    else -> "نزدیک بود! ترتیب یا جواب درست را روی کارت‌ها علامت زدیم."
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (correct) LeafSuccess else Color(0xFF5C3A00),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }

        if (quizState.isAnswerRevealed) {
            Button(
                onClick = onNextQuestion,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_next_button")
            ) {
                Text(
                    text = if (quizState.currentIndex + 1 < quizState.questions.size) "سؤال بعدی" else "دیدن نتیجه و ستاره‌ها",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun QuizResultContent(
    quizState: QuizUiState,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (quizState.lastStarsEarned >= 1) {
            RainbowStickerConfetti()
        }
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GentleFloatBox(amplitude = 5.dp, durationMs = 1700) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "جام پیروزی",
                        tint = HoneyGold,
                        modifier = Modifier.size(68.dp)
                    )
                }
                ThreeStarRating(earnedStars = quizState.lastStarsEarned, starSize = 40.dp)
                Text(
                    text = if (quizState.score == quizState.questions.size) "بی‌نظیر بودی قهرمان!"
                    else if (quizState.score >= (quizState.questions.size * 0.6f)) "آفرین! خیلی خوب جواب دادی!"
                    else "تلاش عالی بود! دوباره امتحان کن!",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${quizState.score.toPersianDigits()} جواب درست از ${quizState.questions.size.toPersianDigits()} سؤال",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HoneyContainer
                ) {
                    Text(
                        text = "+${quizState.lastStarsEarned.toPersianDigits()} ستاره جایزه گرفتی!",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF5C3A00),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                if (quizState.bestCombo >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = CoralJoy,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "بهترین زنجیره درست: ${quizState.bestCombo.toPersianDigits()} پیاپی!",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF7C2D12)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onReplay,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بازی دوباره", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = onExit,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("برگشت به منوی آزمون", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
