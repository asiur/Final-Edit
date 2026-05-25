package com.example.model

import androidx.compose.ui.graphics.Color

enum class BlendMode {
    NORMAL, MULTIPLY, SCREEN, OVERLAY, DIFFERENCE
}

enum class LUTFilter(val displayName: String) {
    NONE("Original"),
    NEON_NOIR("Neon Noir (Futuristic)"),
    RETRO_VIBE("Retro Vibe (Warm)"),
    OBSIDIAN("Obsidian (High Contrast B&W)"),
    CYBER_PUNK("Cyberpunk (Pink/Cyan)"),
    VANTAGE("Vantage (Cinematic Gold)")
}

data class KeyframePoint(
    val timeOffsetMs: Long,  // Relative to clip start
    val value: Float         // Normalized or raw float value depending on parameter
)

data class VideoClip(
    val id: String,
    val name: String,
    val colorStart: Color,
    val colorEnd: Color,
    val originalDurationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = originalDurationMs,
    val trackIndex: Int = 0, // 0 = main, 1 = overlay/PIP
    val timelineOffsetMs: Long = 0L, // Start time in master timeline
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val opacity: Float = 1.0f,
    val blendMode: BlendMode = BlendMode.NORMAL,
    val isChromaKeyEnabled: Boolean = false,
    val chromaKeyColor: Color = Color(0xFF00FF00), // Default Green Screen
    val customLUT: LUTFilter = LUTFilter.NONE,
    
    // Keyframe channels
    val scaleKeyframes: List<KeyframePoint> = emptyList(),
    val opacityKeyframes: List<KeyframePoint> = emptyList(),
    val positionXKeyframes: List<KeyframePoint> = emptyList(),
    val positionYKeyframes: List<KeyframePoint> = emptyList(),
    val rotationKeyframes: List<KeyframePoint> = emptyList(),
    
    // CapCut-style rapid AI effects
    val activeAIEffects: Set<String> = emptySet(),
    val isFaceBeautyEnabled: Boolean = false,
    val faceBeautyLevel: Float = 0.5f,
    val isBackdropRemoved: Boolean = false
) {
    val durationMs: Long
        get() = ((trimEndMs - trimStartMs) / speed).toLong()
}

data class AudioClip(
    val id: String,
    val name: String,
    val artist: String = "Sync Engine",
    val durationMs: Long,
    val timelineOffsetMs: Long = 0L,
    val volume: Float = 0.8f,
    val beatPeaksMs: List<Long> = emptyList(), // Timing beats for visual sync
    val isVoiceEnhanced: Boolean = false,
    val isNoiseReduced: Boolean = false
)

data class TextOverlay(
    val id: String,
    val text: String,
    val timelineOffsetMs: Long,
    val durationMs: Long,
    val color: Color = Color.White,
    val fontSizeSp: Float = 18f,
    val positionX: Float = 0.5f, // Normalized 0-1
    val positionY: Float = 0.8f,
    val animationType: String = "None" // Fade, Pop, Kinetic, Zoom
)

data class SubtitleItem(
    val text: String,
    val startMs: Long,
    val endMs: Long
)

data class StoreAsset(
    val id: String,
    val name: String,
    val category: String, // Effects, LUTs, Sound Effects, Transitions
    val previewColor: Color,
    val sizeMb: Double,
    val isDownloaded: Boolean = false,
    val installsCount: String = "12K",
    val description: String
)

data class ExportJob(
    val id: String,
    val resolution: String,
    val fps: Int,
    val progress: Float,
    val status: String, // Pending, Rendering, Completed, Failed
    val timeStartedMs: Long = System.currentTimeMillis()
)

data class Project(
    val id: String,
    val name: String,
    val dateModified: String,
    val clips: List<VideoClip>,
    val audioTracks: List<AudioClip>,
    val textOverlays: List<TextOverlay>,
    val aspectWidth: Int = 16,
    val aspectHeight: Int = 9
)
