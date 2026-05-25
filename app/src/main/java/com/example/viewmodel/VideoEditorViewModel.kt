package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class VideoEditorViewModel : ViewModel() {

    // Projects list
    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    // Current Active Project
    private val _activeProject = MutableStateFlow<Project?>(null)
    val activeProject: StateFlow<Project?> = _activeProject.asStateFlow()

    // Workspace UI modes (PRO (landscape / layout ratio), QUICK (portrait / vertical))
    private val _editMode = MutableStateFlow("QUICK")
    val editMode: StateFlow<String> = _editMode.asStateFlow()

    // Active sub-panels inside workspaces (e.g., "TIMELINE", "EFFECTS", "COLOR", "AUDIO", "AI", "EXPORT", "STORE")
    private val _activePanel = MutableStateFlow("TIMELINE")
    val activePanel: StateFlow<String> = _activePanel.asStateFlow()

    // Interactive States
    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedAudioId = MutableStateFlow<String?>(null)
    val selectedAudioId: StateFlow<String?> = _selectedAudioId.asStateFlow()

    private val _selectedTextId = MutableStateFlow<String?>(null)
    val selectedTextId: StateFlow<String?> = _selectedTextId.asStateFlow()

    // Playback engine details
    private val _realTimeFps = MutableStateFlow(60)
    val realTimeFps: StateFlow<Int> = _realTimeFps.asStateFlow()

    private val _cachePercentage = MutableStateFlow(84)
    val cachePercentage: StateFlow<Int> = _cachePercentage.asStateFlow()

    // Keyframe Active Parameters selection ("POSITION_X", "POSITION_Y", "SCALE", "ROTATION", "OPACITY")
    private val _activeKeyframeProperty = MutableStateFlow("SCALE")
    val activeKeyframeProperty: StateFlow<String> = _activeKeyframeProperty.asStateFlow()

    // Store assets
    private val _storeAssets = MutableStateFlow<List<StoreAsset>>(emptyList())
    val storeAssets: StateFlow<List<StoreAsset>> = _storeAssets.asStateFlow()

    // Export jobs
    private val _exportJobs = MutableStateFlow<List<ExportJob>>(emptyList())
    val exportJobs: StateFlow<List<ExportJob>> = _exportJobs.asStateFlow()

    // Subtitles cache (Simulated generated AI subtitles)
    private val _generatedSubtitles = MutableStateFlow<List<SubtitleItem>>(emptyList())
    val generatedSubtitles: StateFlow<List<SubtitleItem>> = _generatedSubtitles.asStateFlow()

    private val _isGeneratingSubtitles = MutableStateFlow(false)
    val isGeneratingSubtitles: StateFlow<Boolean> = _isGeneratingSubtitles.asStateFlow()

    private val _isSplittingBackground = MutableStateFlow(false)
    val isSplittingBackground: StateFlow<Boolean> = _isSplittingBackground.asStateFlow()

    // Playback loop job
    private var playbackJob: Job? = null

    init {
        loadDemoAssets()
        loadDemoProjects()
    }

    private fun loadDemoAssets() {
        _storeAssets.value = listOf(
            StoreAsset("fx_cyber_glitch", "Cyber Core Glitch", "Effects", Color(0xFFFF0055), 12.4, false, "45K", "Ultra hyper-stylized glitch twitch map with overlay flicker."),
            StoreAsset("fx_neon_glow", "Chroma Neon Bleed", "Effects", Color(0xFF00FFCC), 8.1, true, "120K", "Adds a blooming vector ambient soft glow to edges of the canvas."),
            StoreAsset("fx_retro_zoom", "Dynamic Cinematic Zoom", "Effects", Color(0xFFFFCC00), 5.7, false, "32K", "CapCut-style velocity scale zoom aligned to beat bass drops."),
            StoreAsset("lut_matrix", "Matrix Terminal Green LUT", "LUTs", Color(0xFF00FF00), 1.2, true, "15K", "Transforms tones into high-contrast cyberpunk greens."),
            StoreAsset("lut_sunset", "Cali Warm Golden LUT", "LUTs", Color(0xFFFF7700), 1.5, false, "88K", "Brings professional cinematic film look warm highlights."),
            StoreAsset("lut_noir", "Velo B&W Film Carbon", "LUTs", Color(0xFFFFFFFF), 1.1, true, "24K", "Ultra detailed B&W shade mapping for deep visual moodiness."),
            StoreAsset("sfx_bass_drop", "Cinema sub-bass Drop", "Sound Effects", Color(0xFF8800FF), 3.2, true, "94K", "High amplitude sub-woofer impact riser for beat sync edits."),
            StoreAsset("sf_rewind", "Magnetic VHS Rewind", "Sound Effects", Color(0xFF666666), 2.1, false, "10K", "Classic analog deck scratch rewind effect."),
            StoreAsset("font_futura_bold", "Space Grotesk Variable", "Fonts Store", Color(0xFFE91E63), 4.5, true, "60K", "High impact structural typography for subtitles."),
            StoreAsset("mgraphic_circles", "Retro Vaporwave Title Arc", "Motion Graphics", Color(0xFF00BCD4), 16.2, false, "18K", "Editable vector layout circles that sweep across transitions.")
        )
    }

    private fun loadDemoProjects() {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val demoClips = listOf(
            VideoClip(
                id = "clip_1",
                name = "Cyberpunk Neo Drone",
                colorStart = Color(0xFF001220),
                colorEnd = Color(0xFFF11712),
                originalDurationMs = 12000L,
                timelineOffsetMs = 0L,
                customLUT = LUTFilter.CYBER_PUNK,
                scaleKeyframes = listOf(
                    KeyframePoint(0L, 1.0f),
                    KeyframePoint(4000L, 1.25f),
                    KeyframePoint(8000L, 1.05f),
                    KeyframePoint(12000L, 1.4f)
                ),
                positionXKeyframes = listOf(
                    KeyframePoint(0L, 0f),
                    KeyframePoint(6000L, 15f),
                    KeyframePoint(12000L, -5f)
                ),
                activeAIEffects = setOf("Auto motion blur")
            ),
            VideoClip(
                id = "clip_2",
                name = "Matrix Green PIP Overlay",
                colorStart = Color(0xFF00FF00),
                colorEnd = Color(0xFF001100),
                originalDurationMs = 8000L,
                timelineOffsetMs = 4000L,
                trackIndex = 1, // PIP Overlay track
                opacity = 0.85f,
                isChromaKeyEnabled = true,
                chromaKeyColor = Color(0xFF00FF00),
                blendMode = BlendMode.SCREEN,
                customLUT = LUTFilter.NEON_NOIR
            ),
            VideoClip(
                id = "clip_3",
                name = "Vaporwave Retro Sunset",
                colorStart = Color(0xFFFF5E62),
                colorEnd = Color(0xFFFF9966),
                originalDurationMs = 10000L,
                timelineOffsetMs = 12000L,
                customLUT = LUTFilter.RETRO_VIBE,
                scaleKeyframes = listOf(
                    KeyframePoint(0L, 1.0f),
                    KeyframePoint(10000L, 1.3f)
                ),
                activeAIEffects = setOf("Dynamic Bloom", "Auto-vignette")
            ),
            VideoClip(
                id = "clip_4",
                name = "Grid Starfield Travel",
                colorStart = Color(0xFF0F2027),
                colorEnd = Color(0xFF2C5364),
                originalDurationMs = 15000L,
                timelineOffsetMs = 22000L,
                customLUT = LUTFilter.OBSIDIAN
            )
        )

        val demoAudio = listOf(
            AudioClip(
                id = "audio_1",
                name = "Hyperdrive Synth Riff",
                artist = "Retro Future Engine",
                durationMs = 40000L,
                timelineOffsetMs = 0L,
                volume = 0.75f,
                beatPeaksMs = listOf(2000L, 4000L, 6000L, 8000L, 12000L, 14000L, 16000L, 18000L, 22000L, 24000L, 26000L, 28000L, 30000L, 32000L, 34000L, 36000L, 38000L),
                isVoiceEnhanced = true,
                isNoiseReduced = true
            )
        )

        val demoText = listOf(
            TextOverlay(
                id = "text_1",
                text = "NEON DREAMS",
                timelineOffsetMs = 1500L,
                durationMs = 4500L,
                color = Color(0xFFFF0055),
                fontSizeSp = 28f,
                positionY = 0.35f,
                animationType = "Kinetic Zoom"
            ),
            TextOverlay(
                id = "text_2",
                text = "RETRO SYSTEM INIT...",
                timelineOffsetMs = 13500L,
                durationMs = 3000L,
                color = Color.Cyan,
                fontSizeSp = 20f,
                positionY = 0.5f,
                animationType = "Flicker"
            )
        )

        val defaultProj = Project(
            id = "proj_cyberpunk_neon",
            name = "Vapor Cyberpunk Wave #1",
            dateModified = dateString,
            clips = demoClips,
            audioTracks = demoAudio,
            textOverlays = demoText,
            aspectWidth = 16,
            aspectHeight = 9
        )

        val verticalProj = Project(
            id = "proj_vertical_tiktok",
            name = "Shorts Beats Dynamic",
            dateModified = dateString,
            clips = listOf(
                VideoClip("clip_v1", "Hyper Vertical Glow", Color(0xFF1E1B4B), Color(0xFFC084FC), 6000L, 0L, 6000L, 0, 0L, 1.0f, customLUT = LUTFilter.CYBER_PUNK),
                VideoClip("clip_v2", "Speed Ascent Run", Color(0xFF030712), Color(0xFF06B6D4), 5000L, 0L, 5000L, 0, 6000L, 1.5f, customLUT = LUTFilter.VANTAGE)
            ),
            audioTracks = listOf(
                AudioClip("audio_v1", "TikTok Trap Drop", "Velo Beats", 11000L, 0L, 0.9f, listOf(2000L, 4000L, 6000L, 8000L, 10000L))
            ),
            textOverlays = listOf(
                TextOverlay("txt_v1", "FOLLOW ME", 2000L, 3000L, Color.Yellow, 24f, 0.5f, 0.75f, "Pop")
            ),
            aspectWidth = 9,
            aspectHeight = 16
        )

        _projects.value = listOf(defaultProj, verticalProj)
        _activeProject.value = defaultProj
    }

    // Toggle Workspace Modes
    fun setEditMode(mode: String) {
        _editMode.value = mode
        // Auto switch active project aspect ratio based on pro/quick preference
        val currentProj = _activeProject.value ?: return
        if (mode == "QUICK" && currentProj.aspectWidth == 16) {
            // Find shorts project
            _projects.value.find { it.aspectWidth == 9 }?.let {
                _activeProject.value = it
                _playheadMs.value = 0L
            }
        } else if (mode == "PRO" && currentProj.aspectWidth == 9) {
            _projects.value.find { it.aspectWidth == 16 }?.let {
                _activeProject.value = it
                _playheadMs.value = 0L
            }
        }
        _selectedClipId.value = null
    }

    fun setPanel(panel: String) {
        _activePanel.value = panel
    }

    fun selectProject(project: Project) {
        _activeProject.value = project
        _playheadMs.value = 0L
        _selectedClipId.value = null
        _selectedAudioId.value = null
        _selectedTextId.value = null
    }

    // Interactive playback engine controls
    fun togglePlayback() {
        if (_isPlaying.value) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        _isPlaying.value = true
        val projectLength = getProjectMaxDuration()
        
        playbackJob = viewModelScope.launch {
            while (_isPlaying.value) {
                // Render tick rate: approx 60 FPS (16ms per frame)
                delay(16)
                if (!_isPlaying.value) break

                val speedFactor = 1.0f // Standard play speed
                val added = (16 * speedFactor).toLong()
                val nextTime = _playheadMs.value + added

                if (nextTime >= projectLength) {
                    _playheadMs.value = 0L
                } else {
                    _playheadMs.value = nextTime
                }

                // Simulate fluctuating real-time heavy rendering FPS (between 58 and 60)
                _realTimeFps.value = (58..60).random()
            }
        }
    }

    fun pausePlayback() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    fun scrubTo(timeMs: Long) {
        val bounded = timeMs.coerceIn(0L, getProjectMaxDuration())
        _playheadMs.value = bounded
    }

    // Core Clip Editing Timeline Operations
    fun selectClip(clipId: String?) {
        _selectedClipId.value = clipId
        if (clipId != null) {
            _selectedAudioId.value = null
            _selectedTextId.value = null
        }
    }

    fun updateClipLUT(clipId: String, lut: LUTFilter) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(customLUT = lut) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun updateClipVolume(clipId: String, vol: Float) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(volume = vol) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun updateClipSpeed(clipId: String, speed: Float) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(speed = speed) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun toggleClipChromaKey(clipId: String) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(isChromaKeyEnabled = !it.isChromaKeyEnabled) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun toggleClipBackgroundRemover(clipId: String) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(isBackdropRemoved = !it.isBackdropRemoved) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun toggleFaceBeauty(clipId: String) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(isFaceBeautyEnabled = !it.isFaceBeautyEnabled) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun setFaceBeautyLevel(clipId: String, level: Float) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) it.copy(faceBeautyLevel = level) else it
        }
        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun deleteClip(clipId: String) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.filter { it.id != clipId }
        _activeProject.value = proj.copy(clips = updatedClips)
        if (_selectedClipId.value == clipId) _selectedClipId.value = null
        updateProjectsList()
    }

    fun trimClip(clipId: String, trimStartOffset: Long, trimEndOffset: Long) {
        val proj = _activeProject.value ?: return
        val updatedClips = proj.clips.map {
            if (it.id == clipId) {
                val boundedStart = trimStartOffset.coerceIn(0L, it.originalDurationMs - 1000L)
                val boundedEnd = trimEndOffset.coerceIn(boundedStart + 1000L, it.originalDurationMs)
                it.copy(trimStartMs = boundedStart, trimEndMs = boundedEnd)
            } else it
        }
        
        // Let's recalculate general offsets in the main track for realistic snapping/magnetic behavior
        var rollingOffset = 0L
        val realignedClips = updatedClips.sortedBy { it.timelineOffsetMs }.map { clip ->
            if (clip.trackIndex == 0) {
                val updatedClip = clip.copy(timelineOffsetMs = rollingOffset)
                rollingOffset += updatedClip.durationMs
                updatedClip
            } else {
                clip // Leave overlays where they were, or constrain them
            }
        }

        _activeProject.value = proj.copy(clips = realignedClips)
        updateProjectsList()
    }

    fun addClipToTimeline(dummyName: String, color1: Color, color2: Color, durationMs: Long) {
        val proj = _activeProject.value ?: return
        // Calculate next offset
        val mainClips = proj.clips.filter { it.trackIndex == 0 }
        val nextOffset = mainClips.sumOf { it.durationMs }
        val newClip = VideoClip(
            id = "user_clip_${System.currentTimeMillis()}",
            name = dummyName,
            colorStart = color1,
            colorEnd = color2,
            originalDurationMs = durationMs,
            timelineOffsetMs = nextOffset
        )
        
        _activeProject.value = proj.copy(clips = proj.clips + newClip)
        updateProjectsList()
    }

    fun splitClipAtPlayhead(clipId: String) {
        val proj = _activeProject.value ?: return
        val clip = proj.clips.find { it.id == clipId } ?: return
        val relativePlayhead = _playheadMs.value - clip.timelineOffsetMs
        
        // Active playhead must cross the selected clip
        if (relativePlayhead <= 200L || relativePlayhead >= clip.durationMs - 200L) return

        _isSplittingBackground.value = true
        viewModelScope.launch {
            delay(400) // Simulated fast rendering split
            val actualSplitPointMs = clip.trimStartMs + (relativePlayhead * clip.speed).toLong()

            val firstHalf = clip.copy(
                id = "${clip.id}_part1",
                name = "${clip.name} (Part 1)",
                trimEndMs = actualSplitPointMs
            )

            val secondHalf = clip.copy(
                id = "${clip.id}_part2",
                name = "${clip.name} (Part 2)",
                trimStartMs = actualSplitPointMs,
                timelineOffsetMs = clip.timelineOffsetMs + firstHalf.durationMs
            )

            val otherClips = proj.clips.filter { it.id != clipId }
            val newClips = (otherClips + firstHalf + secondHalf).sortedBy { it.timelineOffsetMs }
            
            // Re-offset clips nicely
            var rollingOffset = 0L
            val realignedClips = newClips.map { c ->
                if (c.trackIndex == 0) {
                    val updated = c.copy(timelineOffsetMs = rollingOffset)
                    rollingOffset += updated.durationMs
                    updated
                } else {
                    c
                }
            }

            _activeProject.value = proj.copy(clips = realignedClips)
            _selectedClipId.value = "${clip.id}_part1"
            _isSplittingBackground.value = false
            updateProjectsList()
        }
    }

    // Keyframe Interactions
    fun selectKeyframeProperty(propName: String) {
        _activeKeyframeProperty.value = propName
    }

    fun addKeyframeAtPlayhead() {
        val proj = _activeProject.value ?: return
        val clipId = _selectedClipId.value ?: return
        val clip = proj.clips.find { it.id == clipId } ?: return
        
        val relativeTime = _playheadMs.value - clip.timelineOffsetMs
        if (relativeTime !in 0L..clip.durationMs) return

        val clipTimeMs = (clip.trimStartMs + relativeTime * clip.speed).toLong()

        // Create keyframe at clip relative time
        val valueToAdd = when (_activeKeyframeProperty.value) {
            "SCALE" -> 1.5f
            "OPACITY" -> 0.5f
            "POSITION_Z" -> 45f
            "ROTATION" -> 90f
            else -> 10f
        }
        val newKey = KeyframePoint(clipTimeMs, valueToAdd)

        val updatedClips = proj.clips.map { c ->
            if (c.id == clipId) {
                when (_activeKeyframeProperty.value) {
                    "SCALE" -> c.copy(scaleKeyframes = (c.scaleKeyframes + newKey).sortedBy { it.timeOffsetMs })
                    "OPACITY" -> c.copy(opacityKeyframes = (c.opacityKeyframes + newKey).sortedBy { it.timeOffsetMs })
                    "POSITION_X" -> c.copy(positionXKeyframes = (c.positionXKeyframes + newKey).sortedBy { it.timeOffsetMs })
                    "POSITION_Y" -> c.copy(positionYKeyframes = (c.positionYKeyframes + newKey).sortedBy { it.timeOffsetMs })
                    "ROTATION" -> c.copy(rotationKeyframes = (c.rotationKeyframes + newKey).sortedBy { it.timeOffsetMs })
                    else -> c
                }
            } else c
        }

        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    fun removeKeyframeAtPlayhead() {
        val proj = _activeProject.value ?: return
        val clipId = _selectedClipId.value ?: return
        val clip = proj.clips.find { it.id == clipId } ?: return
        val relativeTime = _playheadMs.value - clip.timelineOffsetMs
        val clipTimeMs = (clip.trimStartMs + relativeTime * clip.speed).toLong()

        // Delete any keyframe within 400ms vicinity
        val updatedClips = proj.clips.map { c ->
            if (c.id == clipId) {
                when (_activeKeyframeProperty.value) {
                    "SCALE" -> c.copy(scaleKeyframes = c.scaleKeyframes.filter { Math.abs(it.timeOffsetMs - clipTimeMs) > 400L })
                    "OPACITY" -> c.copy(opacityKeyframes = c.opacityKeyframes.filter { Math.abs(it.timeOffsetMs - clipTimeMs) > 400L })
                    "POSITION_X" -> c.copy(positionXKeyframes = c.positionXKeyframes.filter { Math.abs(it.timeOffsetMs - clipTimeMs) > 400L })
                    "POSITION_Y" -> c.copy(positionYKeyframes = c.positionYKeyframes.filter { Math.abs(it.timeOffsetMs - clipTimeMs) > 400L })
                    "ROTATION" -> c.copy(rotationKeyframes = c.rotationKeyframes.filter { Math.abs(it.timeOffsetMs - clipTimeMs) > 400L })
                    else -> c
                }
            } else c
        }

        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    // Automated hybrid capcut presets application
    fun applyHyrbidAITemplate(templateName: String) {
        val proj = _activeProject.value ?: return
        val clipId = _selectedClipId.value ?: return
        
        val updatedClips = proj.clips.map { clip ->
            if (clip.id == clipId) {
                val fx = clip.activeAIEffects.toMutableSet()
                fx.add(templateName)
                
                // Programmatically generate beautiful complex keyframe paths aligned to beats!
                val duration = clip.durationMs
                val beatInterval = 1000L // 1 sec beats
                
                val userScaleKeys = mutableListOf<KeyframePoint>()
                val userPosXKeys = mutableListOf<KeyframePoint>()
                val userPosYKeys = mutableListOf<KeyframePoint>()
                val userRotKeys = mutableListOf<KeyframePoint>()
                
                // Add staggered animation peaks representing shake, beat flash, and velocity graph edits
                for (offset in 0L..duration step beatInterval) {
                    val actualOffset = clip.trimStartMs + offset
                    // Shake and zoom peaks
                    userScaleKeys.add(KeyframePoint(actualOffset, 1.35f))
                    userScaleKeys.add(KeyframePoint((actualOffset + 250).coerceAtMost(clip.trimEndMs), 1.0f))
                    
                    userPosXKeys.add(KeyframePoint(actualOffset, 15f))
                    userPosXKeys.add(KeyframePoint((actualOffset + 150).coerceAtMost(clip.trimEndMs), -12f))
                    userPosXKeys.add(KeyframePoint((actualOffset + 300).coerceAtMost(clip.trimEndMs), 0f))
                    
                    userRotKeys.add(KeyframePoint(actualOffset, 3f))
                    userRotKeys.add(KeyframePoint((actualOffset + 200).coerceAtMost(clip.trimEndMs), -3f))
                    userRotKeys.add(KeyframePoint((actualOffset + 400).coerceAtMost(clip.trimEndMs), 0f))
                }
                
                clip.copy(
                    name = "${clip.name} (AI ${templateName.take(8)})",
                    activeAIEffects = fx,
                    scaleKeyframes = userScaleKeys,
                    positionXKeyframes = userPosXKeys,
                    positionYKeyframes = userPosYKeys,
                    rotationKeyframes = userRotKeys,
                    customLUT = LUTFilter.CYBER_PUNK,
                    speed = 1.25f
                )
            } else clip
        }

        _activeProject.value = proj.copy(clips = updatedClips)
        updateProjectsList()
    }

    // AI subtitle generation
    fun triggerAISubtitles() {
        if (_isGeneratingSubtitles.value) return
        _isGeneratingSubtitles.value = true
        _generatedSubtitles.value = emptyList()

        viewModelScope.launch {
            // Processing ticks
            delay(1500)
            _generatedSubtitles.value = listOf(
                SubtitleItem("WELCOME BACK TO MY VAPOR RUN", 500L, 3500L),
                SubtitleItem("CINE-CAP PRO DETECTED COGNITIVE BEATS", 4000L, 7500L),
                SubtitleItem("APPLYING FLUID DESKTOP KEYFRAME CONTROLS", 8000L, 11500L),
                SubtitleItem("AUTOMATED ROTATIONAL BLUR RENDER SUCCESSFUL", 12500L, 16000L),
                SubtitleItem("CINEMATIC NEON TRANSITIONS READY TO DROP", 17000L, 21500L)
            )
            _isGeneratingSubtitles.value = false
        }
    }

    // Add caption overlay manually
    fun addCaptionText(textStr: String, size: Float, colorHex: Color) {
        val proj = _activeProject.value ?: return
        val newText = TextOverlay(
            id = "text_${System.currentTimeMillis()}",
            text = textStr,
            timelineOffsetMs = _playheadMs.value,
            durationMs = 4000L,
            color = colorHex,
            fontSizeSp = size,
            animationType = "Fade pop"
        )
        _activeProject.value = proj.copy(textOverlays = proj.textOverlays + newText)
        updateProjectsList()
    }

    fun deleteCaption(textId: String) {
        val proj = _activeProject.value ?: return
        _activeProject.value = proj.copy(textOverlays = proj.textOverlays.filter { it.id != textId })
        if (_selectedTextId.value == textId) _selectedTextId.value = null
        updateProjectsList()
    }

    // Asset store downloads
    fun purchaseOrDownloadAsset(assetId: String) {
        _storeAssets.value = _storeAssets.value.map {
            if (it.id == assetId) it.copy(isDownloaded = true) else it
        }
    }

    // Export pipeline logic
    fun queueExport(res: String, fpsRate: Int) {
        val newJob = ExportJob(
            id = "CineCap_${(500..999).random()}_Render",
            resolution = res,
            fps = fpsRate,
            progress = 0f,
            status = "Pending"
        )
        
        val activeJobsList = _exportJobs.value.toMutableList()
        activeJobsList.add(0, newJob)
        _exportJobs.value = activeJobsList

        // Run automated fake background rendering sequence
        viewModelScope.launch {
            val jobIndex = _exportJobs.value.indexOfFirst { it.id == newJob.id }
            if (jobIndex != -1) {
                val updatedJobs = _exportJobs.value.toMutableList()
                updatedJobs[jobIndex] = updatedJobs[jobIndex].copy(status = "Rendering")
                _exportJobs.value = updatedJobs
                
                var percent = 0f
                while (percent < 1.0f) {
                    delay(180)
                    percent += (0.04f + (kotlin.random.Random.nextFloat() * 0.06f))
                    if (percent >= 1.0f) percent = 1.0f
                    
                    val innerIndex = _exportJobs.value.indexOfFirst { it.id == newJob.id }
                    if (innerIndex != -1) {
                        val renderJobs = _exportJobs.value.toMutableList()
                        renderJobs[innerIndex] = renderJobs[innerIndex].copy(
                            progress = percent,
                            status = if (percent >= 1.0f) "Completed" else "Rendering"
                        )
                        _exportJobs.value = renderJobs
                    }
                }
            }
        }
    }

    fun removeExportJob(jobId: String) {
        _exportJobs.value = _exportJobs.value.filter { it.id != jobId }
    }

    // Math/Sizing getters for timeline representation
    fun getProjectMaxDuration(): Long {
        val proj = _activeProject.value ?: return 1000L
        val mainTrackLength = proj.clips.filter { it.trackIndex == 0 }.sumOf { it.durationMs }
        val overlayTrackLength = proj.clips.filter { it.trackIndex != 0 }.maxOfOrNull { it.timelineOffsetMs + it.durationMs } ?: 0L
        val audioTrackLength = proj.audioTracks.maxOfOrNull { it.timelineOffsetMs + it.durationMs } ?: 0L
        val textTrackLength = proj.textOverlays.maxOfOrNull { it.timelineOffsetMs + it.durationMs } ?: 0L

        return Math.max(mainTrackLength, Math.max(overlayTrackLength, Math.max(audioTrackLength, textTrackLength))).coerceAtLeast(30000L) // Min view boundary 30s
    }

    private fun updateProjectsList() {
        val active = _activeProject.value ?: return
        _projects.value = _projects.value.map {
            if (it.id == active.id) active else it
        }
    }
}
