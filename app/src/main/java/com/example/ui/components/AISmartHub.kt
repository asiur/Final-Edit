package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VideoClip

@Composable
fun AISmartHub(
    modifier: Modifier = Modifier,
    activeClip: VideoClip?,
    isGeneratingSubtitles: Boolean,
    isSplittingBackground: Boolean,
    subtitles: List<com.example.model.SubtitleItem>,
    onTriggerSubtitles: () -> Unit,
    onToggleChromaKey: (String) -> Unit,
    onToggleBackgroundRemover: (String) -> Unit,
    onToggleFaceBeauty: (String) -> Unit,
    onSetBeautyLevel: (String, Float) -> Unit
) {
    var aiLogText by remember { mutableStateOf("AI System idling. Connected to Core Neural Engine.") }

    LaunchedEffect(isGeneratingSubtitles, isSplittingBackground) {
        if (isGeneratingSubtitles) {
            aiLogText = "Analyzing timeline audio... [1/3]\nTranscribing voice peaks... [2/3]\nSyncing kinetic text segments... [3/3]"
        } else if (isSplittingBackground) {
            aiLogText = "Interpolating keyframe splits... Splitting frames... Matrix sync'd."
        } else {
            aiLogText = "Neural Engine Ready. Select or trigger smart workflows above."
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: AI Auto Subtitle / Captions Generation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Subtitles, "AI Cap", tint = Color(0xFF00FFCC), modifier = Modifier.size(24.dp))
                            Column {
                                Text("AI Smart Captioner", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Transcribe timeline audio in one tap", color = Color.Gray, fontSize = 11.sp)
                            }
                        }

                        if (isGeneratingSubtitles) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF00FFCC))
                        } else {
                            Button(
                                onClick = onTriggerSubtitles,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFCC), contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Generate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (subtitles.isNotEmpty()) {
                        Text(
                            text = "Generated Captions Tracker:",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            subtitles.take(3).forEach { sub ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "\"${sub.text}\"", color = Color(0xFF00FFCC), fontSize = 11.sp, maxLines = 1)
                                    Text(
                                        text = "${sub.startMs / 1000}s - ${sub.endMs / 1000}s",
                                        color = Color.Gray,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            if (subtitles.size > 3) {
                                Text(
                                    text = "+ ${subtitles.size - 3} more segments...",
                                    color = Color.Gray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No dynamic subtitles synchronized yet.", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Section 2: Smart Backdrop & Green Screen replacement tools
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("AI Object Isolation & Compositing", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Auto isolate subject and replace alpha chroma pixels", color = Color.Gray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeClip != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Backdrop removal
                            AICheckRow(
                                title = "AI Smart Cutout (Backdrop Remover)",
                                description = "Erase background elements dynamically via auto-tracking contours",
                                isChecked = activeClip.isBackdropRemoved,
                                onToggle = { onToggleBackgroundRemover(activeClip.id) }
                            )

                            // Chroma Key
                            AICheckRow(
                                title = "Chroma Key (Green Screen Simulator)",
                                description = "Subtract high-amplitude greens and replace with next track",
                                isChecked = activeClip.isChromaKeyEnabled,
                                onToggle = { onToggleChromaKey(activeClip.id) }
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Select an active clip in timeline to configure keys.", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Section 3: Beauty face tracking filters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("AI Beauty Filters & Face Liquify", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Identify human facial nodes and apply smoothing maps", color = Color.Gray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeClip != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AICheckRow(
                                title = "Face Node Mesh Tracking",
                                description = "Smart scan face structures to preserve natural glow overlays",
                                isChecked = activeClip.isFaceBeautyEnabled,
                                onToggle = { onToggleFaceBeauty(activeClip.id) }
                            )

                            if (activeClip.isFaceBeautyEnabled) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Beauty Level: ${(activeClip.faceBeautyLevel * 100).toInt()}%", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.width(90.dp))
                                    Slider(
                                        value = activeClip.faceBeautyLevel,
                                        onValueChange = { onSetBeautyLevel(activeClip.id, it) },
                                        colors = SliderDefaults.colors(
                                            activeTrackColor = Color(0xFF00FFCC),
                                            thumbColor = Color(0xFF00FFCC)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Select an active clip to unlock beauty maps.", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Section 4: AI Engine Pipeline logs
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black, RoundedCornerShape(8.dp))
                    .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Neural Pipeline Diagnostic Log", color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00FFCC))
                        )
                    }
                    Text(
                        text = aiLogText,
                        color = Color(0xFF00FFCC),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AICheckRow(
    title: String,
    description: String,
    isChecked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
            .clickable { onToggle() }
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(description, color = Color.Gray, fontSize = 9.sp, lineHeight = 12.sp)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color(0xFF00FFCC),
                uncheckedTrackColor = Color(0xFF1E293B)
            )
        )
    }
}
