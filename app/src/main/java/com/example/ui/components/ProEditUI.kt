package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.viewmodel.VideoEditorViewModel

@Composable
fun ProEditUI(
    viewModel: VideoEditorViewModel,
    project: Project,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?,
    selectedAudioId: String?,
    selectedTextId: String?
) {
    var inspectorTab by remember { mutableStateOf("COLOR") }
    val inspectorTabs = listOf("COLOR", "AUDIO", "KEYFRAME", "CAPCUT AI")

    val activeClip = remember(selectedClipId, project.clips) {
        project.clips.find { it.id == selectedClipId }
    }

    val activeAudio = remember(selectedAudioId, project.audioTracks) {
        project.audioTracks.find { it.id == selectedAudioId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030712))
    ) {
        // Step 1: Horizontal Top Grid splits Monitor viewport left vs Inspector control panel right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Monitor Viewport (Left)
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Video Screen Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val subsState by viewModel.generatedSubtitles.collectAsState()
                    VideoCanvas(
                        modifier = Modifier.fillMaxSize(),
                        playheadMs = playheadMs,
                        clips = project.clips,
                        hasAspectGrid = true,
                        aspectWidth = 16,
                        aspectHeight = 9,
                        subtitles = subsState,
                        selectedClipId = selectedClipId
                    )
                }

                // Playback monitor timeline scrubber row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Timer playhead
                    Text(
                        text = String.format("%02d:%02d.%02d", (playheadMs / 1000) / 60, (playheadMs / 1000) % 60, (playheadMs % 1000) / 10),
                        color = Color(0xFF00FFCC),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )

                    // Control buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.scrubTo(0L) }) {
                            Icon(Icons.Default.SkipPrevious, "Rewind", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { viewModel.togglePlayback() },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00FFCC))
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.scrubTo(viewModel.getProjectMaxDuration()) }) {
                            Icon(Icons.Default.SkipNext, "Fast Forward", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Total project time
                    val maxDur = viewModel.getProjectMaxDuration()
                    Text(
                        text = String.format("%02d:%02d.00", (maxDur / 1000) / 60, (maxDur / 1000) % 60),
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Advanced Inspector panel drawer (Right)
            Card(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0F19)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Small visual tab switcher inside card header
                    ScrollableTabRow(
                        selectedTabIndex = inspectorTabs.indexOf(inspectorTab),
                        containerColor = Color.Black.copy(alpha = 0.4f),
                        contentColor = Color(0xFF00FFCC),
                        edgePadding = 0.dp,
                        divider = {},
                        indicator = { tabPositions ->
                            if (tabPositions.isNotEmpty()) {
                                Box(
                                    Modifier
                                        .tabIndicatorOffset(tabPositions[inspectorTabs.indexOf(inspectorTab)])
                                        .height(2.dp)
                                        .background(Color(0xFF00FFCC))
                                )
                            }
                        }
                    ) {
                        inspectorTabs.forEach { tab ->
                            Tab(
                                selected = inspectorTab == tab,
                                onClick = { inspectorTab = tab },
                                text = {
                                    Text(
                                        text = tab,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                },
                                selectedContentColor = Color(0xFF00FFCC),
                                unselectedContentColor = Color.Gray
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(10.dp)
                    ) {
                        when (inspectorTab) {
                            "COLOR" -> ProInspectorColor(activeClip, onLUTUpdate = { viewModel.updateClipLUT(activeClip!!.id, it) })
                            "AUDIO" -> ProInspectorAudio(activeClip, activeAudio, onSetVol = { id, vol -> viewModel.updateClipVolume(id, vol) })
                            "KEYFRAME" -> ProInspectorKeyframe(viewModel, activeClip)
                            "CAPCUT AI" -> ProInspectorCapCutHybrid(viewModel, activeClip)
                        }
                    }
                }
            }
        }

        // Step 2: The Multi-Layer Pro timeline taking bottom half
        ProTimeline(
            playheadMs = playheadMs,
            clips = project.clips,
            audioTracks = project.audioTracks,
            textOverlays = project.textOverlays,
            projectDurationMs = viewModel.getProjectMaxDuration(),
            selectedClipId = selectedClipId,
            selectedAudioId = selectedAudioId,
            selectedTextId = selectedTextId,
            onScrub = { viewModel.scrubTo(it) },
            onSelectClip = { viewModel.selectClip(it) },
            onSelectAudio = { viewModel.selectedAudioId.let { _ -> viewModel.selectClip(null) } }, // Selecting audio row
            onSelectText = { },
            onTrimRange = { id, start, end -> viewModel.trimClip(id, start, end) },
            onSplitClip = { id -> viewModel.splitClipAtPlayhead(id) }
        )
    }
}

// Subcomponent 1: COLOR GRADINGS, EXPOSURE AND RGB CURVE SIMULATOR
@Composable
fun ProInspectorColor(
    activeClip: VideoClip?,
    onLUTUpdate: (LUTFilter) -> Unit
) {
    if (activeClip == null) {
        EmptyInspectorPlaceholder("Select a video clip to access LUTs grading core.")
        return
    }

    var expSlider by remember { mutableStateOf(0.5f) }
    var satSlider by remember { mutableStateOf(0.5f) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Creative LUT Profiles", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(LUTFilter.values()) { lut ->
                val isSelected = activeClip.customLUT == lut
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) Color(0xFF00FFCC) else Color.Black)
                        .border(1.dp, if (isSelected) Color(0xFF00FFCC) else Color(0xFF1E293B), RoundedCornerShape(6.dp))
                        .clickable { onLUTUpdate(lut) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lut.displayName.substringBefore(" "),
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Divider(color = Color(0xFF1E293B), thickness = 0.5.dp)

        // Linear Exposure
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Exposure", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.width(60.dp))
            Slider(
                value = expSlider,
                onValueChange = { expSlider = it },
                colors = SliderDefaults.colors(activeTrackColor = Color(0xFF00FFCC), thumbColor = Color(0xFF00FFCC)),
                modifier = Modifier.height(24.dp)
            )
        }

        // Saturation
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Saturation", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.width(60.dp))
            Slider(
                value = satSlider,
                onValueChange = { satSlider = it },
                colors = SliderDefaults.colors(activeTrackColor = Color(0xFF00FFCC), thumbColor = Color(0xFF00FFCC)),
                modifier = Modifier.height(24.dp)
            )
        }

        // Miniature color curve graph vector
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black, RoundedCornerShape(6.dp))
                .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                .padding(4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw curve grids
                val w = size.width
                val h = size.height
                drawLine(color = Color.DarkGray, start = Offset(0f, h / 2f), end = Offset(w, h / 2f), strokeWidth = 1f)
                drawLine(color = Color.DarkGray, start = Offset(w / 2f, 0f), end = Offset(w / 2f, h), strokeWidth = 1f)

                // Draw linear transfer function curve representing color grade mapping
                val path = androidx.compose.ui.graphics.Path()
                path.moveTo(0f, h)
                path.cubicTo(w * 0.25f, h * 0.9f, w * 0.65f, h * 0.15f, w, 0f)
                drawPath(
                    path = path,
                    color = Color(0xFF00FFCC),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )

                // Anchor points
                drawCircle(color = Color.White, radius = 4f, center = Offset(w * 0.65f, h * 0.15f))
            }
        }
    }
}

