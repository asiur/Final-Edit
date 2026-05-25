package com.example.ui.components

import androidx.compose.animation.core.*
import com.example.ui.theme.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BlendMode
import com.example.model.KeyframePoint
import com.example.model.LUTFilter
import com.example.model.VideoClip

@Composable
fun VideoCanvas(
    modifier: Modifier = Modifier,
    playheadMs: Long,
    clips: List<VideoClip>,
    hasAspectGrid: Boolean = true,
    aspectWidth: Int = 16,
    aspectHeight: Int = 9,
    subtitles: List<com.example.model.SubtitleItem> = emptyList(),
    selectedClipId: String? = null
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark) // Sleek Obsidian Editor backdrop
            .border(1.dp, FaintBorder, RoundedCornerShape(12.dp))
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight

        // Dynamic viewport size matching aspect ratio (16:9 or 9:16)
        val viewportSize = remember(containerWidth, containerHeight, aspectWidth, aspectHeight) {
            val aspect = aspectWidth.toFloat() / aspectHeight.toFloat()
            val containerAspect = containerWidth.value / containerHeight.value

            if (containerAspect > aspect) {
                // Height is constraint
                val h = containerHeight
                val w = h * aspect
                Pair(w, h)
            } else {
                // Width is constraint
                val w = containerWidth
                val h = w / aspect
                Pair(w, h)
            }
        }

        Box(
            modifier = Modifier
                .size(viewportSize.first, viewportSize.second)
                .shadow(16.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
                .align(Alignment.Center)
        ) {
            // Find active clips intersecting current playhead time
            val currentMainClip = clips
                .find { it.trackIndex == 0 && playheadMs in it.timelineOffsetMs..(it.timelineOffsetMs + it.durationMs) }
            val currentOverlayClip = clips
                .find { it.trackIndex != 0 && playheadMs in it.timelineOffsetMs..(it.timelineOffsetMs + it.durationMs) }

            // Standard composition canvas rendering
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // 1. Draw Master Dark film stripes or grids
                drawFilmStripGrid(canvasWidth, canvasHeight, hasAspectGrid)

                // 2. Clear canvas to solid color if main clip details exist
                currentMainClip?.let { mainClip ->
                    // Interpolate main clip keyframes!
                    val relPlayhead = playheadMs - mainClip.timelineOffsetMs
                    val clipTimeMs = mainClip.trimStartMs + (relPlayhead * mainClip.speed).toLong()

                    val scale = interpolateKeyframe(mainClip.scaleKeyframes, clipTimeMs, 1.0f)
                    val opac = interpolateKeyframe(mainClip.opacityKeyframes, clipTimeMs, mainClip.opacity)
                    val posX = interpolateKeyframe(mainClip.positionXKeyframes, clipTimeMs, 0f)
                    val posY = interpolateKeyframe(mainClip.positionYKeyframes, clipTimeMs, 0f)
                    val rot = interpolateKeyframe(mainClip.rotationKeyframes, clipTimeMs, 0f)

                    // Draw the main background composition
                    drawVideoComposition(
                        clip = mainClip,
                        clipTimeMs = clipTimeMs,
                        scale = scale,
                        opacity = opac,
                        offsetX = posX,
                        offsetY = posY,
                        rotation = rot,
                        isOverlay = false,
                        canvasWidth = canvasWidth,
                        canvasHeight = canvasHeight
                    )
                } ?: run {
                    // Draw clean empty stage instructions
                    drawEmptyCompositionWarning(canvasWidth, canvasHeight)
                }

                // 3. Draw PiP / Overlay clip on top (with blend mode or transparency)
                currentOverlayClip?.let { overlayClip ->
                    val relPlayhead = playheadMs - overlayClip.timelineOffsetMs
                    val clipTimeMs = overlayClip.trimStartMs + (relPlayhead * overlayClip.speed).toLong()

                    val scale = interpolateKeyframe(overlayClip.scaleKeyframes, clipTimeMs, 0.5f) // Picture-in-picture defaults to 0.5 height scale
                    val opac = interpolateKeyframe(overlayClip.opacityKeyframes, clipTimeMs, overlayClip.opacity)
                    val posX = interpolateKeyframe(overlayClip.positionXKeyframes, clipTimeMs, (canvasWidth * 0.25f))
                    val posY = interpolateKeyframe(overlayClip.positionYKeyframes, clipTimeMs, (canvasHeight * 0.2f))
                    val rot = interpolateKeyframe(overlayClip.rotationKeyframes, clipTimeMs, 0f)

                    drawVideoComposition(
                        clip = overlayClip,
                        clipTimeMs = clipTimeMs,
                        scale = scale,
                        opacity = opac,
                        offsetX = posX,
                        offsetY = posY,
                        rotation = rot,
                        isOverlay = true,
                        canvasWidth = canvasWidth,
                        canvasHeight = canvasHeight
                    )
                }

                // 4. Overlays indicating selection boundary if selected
                if (selectedClipId != null) {
                    val isOverlaySelected = currentOverlayClip?.id == selectedClipId
                    val isMainSelected = currentMainClip?.id == selectedClipId

                    if (isOverlaySelected) {
                        drawSelectionTrackerFrame(
                            canvasWidth = canvasWidth,
                            canvasHeight = canvasHeight,
                            isOverlay = true
                        )
                    } else if (isMainSelected) {
                        drawSelectionTrackerFrame(
                            canvasWidth = canvasWidth,
                            canvasHeight = canvasHeight,
                            isOverlay = false
                        )
                    }
                }
            }

            // 5. Action Badges Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Playback FPS display
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .border(0.5.dp, Color(0xFF10B981), RoundedCornerShape(100.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = "60 FPS • Real-time",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Active Lut Profile Name
                val activeLutName = currentMainClip?.customLUT?.displayName ?: "No LUT"
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LUT: $activeLutName",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 6. Subtitles capsule overlay (rendered real-time if a subtitle is matches playhead)
            val currentSubtitle = subtitles.find { playheadMs in it.startMs..it.endMs }
            currentSubtitle?.let { subtitle ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(bottom = 20.dp)
                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .border(1.dp, ElegantCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = subtitle.text,
                        color = ElegantCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// Linear interpolation utility for keyframes
private fun interpolateKeyframe(keyframes: List<KeyframePoint>, clipTimeMs: Long, defaultValue: Float): Float {
    if (keyframes.isEmpty()) return defaultValue
    if (clipTimeMs <= keyframes.first().timeOffsetMs) return keyframes.first().value
    if (clipTimeMs >= keyframes.last().timeOffsetMs) return keyframes.last().value

    for (i in 0 until keyframes.size - 1) {
        val k1 = keyframes[i]
        val k2 = keyframes[i + 1]
        if (clipTimeMs in k1.timeOffsetMs..k2.timeOffsetMs) {
            val progress = (clipTimeMs - k1.timeOffsetMs).toFloat() / (k2.timeOffsetMs - k1.timeOffsetMs).toFloat()
            // Linear interpolate
            return k1.value + progress * (k2.value - k1.value)
        }
    }
    return defaultValue
}

// Drawing core video composition shapes
private fun DrawScope.drawVideoComposition(
    clip: VideoClip,
    clipTimeMs: Long,
    scale: Float,
    opacity: Float,
    offsetX: Float,
    offsetY: Float,
    rotation: Float,
    isOverlay: Boolean,
    canvasWidth: Float,
    canvasHeight: Float
) {
    val compositionBrush = Brush.linearGradient(
        colors = listOf(clip.colorStart, clip.colorEnd),
        start = Offset(0f, 0f),
        end = Offset(canvasWidth, canvasHeight)
    )

    // Apply shaking math offsets if "Auto Shake" or templates are applied in active effects
    var shakeX = 0f
    var shakeY = 0f
    if (clip.activeAIEffects.any { it.contains("shake", ignoreCase=true) }) {
        val theta = (clipTimeMs.toFloat() / 80f)
        shakeX = Math.sin(theta.toDouble()).toFloat() * 16f
        shakeY = Math.cos((theta * 1.5).toDouble()).toFloat() * 12f
    }

    // Blend flash effect by modulating brightness with sine loops
    var brightnessFactor = 1.0f
    if (clip.activeAIEffects.any { it.contains("flash", ignoreCase=true) || it.contains("glow", ignoreCase=true) }) {
        val sweep = (clipTimeMs % 1000L).toFloat() / 1000f
        brightnessFactor = 1.0f + 0.35f * Math.abs(Math.sin((sweep * Math.PI * 4f))).toFloat()
    }

    val finalX = (if (isOverlay) offsetX else 0f) + shakeX
    val finalY = (if (isOverlay) offsetY else 0f) + shakeY

    val drawBlock: DrawScope.() -> Unit = {
        // Draw primary shape representing clip contents based on time ticks
        if (isOverlay) {
            // Drawn overlay bounds (Picture-in-picture)
            val overlayWidth = canvasWidth * 0.45f * scale
            val overlayHeight = canvasHeight * 0.45f * scale

            if (clip.isChromaKeyEnabled) {
                // Chroma Key Green-Screen Replacement simulator
                // Render beautiful checkerboard transparent pattern or matrix visualizer pattern
                drawRect(
                    color = PreviewBlack, // Background replaces green screen
                    size = Size(overlayWidth, overlayHeight)
                )

                // Render dynamic holographic data bars
                val hologramLines = 8
                val lineSpacing = overlayHeight / hologramLines
                val drift = (clipTimeMs % 3000L).toFloat() / 3000f
                for (i in 0 until hologramLines) {
                    val y = ((i * lineSpacing) + (drift * overlayHeight)) % overlayHeight
                    drawLine(
                        color = ElegantCyan.copy(alpha = 0.45f * (1f - (y / overlayHeight))),
                        start = Offset(0f, y),
                        end = Offset(overlayWidth, y),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Futuristic indicator text
                drawCircle(
                    color = ElegantCyan.copy(alpha = 0.2f),
                    radius = overlayWidth / 4f,
                    center = Offset(overlayWidth / 2f, overlayHeight / 2f)
                )
            } else {
                // Regular overlay PIP clip
                drawRoundRect(
                    brush = compositionBrush,
                    size = Size(overlayWidth, overlayHeight),
                    cornerRadius = CornerRadius(16f, 16f),
                    alpha = opacity
                )

                // Internal animations inside PIP clip mapping
                val motionRadius = (overlayWidth / 5) * (1f + 0.2f * Math.sin(clipTimeMs / 250.0).toFloat())
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f * opacity),
                    radius = motionRadius,
                    center = Offset(overlayWidth / 2f, overlayHeight / 2f)
                )
            }
        } else {
            // Background main clip workspace
            drawRect(
                brush = compositionBrush,
                alpha = opacity
            )

            // Dynamic grid paths drifting according to playhead position
            val cols = 12
            val spacing = canvasWidth / cols
            val driftOffset = (clipTimeMs / 15f) % spacing

            for (col in -1..cols) {
                val xPos = col * spacing + driftOffset
                drawLine(
                    color = Color.White.copy(alpha = 0.08f * opacity),
                    start = Offset(xPos, 0f),
                    end = Offset(xPos, canvasHeight),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Beautiful sweep visual representations (e.g. cyberwave horizon lines)
            val waveAmplitude = 45f
            val pointsCount = 40
            val pointDelta = canvasWidth / pointsCount
            for (i in 0 until pointsCount) {
                val x1 = i * pointDelta
                val y1 = canvasHeight * 0.65f + Math.sin((i * 0.4f) + (clipTimeMs / 300.0)).toFloat() * waveAmplitude
                val x2 = (i + 1) * pointDelta
                val y2 = canvasHeight * 0.65f + Math.sin(((i + 1) * 0.4f) + (clipTimeMs / 300.0)).toFloat() * waveAmplitude

                drawLine(
                    color = ElegantCyan.copy(alpha = 0.25f * opacity),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 3.dp.toPx()
                )
            }
        }

        // Apply visual color overlay mimicking Film LUT
        applyLUTColorGradingEffect(clip.customLUT, size.width, size.height, opacity)

        if (brightnessFactor > 1.0f) {
            // Mimic cinematic blooming flashes
            drawRect(
                color = Color.White.copy(alpha = (brightnessFactor - 1.0f).coerceAtMost(0.45f) * opacity),
                size = size
            )
        }
    }

    // Apply transformation matrix offsets cleanly in OpenGL-style scale / rotate coordinates
    rotate(degrees = rotation, pivot = Offset(finalX, finalY)) {
        scale(scaleX = scale, scaleY = scale, pivot = Offset(finalX, finalY)) {
            // Apply coordinates delta
            val translationOffset = Offset(finalX, finalY)
            if (isOverlay) {
                drawContext.canvas.save()
                drawContext.transform.translate(translationOffset.x, translationOffset.y)
                drawBlock()
                drawContext.canvas.restore()
            } else {
                drawBlock()
            }
        }
    }
}

// LUT Filter rendering
private fun DrawScope.applyLUTColorGradingEffect(lut: LUTFilter, w: Float, h: Float, opacity: Float) {
    when (lut) {
        LUTFilter.CYBER_PUNK -> {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF00CC).copy(alpha = 0.22f * opacity), Color.Transparent),
                    center = Offset(w * 0.3f, h * 0.3f),
                    radius = w * 0.8f
                ),
                size = Size(w, h)
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(ElegantCyan.copy(alpha = 0.18f * opacity), Color.Transparent),
                    center = Offset(w * 0.8f, h * 0.8f),
                    radius = w * 0.8f
                ),
                size = Size(w, h)
            )
        }
        LUTFilter.NEON_NOIR -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF2E0854).copy(alpha = 0.15f * opacity), Color(0xFF0D0221).copy(alpha = 0.3f * opacity))
                ),
                size = Size(w, h)
            )
        }
        LUTFilter.RETRO_VIBE -> {
            drawRect(
                color = Color(0xFFFF9900).copy(alpha = 0.12f * opacity),
                size = Size(w, h)
            )
        }
        LUTFilter.OBSIDIAN -> {
            // High contrast monochrome look
            // Draw carbon dark layer over color to bleach it slightly in composition
            drawRect(
                color = Color(0xFF1E293B).copy(alpha = 0.25f * opacity),
                size = Size(w, h),
                blendMode = androidx.compose.ui.graphics.BlendMode.Color
            )
        }
        LUTFilter.VANTAGE -> {
            drawRect(
                color = Color(0xFFFFD700).copy(alpha = 0.10f * opacity),
                size = Size(w, h)
            )
        }
        else -> {}
    }
}

