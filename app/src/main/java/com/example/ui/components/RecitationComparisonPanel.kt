package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.Juz30SeedData
import com.example.data.local.RecordingEntity
import com.example.data.model.NumberUtils
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.media.AudioPlaybackState
import com.example.media.ComparePhase
import com.example.media.PlaybackSource
import com.example.media.RecordingState
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.RoseRecord
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySparkle

/**
 * Interactive Voice Recording & Qari Comparison Studio for the active ayah.
 * Allows kids to listen to the Qari, record their own voice, and compare via
 * synchronized simultaneous playback or sequential Qari-then-Kid playback.
 */
@Composable
fun VoicePracticeCard(
    ayahNumber: Int,
    recordingState: RecordingState,
    ayahRecordings: List<RecordingEntity>,
    audioState: AudioPlaybackState,
    onListenQari: () -> Unit,
    onToggleRecord: () -> Unit,
    onPlayRecording: (RecordingEntity) -> Unit,
    onCompareSimultaneous: (RecordingEntity) -> Unit,
    onCompareSequential: (RecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onSetQariVolume: (Float) -> Unit,
    onSetKidVolume: (Float) -> Unit,
    onDeleteRecording: (RecordingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    val isQariPlayingThis = audioState.isPlaying &&
        audioState.source == PlaybackSource.QARI &&
        audioState.currentAyah == ayahNumber

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (recordingState.isRecording) CoralContainer.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (recordingState.isRecording) 2.dp else 1.dp,
            color = if (recordingState.isRecording) RoseRecord else CoralJoy.copy(alpha = 0.35f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Record Mic Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "تمرین روخوانی آیه ${ayahNumber.toPersianDigits()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (recordingState.isRecording) {
                            "در حال ضبط صدای قشنگت... ${NumberUtils.formatDurationMs(recordingState.elapsedMs)}"
                        } else {
                            "ضبط کن و با صوت ترتیل قاری هم‌خوانی و مقایسه کن!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (recordingState.isRecording) RoseRecord else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = if (recordingState.isRecording) RoseRecord else CoralJoy,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(56.dp)
                        .scale(if (recordingState.isRecording) pulseScale else 1f)
                        .clip(CircleShape)
                        .clickable { onToggleRecord() }
                        .testTag("record_voice_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (recordingState.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (recordingState.isRecording) stringResource(R.string.stop_recording) else stringResource(R.string.record_voice),
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Quick "Listen to Qari before recording" pill
            if (!recordingState.isRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onListenQari,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("studio_listen_qari_button")
                    ) {
                        Icon(
                            imageVector = if (isQariPlayingThis) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isQariPlayingThis) "توقف قاری" else stringResource(R.string.listen_qari_first),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary
                        )
                    }
                    if (ayahRecordings.isNotEmpty()) {
                        Text(
                            text = "${ayahRecordings.size.toPersianDigits()} ضبط آماده مقایسه",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            // Live Waveform when recording
            AnimatedVisibility(visible = recordingState.isRecording) {
                LiveVoiceWaveform(
                    amplitude = recordingState.amplitude,
                    isRecording = recordingState.isRecording,
                    barColor = RoseRecord,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Highlighted Comparison Studio for Latest Recording + Older Takes List
            if (ayahRecordings.isNotEmpty()) {
                val latest = ayahRecordings.first()
                RecordingComparisonCard(
                    recording = latest,
                    title = "آخرین ضبط من • ${NumberUtils.formatDurationMs(latest.durationMs)}",
                    isFeatured = true,
                    audioState = audioState,
                    onPlaySolo = { onPlayRecording(latest) },
                    onCompareSimultaneous = { onCompareSimultaneous(latest) },
                    onCompareSequential = { onCompareSequential(latest) },
                    onStopCompare = onStopAudio,
                    onSetQariVolume = onSetQariVolume,
                    onSetKidVolume = onSetKidVolume,
                    onDelete = { onDeleteRecording(latest) }
                )

                if (ayahRecordings.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ضبط‌های قبلی این آیه:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        )
                        ayahRecordings.drop(1).take(3).forEachIndexed { idx, rec ->
                            RecordingComparisonCard(
                                recording = rec,
                                title = "تمرین قبلی ${(idx + 1).toPersianDigits()} • ${NumberUtils.formatDurationMs(rec.durationMs)}",
                                isFeatured = false,
                                audioState = audioState,
                                onPlaySolo = { onPlayRecording(rec) },
                                onCompareSimultaneous = { onCompareSimultaneous(rec) },
                                onCompareSequential = { onCompareSequential(rec) },
                                onStopCompare = onStopAudio,
                                onSetQariVolume = onSetQariVolume,
                                onSetKidVolume = onSetKidVolume,
                                onDelete = { onDeleteRecording(rec) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable Comparison Card used in both SurahPlayerScreen and RewardsScreen.
 */
@Composable
fun RecordingComparisonCard(
    recording: RecordingEntity,
    title: String,
    isFeatured: Boolean,
    audioState: AudioPlaybackState,
    onPlaySolo: () -> Unit,
    onCompareSimultaneous: () -> Unit,
    onCompareSequential: () -> Unit,
    onStopCompare: () -> Unit,
    onSetQariVolume: (Float) -> Unit,
    onSetKidVolume: (Float) -> Unit,
    onDelete: () -> Unit,
    onJumpToAyah: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isThisRecording = audioState.currentRecordingId == recording.id
    val isPlayingSolo = isThisRecording && audioState.source == PlaybackSource.RECORDING && (audioState.isPlaying || audioState.isPreparing)
    val isSimultaneous = isThisRecording && audioState.source == PlaybackSource.COMPARE_SIMULTANEOUS
    val isSequential = isThisRecording && audioState.source == PlaybackSource.COMPARE_ALTERNATE
    val isComparingThis = isSimultaneous || isSequential

    val paceHint = rememberPaceHint(
        qariDurationMs = if (isThisRecording && audioState.qariDurationMs > 0L) audioState.qariDurationMs else 0L,
        kidDurationMs = recording.durationMs
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = when {
            isComparingThis -> SkyContainer.copy(alpha = 0.5f)
            isFeatured -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isComparingThis) 1.8.dp else 1.dp,
            color = when {
                isComparingThis -> SkySparkle
                isFeatured -> EmeraldPrimary.copy(alpha = 0.28f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Solo Play, Title, Optional Jump, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onPlaySolo,
                        modifier = Modifier.testTag("play_recording_${recording.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isPlayingSolo) RoseRecord else EmeraldPrimary,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingSolo) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.listen_my_voice),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (paceHint != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = paceHint.containerColor
                            ) {
                                Text(
                                    text = paceHint.text,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = paceHint.contentColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onJumpToAyah != null) {
                        IconButton(onClick = onJumpToAyah) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "رفتن به آیه برای تمرین مجدد",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف صدا",
                            tint = RoseRecord.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Comparison Mode Buttons Row: Simultaneous + Sequential
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCompareSimultaneous,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSimultaneous) RoseRecord else EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("compare_simultaneous_button_${recording.id}")
                ) {
                    Icon(
                        imageVector = if (isSimultaneous) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSimultaneous) "توقف" else stringResource(R.string.compare_simultaneous),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onCompareSequential,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.4.dp,
                        color = if (isSequential) RoseRecord else HoneyGold
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("compare_sequential_button_${recording.id}")
                ) {
                    Icon(
                        imageVector = if (isSequential) Icons.Rounded.Stop else Icons.Rounded.CompareArrows,
                        contentDescription = null,
                        tint = if (isSequential) RoseRecord else HoneyGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSequential) "توقف" else stringResource(R.string.compare_sequential),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSequential) RoseRecord else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Live Dual-Track Progress & Volume Balance Studio Panel
            AnimatedVisibility(visible = isComparingThis) {
                LiveComparisonMonitor(
                    audioState = audioState,
                    isSimultaneous = isSimultaneous,
                    onStopCompare = onStopCompare,
                    onSetQariVolume = onSetQariVolume,
                    onSetKidVolume = onSetKidVolume
                )
            }
        }
    }
}

@Composable
private fun LiveComparisonMonitor(
    audioState: AudioPlaybackState,
    isSimultaneous: Boolean,
    onStopCompare: () -> Unit,
    onSetQariVolume: (Float) -> Unit,
    onSetKidVolume: (Float) -> Unit
) {
    val phaseText = when (audioState.comparePhase) {
        ComparePhase.PREPARING -> "در حال آماده‌سازی دو صوت..."
        ComparePhase.QARI_FIRST -> stringResource(R.string.phase_qari_first)
        ComparePhase.GAP -> stringResource(R.string.phase_gap)
        ComparePhase.KID_SECOND -> stringResource(R.string.phase_kid_second)
        ComparePhase.SIMULTANEOUS -> stringResource(R.string.phase_simultaneous)
        ComparePhase.NONE -> ""
    }

    val phaseBg = when (audioState.comparePhase) {
        ComparePhase.QARI_FIRST -> LeafContainer
        ComparePhase.GAP -> HoneyContainer
        ComparePhase.KID_SECOND -> CoralContainer
        ComparePhase.SIMULTANEOUS -> SkyContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val phaseColor = when (audioState.comparePhase) {
        ComparePhase.QARI_FIRST -> LeafSuccess
        ComparePhase.GAP -> Color(0xFF5C3A00)
        ComparePhase.KID_SECOND -> RoseRecord
        ComparePhase.SIMULTANEOUS -> SkySparkle
        else -> MaterialTheme.colorScheme.onBackground
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Phase Status Banner
            Surface(
                shape = RoundedCornerShape(50),
                color = phaseBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (audioState.isPreparing) {
                        CircularProgressIndicator(
                            color = phaseColor,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = phaseText,
                        style = MaterialTheme.typography.labelLarge,
                        color = phaseColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Track 1: Qari Tarteel Progress
            TrackProgressRow(
                label = "صوت قاری",
                icon = Icons.Rounded.RecordVoiceOver,
                color = EmeraldPrimary,
                isActive = audioState.comparePhase == ComparePhase.QARI_FIRST || audioState.comparePhase == ComparePhase.SIMULTANEOUS,
                progress = audioState.qariProgress,
                positionMs = audioState.qariPositionMs,
                durationMs = audioState.qariDurationMs
            )

            // Track 2: Child Recording Progress
            TrackProgressRow(
                label = "صدای من",
                icon = Icons.Rounded.Mic,
                color = RoseRecord,
                isActive = audioState.comparePhase == ComparePhase.KID_SECOND || audioState.comparePhase == ComparePhase.SIMULTANEOUS,
                progress = audioState.kidProgress,
                positionMs = audioState.kidPositionMs,
                durationMs = audioState.kidDurationMs
            )

            // Volume Balance Sliders for Simultaneous Playback
            if (isSimultaneous) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    VolumeBalanceSlider(
                        label = stringResource(R.string.qari_volume_label),
                        volume = audioState.qariVolume,
                        color = EmeraldPrimary,
                        onVolumeChange = onSetQariVolume,
                        testTag = "qari_volume_slider"
                    )
                    VolumeBalanceSlider(
                        label = stringResource(R.string.kid_volume_label),
                        volume = audioState.kidVolume,
                        color = RoseRecord,
                        onVolumeChange = onSetKidVolume,
                        testTag = "kid_volume_slider"
                    )
                }
            }

            // Stop Button
            OutlinedButton(
                onClick = onStopCompare,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, RoseRecord.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("stop_compare_button")
            ) {
                Icon(Icons.Rounded.Stop, contentDescription = null, tint = RoseRecord, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.compare_stop), color = RoseRecord)
            }
        }
    }
}

@Composable
private fun TrackProgressRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    isActive: Boolean,
    progress: Float,
    positionMs: Long,
    durationMs: Long
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = color
                )
                if (isActive) {
                    AudioEqualizerBars(isPlaying = true, barColor = color, modifier = Modifier.height(16.dp))
                }
            }
            Text(
                text = "${NumberUtils.formatDurationMs(positionMs)} / ${NumberUtils.formatDurationMs(durationMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun VolumeBalanceSlider(
    label: String,
    volume: Float,
    color: Color,
    onVolumeChange: (Float) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.width(68.dp)
        )
        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = color.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )
        Text(
            text = "${(volume * 100).toInt().toPersianDigits()}٪",
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.End
        )
    }
}

private data class PaceHint(
    val text: String,
    val containerColor: Color,
    val contentColor: Color
)

private fun rememberPaceHint(qariDurationMs: Long, kidDurationMs: Long): PaceHint? {
    if (qariDurationMs <= 500L || kidDurationMs <= 500L) return null
    val ratio = kidDurationMs.toFloat() / qariDurationMs.toFloat()
    return when {
        ratio in 0.72f..1.38f -> PaceHint(
            text = "آفرین! هم‌سرعت با قاری",
            containerColor = LeafContainer,
            contentColor = LeafSuccess
        )
        ratio < 0.72f -> PaceHint(
            text = "کمی آرام‌تر و شمرده‌تر بخوان",
            containerColor = HoneyContainer,
            contentColor = Color(0xFF5C3A00)
        )
        else -> PaceHint(
            text = "خوبه، کمی روان‌تر تمرین کن",
            containerColor = SkyContainer,
            contentColor = SkySparkle
        )
    }
}

/**
 * Helper to format a recording title in RewardsScreen.
 */
fun formatRecordingSurahTitle(recording: RecordingEntity): String {
    val meta = Juz30SeedData.getSurahMeta(recording.surahNumber)
    return "سوره ${meta.persianName} • آیه ${recording.ayahNumber.toPersianDigits()} (${NumberUtils.formatDurationMs(recording.durationMs)})"
}
