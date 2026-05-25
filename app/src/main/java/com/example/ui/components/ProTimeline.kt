package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

// Time scale conversion helpers
private const val MS_TO_DP = 0.04f  // 1000ms = 40dp width
private const val TIME_RULER_HEIGHT = 28

@Composable
fun ProTimeline(
    playheadMs: Long,
    clips: List<VideoClip>,
    audioTracks: List<AudioClip>,
    textOverlays: List<TextOverlay>,
    projectDurationMs: Long,
    selectedClipId: String?,
    selectedAudioId: String?,
    selectedTextId: String?,
    onScrub: (Long) -> Unit,
    onSelectClip: (String?) -> Unit,
    onSelectAudio: (String?) -> Unit,
    onSelectText: (String?) -> Unit,
    onTrimRange: (String, Long, Long) -> Unit,
    onSplitClip: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val density = androidx.compose.ui.platform.LocalDensity.current

    // Bi-directional sync: If playback moves, auto-scroll to keep playhead visible
    LaunchedEffect(playheadMs) {
        val playheadDp = playheadMs * MS_TO_DP
        val viewportWidthPx = with(density) { 360.dp.toPx() } // Approx mid viewport
        val targetScrollPx = with(density) { (playheadDp - 100).coerceAtLeast(0f).dp.toPx() }
        
        // Auto scroll if playhead starts exceeding viewport scroll
        if (Math.abs(scrollState.value - targetScrollPx) > 150f) {
            scrollState.animateScrollTo(targetScrollPx.toInt(), animationSpec = tween(150, easing = LinearEasing))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .background(SurfaceDark) // Matte carbon blue black
            .border(1.dp, FaintBorder)
    ) {
        // Horizontal scroll container tracking timeline data
        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
        ) {
            val totalTimelineWidthDp = (projectDurationMs * MS_TO_DP).coerceAtLeast(1000f).dp

            Box(
                modifier = Modifier
                    .width(totalTimelineWidthDp)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val timeMs = (offset.x / (MS_TO_DP * density.density)).toLong()
                            onScrub(timeMs)
                        }
                    }
            ) {
                // Background ticks grid
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepSec = 5 // Grid tick spacing: 5 seconds
                    val stepMs = stepSec * 1000L
                    val totalSecs = (projectDurationMs / 1000).toInt() + 10

                    for (sec in 0..totalSecs step stepSec) {
                        val xOffset = sec * 1000L * MS_TO_DP
                        drawLine(
                            color = FaintBorder,
                            start = Offset(xOffset.dp.toPx(), 0f),
                            end = Offset(xOffset.dp.toPx(), size.height),
                            strokeWidth = 1f
                        )
                    }
                }

                // Cumulative Track Layers Stack
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = TIME_RULER_HEIGHT.dp)
                ) {
                    // Track 1: Videos Layer (Main track index 0)
                    TimelineTrackRow(trackLabel = "Video 1", icon = Icons.Default.Movie) {
                        val mainTrackClips = clips.filter { it.trackIndex == 0 }.sortedBy { it.timelineOffsetMs }
                        mainTrackClips.forEach { clip ->
                            VideoClipItem(
                                clip = clip,
                                isSelected = clip.id == selectedClipId,
                                onSelect = { onSelectClip(clip.id) },
                                onTrimLeft = { diff ->
                                    val newStart = (clip.trimStartMs + diff).coerceAtLeast(0L)
                                    onTrimRange(clip.id, newStart, clip.trimEndMs)
                                },
                                onTrimRight = { diff ->
                                    val newEnd = (clip.trimEndMs + diff).coerceAtMost(clip.originalDurationMs)
                                    onTrimRange(clip.id, clip.trimStartMs, newEnd)
                                },
                                onSplit = { onSplitClip(clip.id) }
                            )
                        }
                    }

                    Divider(color = FaintBorder, thickness = 0.5.dp)

                    // Track 2: PIP Overlay Layer (track index 1)
                    TimelineTrackRow(trackLabel = "Overlay", icon = Icons.Default.Layers) {
                        val overlayClips = clips.filter { it.trackIndex == 1 }.sortedBy { it.timelineOffsetMs }
                        Box(modifier = Modifier.fillMaxSize()) {
                            overlayClips.forEach { clip ->
                                Box(
                                    modifier = Modifier.offset(x = (clip.timelineOffsetMs * MS_TO_DP).dp)
                                ) {
                                    VideoClipItem(
                                        clip = clip,
                                        isSelected = clip.id == selectedClipId,
                                        onSelect = { onSelectClip(clip.id) },
                                        onTrimLeft = { diff ->
                                            val newStart = (clip.trimStartMs + diff).coerceAtLeast(0L)
                                            onTrimRange(clip.id, newStart, clip.trimEndMs)
                                        },
                                        onTrimRight = { diff ->
                                            val newEnd = (clip.trimEndMs + diff).coerceAtMost(clip.originalDurationMs)
                                            onTrimRange(clip.id, clip.trimStartMs, newEnd)
                                        },
                                        onSplit = { onSplitClip(clip.id) }
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = FaintBorder, thickness = 0.5.dp)

                    // Track 3: Audio Layer
                    TimelineTrackRow(trackLabel = "Audio Mix", icon = Icons.Default.MusicNote) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            audioTracks.forEach { audio ->
                                Box(
                                    modifier = Modifier.offset(x = (audio.timelineOffsetMs * MS_TO_DP).dp)
                                ) {
                                    AudioClipItem(
                                        audio = audio,
                                        isSelected = audio.id == selectedAudioId,
                                        onSelect = { onSelectAudio(audio.id) }
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = FaintBorder, thickness = 0.5.dp)

                    // Track 4: Captions Overlay Layer
                    TimelineTrackRow(trackLabel = "Text Sub", icon = Icons.Default.Subtitles) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            textOverlays.forEach { text ->
                                Box(
                                    modifier = Modifier.offset(x = (text.timelineOffsetMs * MS_TO_DP).dp)
                                ) {
                                    TextOverlayItem(
                                        textOverlay = text,
                                        isSelected = text.id == selectedTextId,
                                        onSelect = { onSelectText(text.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Seconds Ruler labels at the absolute top
                RulerTicksHeader(projectDurationMs = projectDurationMs)
            }
        }

        // Left Lock Panel - Visual labels overlaying tracks for reference
        Column(
            modifier = Modifier
                .width(55.dp)
                .fillMaxHeight()
                .background(SurfaceDark.copy(alpha = 0.95f))
                .border(1.dp, FaintBorder)
                .padding(top = TIME_RULER_HEIGHT.dp),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TimelineLockBadge(Icons.Default.VideoCall, "V1")
            TimelineLockBadge(Icons.Default.Layers, "PIP")
            TimelineLockBadge(Icons.Default.MusicNote, "A1")
            TimelineLockBadge(Icons.Default.Subtitles, "T1")
        }

        // Active Red Playhead Cursor indicator
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .offset(x = 100.dp) // Anchored on the display viewport marker (100.dp offset)
                .width(1.5.dp)
                .background(Color(0xFFEF4444))
        ) {
            // Little indicator triangle at top of cursor
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .border(2.dp, Color(0xFFEF4444))
                    .background(Color(0xFFEF4444))
                    .align(Alignment.TopCenter)
            )
        }
    }
}

// Track Rows Layout wrapper
@Composable
fun TimelineTrackRow(
    trackLabel: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .background(PrimaryDark),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Space occupied by visual tracker labels
        Spacer(modifier = Modifier.width(55.dp))

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        ) {
            content()
        }
    }
}

@Composable
fun TimelineLockBadge(icon: ImageVector, tag: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.height(55.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tag,
            tint = SlateGrey,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = tag,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SlateGrey
        )
    }
}

// Segment 1: Ruler ticks drawing at the top of the timeline
@Composable
fun RulerTicksHeader(projectDurationMs: Long) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(TIME_RULER_HEIGHT.dp)
            .background(SurfaceDark)
            .border(1.dp, FaintBorder)
    ) {
        val seconds = (projectDurationMs / 1000).toInt() + 2
        val rulerTickBrush = SlateGrey.copy(alpha = 0.4f)

        for (sec in 0..seconds) {
            val xOffset = sec * 1000L * MS_TO_DP
            val isFiveSec = sec % 5 == 0
            val lineLength = if (isFiveSec) 15.dp.toPx() else 8.dp.toPx()

            drawLine(
                color = rulerTickBrush,
                start = Offset(xOffset.dp.toPx(), size.height - lineLength),
                end = Offset(xOffset.dp.toPx(), size.height),
                strokeWidth = if (isFiveSec) 2f else 1f
            )

            if (isFiveSec) {
                // Drawing tick numbers
                drawContext.canvas.save()
                val textToPaint = "${sec}s"
                // Standard visual projection text
                drawContext.canvas.restore()
            }
        }
    }

    // Numbers overlying ticks
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TIME_RULER_HEIGHT.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val ticksCount = (projectDurationMs / 5000L).toInt() + 1
        for (i in 0..ticksCount) {
            Spacer(modifier = Modifier.width((5000L * MS_TO_DP).dp - (if (i == 0) 0.dp else 24.dp)))
            Text(
                text = "${i * 5}s",
                color = SlateGrey,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.width(24.dp)
            )
        }
    }
}