private fun DrawScope.drawSelectionTrackerFrame(canvasWidth: Float, canvasHeight: Float, isOverlay: Boolean) {
    if (isOverlay) {
        // Overlay PiP bounds boundary marker
        val width = canvasWidth * 0.45f
        val height = canvasHeight * 0.45f
        val offset = Offset(canvasWidth * 0.25f, canvasHeight * 0.2f)

        drawRoundRect(
            color = Color(0xFF3B82F6), // Accent Blue for overlays
            topLeft = offset,
            size = Size(width, height),
            style = Stroke(
                width = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
            )
        )
        // Draw keyframe anchor dots
        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = offset)
        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(offset.x + width, offset.y))
        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(offset.x, offset.y + height))
        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(offset.x + width, offset.y + height))
    } else {
        // Main Track bounding frame
        drawRect(
            color = ElegantCyan, // Neo green for active clip selection
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

private fun DrawScope.drawFilmStripGrid(canvasWidth: Float, canvasHeight: Float, active: Boolean) {
    if (!active) return

    // Draw guidelines
    val lineAccent = Color.White.copy(alpha = 0.12f)
    drawLine(color = lineAccent, start = Offset(0f, canvasHeight / 3f), end = Offset(canvasWidth, canvasHeight / 3f), strokeWidth = 1f)
    drawLine(color = lineAccent, start = Offset(0f, 2f * canvasHeight / 3f), end = Offset(canvasWidth, 2f * canvasHeight / 3f), strokeWidth = 1f)
    drawLine(color = lineAccent, start = Offset(canvasWidth / 3f, 0f), end = Offset(canvasWidth / 3f, canvasHeight), strokeWidth = 1f)
    drawLine(color = lineAccent, start = Offset(2f * canvasWidth / 3f, 0f), end = Offset(2f * canvasWidth / 3f, canvasHeight), strokeWidth = 1f)
}

private fun DrawScope.drawEmptyCompositionWarning(w: Float, h: Float) {
    drawRect(color = PreviewBlack)
    // Outer dashed layout guides
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(w * 0.1f, h * 0.1f),
        size = Size(w * 0.8f, h * 0.8f),
        cornerRadius = CornerRadius(20f, 20f),
        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f)))
    )
}