// Subcomponent 2: VOICE ENHANCEMENT & PRO AUDIO MIXER
@Composable
fun ProInspectorAudio(
    activeClip: VideoClip?,
    activeAudio: AudioClip?,
    onSetVol: (String, Float) -> Unit
) {
    if (activeClip == null && activeAudio == null) {
        EmptyInspectorPlaceholder("Select a video clip or sound wave card to open mixing slides.")
        return
    }

    var noiseFilterEnabled by remember { mutableStateOf(true) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Multi-Channel mixing levels", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        if (activeClip != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(0.5.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("Selected: ${activeClip.name}", color = Color(0xFF00FFCC), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, "", tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Vol: ${(activeClip.volume * 100).toInt()}%", color = Color.LightGray, fontSize = 9.sp, modifier = Modifier.width(45.dp))
                        Slider(
                            value = activeClip.volume,
                            onValueChange = { onSetVol(activeClip.id, it) },
                            colors = SliderDefaults.colors(activeTrackColor = Color(0xFF00FFCC), thumbColor = Color(0xFF00FFCC)),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // AI Noise reduction switches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black)
                .clickable { noiseFilterEnabled = !noiseFilterEnabled }
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("AI Vocal Isolated Noise Guard", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Bypasses HVAC, fans, traffic, and high room echo", color = Color.Gray, fontSize = 8.sp)
            }
            Switch(
                checked = noiseFilterEnabled,
                onCheckedChange = { noiseFilterEnabled = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Color(0xFF00FFCC)),
                modifier = Modifier.scale(0.85f)
            )
        }

        // Real-time audio EQ peak bouncing simulation drawing
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black, RoundedCornerShape(6.dp))
                .padding(8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                for (i in 0..12) {
                    val fl = (15..85).random()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(fl.dp)
                            .background(
                                color = if (fl > 75) Color(0xFFFF5E62) else Color(0xFF00FFCC),
                                shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                            )
                    )
                }
            }
        }
    }
}

