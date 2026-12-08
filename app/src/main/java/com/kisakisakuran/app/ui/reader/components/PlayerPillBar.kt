package com.kisakisakuran.app.ui.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisakisakuran.app.audio.PlaybackUiState
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPink
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderSurfaceElevated
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim
import com.kisakisakuran.app.ui.reader.theme.ReaderTextMuted

@Composable
fun PlayerPillBar(
    playback: PlaybackUiState,
    positionMs: Long,
    loopAyahEnabled: Boolean,
    onToggleLoopAyah: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val gradient = Brush.horizontalGradient(listOf(ReaderAccentPurple, ReaderAccentPink))
    val duration = playback.durationMs.coerceAtLeast(1L)
    val clampedPos = positionMs.coerceIn(0L, duration)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        color = ReaderSurfaceElevated,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimeMs(clampedPos),
                        color = ReaderTextMuted,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = clampedPos.toFloat(),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..duration.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = ReaderAccentPink,
                            activeTrackColor = ReaderAccentPurple,
                            inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .semantics { contentDescription = "Ses ilerleme çubuğu" }
                    )
                    Text(
                        text = formatTimeMs(playback.durationMs),
                        color = ReaderTextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onCycleSpeed,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Oynatma hızı ${playback.playbackSpeed}x" }
                    ) {
                        val speedLabel = when (playback.playbackSpeed) {
                            0.75f -> "0.75x"
                            1.25f -> "1.25x"
                            else -> "1x"
                        }
                        Text(
                            text = speedLabel,
                            color = ReaderTextDim,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = onToggleLoopAyah,
                        modifier = Modifier
                            .size(44.dp)
                            .semantics { contentDescription = "Aktif ayeti tekrarla" }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RepeatOne,
                            contentDescription = null,
                            tint = if (loopAyahEnabled) ReaderAccentPink else ReaderTextMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousAyah,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Önceki ayete geç" }
                    ) {
                        Icon(Icons.Rounded.FastRewind, contentDescription = null, tint = Color.White)
                    }

                    Spacer(Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(gradient),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    contentDescription = if (playback.isPlaying) "Tilaveti duraklat" else "Tilaveti oynat"
                                }
                        ) {
                            if (playback.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    IconButton(
                        onClick = onNextAyah,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Sonraki ayete geç" }
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = Color.White)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier
                            .size(44.dp)
                            .semantics { contentDescription = if (expanded) "Çubuğu daralt" else "İlerleme çubuğunu aç" }
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = null,
                            tint = ReaderTextDim
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Okuma ayarlarını aç" }
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = ReaderTextDim)
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