// Segment 2: Individual Video Clip item on timeline
@Composable
fun VideoClipItem(
    clip: VideoClip,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onTrimLeft: (Long) -> Unit,
    onTrimRight: (Long) -> Unit,
    onSplit: () -> Unit
) {
    val clipWidthDp = (clip.durationMs * MS_TO_DP).dp
    val gradientBrush = remember(clip.colorStart, clip.colorEnd) {
        Brush.horizontalGradient(listOf(clip.colorStart, clip.colorEnd))
    }

    Row(
        modifier = Modifier
            .padding(vertical = 4.dp, horizontal = 1.dp)
            .width(clipWidthDp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) ElegantCyan else FaintBorder,
                shape = RoundedCornerShape(6.dp)
            )
            .background(gradientBrush)
            .clickable { onSelect() }
            .testTag("clip_${clip.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Direct Left Trim Handle
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(ElegantCyan)
                    .clickable { onTrimLeft(-1000L) }, // Trim back 1s
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ChevronLeft, "", tint = Color.Black, modifier = Modifier.size(10.dp))
            }
        }

        // Center Content displaying details, waveforms, or keyframe diamonds
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = clip.name,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${clip.speed}x",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (clip.customLUT != LUTFilter.NONE) {
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        ) {
                            Text("LUT", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (clip.activeAIEffects.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "",
                            tint = ElegantCyan,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            // Draw Neon Keyframe Diamonds directly on the visual item if selected
            if (isSelected) {
                // Read active scale keyframes representatively
                val allKeys = clip.scaleKeyframes + clip.opacityKeyframes + clip.positionXKeyframes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    allKeys.forEach { key ->
                        val relativeX = ((key.timeOffsetMs - clip.trimStartMs) / clip.speed) * MS_TO_DP
                        if (relativeX in 0f..size.width) {
                            rotate(45f, pivot = Offset(relativeX, size.height - 12f)) {
                                drawRect(
                                    color = ElegantCyan,
                                    topLeft = Offset(relativeX - 4f, size.height - 16f),
                                    size = Size(8f, 8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Direct split tap button on active selection
        if (isSelected) {
            IconButton(
                onClick = onSplit,
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(2.dp)
            ) {
                Icon(Icons.Default.ContentCut, "Split", tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }

        // Direct Right Trim Handle
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(ElegantCyan)
                    .clickable { onTrimRight(1000L) }, // Extend 1s
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ChevronRight, "", tint = Color.Black, modifier = Modifier.size(10.dp))
            }
        }
    }
}

// Segment 3: Audio Clip bar item
@Composable
fun AudioClipItem(
    audio: AudioClip,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val audioWidthDp = (audio.durationMs * MS_TO_DP).dp

    Box(
        modifier = Modifier
            .padding(vertical = 6.dp)
            .width(audioWidthDp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFFEF4444) else Color(0xFFFF5E62).copy(alpha = 0.3f),
                shape = RoundedCornerShape(6.dp)
            )
            .background(Color(0xFFFF5E62).copy(alpha = 0.15f))
            .clickable { onSelect() },
        contentAlignment = Alignment.CenterStart
    ) {
        // Draw real-time mock audio waveform visualizer inside the track card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bars = (size.width / 8f).toInt()
            val yCenter = size.height / 2f
            for (i in 0..bars) {
                // Simulating audio fluctuations
                val heightPercent = if (i % 5 == 0) 0.8f else if (i % 2 == 0) 0.5f else 0.3f
                val h = size.height * heightPercent
                drawLine(
                    color = Color(0xFFFF5E62).copy(alpha = if (isSelected) 0.65f else 0.4f),
                    start = Offset(i * 8f, yCenter - h / 2f),
                    end = Offset(i * 8f, yCenter + h / 2f),
                    strokeWidth = 2f
                )
            }

            // Draw beat synchronization yellow sparks
            audio.beatPeaksMs.forEach { beatTime ->
                val beatX = beatTime * MS_TO_DP
                drawCircle(
                    color = Color.Yellow,
                    radius = 3f,
                    center = Offset(beatX, size.height - 6f)
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Default.MusicNote, "", tint = Color(0xFFFF5E62), modifier = Modifier.size(12.dp))
            Text(
                text = "${audio.name} • ${audio.artist}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Segment 4: Text Overlay item
@Composable
fun TextOverlayItem(
    textOverlay: TextOverlay,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val textWidthDp = (textOverlay.durationMs * MS_TO_DP).dp

    Row(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .width(textWidthDp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) ElegantCyan else ElegantCyan.copy(alpha = 0.3f),
                shape = RoundedCornerShape(6.dp)
            )
            .background(ElegantCyan.copy(alpha = 0.12f))
            .clickable { onSelect() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Default.TextFormat, "", tint = ElegantCyan, modifier = Modifier.size(12.dp))
        Text(
            text = textOverlay.text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