// Subcomponent 3: FLUID KEYFRAME ANCHORS POSITIONING
@Composable
fun ProInspectorKeyframe(
    viewModel: VideoEditorViewModel,
    activeClip: VideoClip?
) {
    if (activeClip == null) {
        EmptyInspectorPlaceholder("Highlight visual track to activate rotational or transform keying core.")
        return
    }

    val activeProp by viewModel.activeKeyframeProperty.collectAsState()
    val properties = listOf("SCALE", "OPACITY", "POSITION_X", "ROTATION")

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Frame Keyframe Sequencer", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        // Select scale/rot channels
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(properties) { prop ->
                val isSel = activeProp == prop
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSel) Color(0xFF00FFCC) else Color.Black)
                        .clickable { viewModel.selectKeyframeProperty(prop) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = prop,
                        color = if (isSel) Color.Black else Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Divider(color = Color(0xFF1E293B), thickness = 0.5.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Selected channel: $activeProp", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)

            // Buttons: PLUS and MINUS representing adding/removing keyframe Diamond at Playhead
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { viewModel.addKeyframeAtPlayhead() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(Icons.Default.Add, "", modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("ADD DIAMOND", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.removeKeyframeAtPlayhead() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5E62), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(Icons.Default.Remove, "", modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("REMOVE", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black, RoundedCornerShape(8.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.BlurCircular, "", tint = Color(0xFF3B82F6), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Keyframes Diamond points will be pinned at timeline cursor. Move playhead time and click Add to key transforms.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )
            }
        }
    }
}

// Subcomponent 4: HYBRID ON-TAP AI EFFECTS
@Composable
fun ProInspectorCapCutHybrid(
    viewModel: VideoEditorViewModel,
    activeClip: VideoClip?
) {
    if (activeClip == null) {
        EmptyInspectorPlaceholder("Highlight visual track to map automatic CapCut templates instantly.")
        return
    }

    val effectsPreset = listOf(
        Pair("Cinematic Zoom Flash", "Auto zooms and flashes whites at sound frequencies."),
        Pair("Trauma Shake Velocity", "Induces aggressive tremor shakes and curves slow speed."),
        Pair("Edge Bloom Neon Glow", "Extract edges and overlays chroma gradient bloom.")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Hybrid CapCut AI Packages", color = Color(0xFF00FFCC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Auto-generate complex keyframe formulas into pro tracks in one click.", color = Color.Gray, fontSize = 9.sp, lineHeight = 11.sp)

        Divider(color = Color(0xFF1E293B), thickness = 0.5.dp)

        effectsPreset.forEach { preset ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black)
                    .border(0.5.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                    .clickable { viewModel.applyHyrbidAITemplate(preset.first) }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                    Text(preset.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(preset.second, color = Color.Gray, fontSize = 8.sp, lineHeight = 10.sp)
                }

                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(colors = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF))),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("APPLY AI", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun EmptyInspectorPlaceholder(desc: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(Icons.Default.Info, "", tint = Color.DarkGray, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = desc,
                color = Color.Gray,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}
