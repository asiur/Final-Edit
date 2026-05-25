package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Project
import com.example.model.VideoClip
import com.example.viewmodel.VideoEditorViewModel

@Composable
fun QuickEditUI(
    viewModel: VideoEditorViewModel,
    project: Project,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?
) {
    var isAITemplateDrawerOpen by remember { mutableStateOf(false) }

    val mockTemplates = listOf(
        Pair("Cinema-Shake Drop", Color(0xFFFF5E62)),
        Pair("Holo Green Matrix", Color(0xFF00FF00)),
        Pair("Blooming Edge Glow", Color(0xFF00FFCC)),
        Pair("Auto-Velocity Shift", Color(0xFFFFCC00)),
        Pair("Vapor Wave Pulse", Color(0xFFD946EF))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Step 1: Small Vertical Preview Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFF0055), Color(0xFF00FFCC))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Bolt, "", tint = Color.Black, modifier = Modifier.size(16.dp))
                }
                Column {
                    Text(
                        text = "CapCut AI Rapid Mode",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = project.name,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Info Sticker
            Box(
                modifier = Modifier
                    .background(Color.Yellow.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
                    .border(0.5.dp, Color.Yellow, RoundedCornerShape(100.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "9:16 vertical shorts",
                    color = Color.Yellow,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Step 2: Main Simulated 9:16 Video Player view
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
        ) {
            val subsState by viewModel.generatedSubtitles.collectAsState()
            VideoCanvas(
                modifier = Modifier.fillMaxSize(),
                playheadMs = playheadMs,
                clips = project.clips,
                hasAspectGrid = false,
                aspectWidth = 9,
                aspectHeight = 16,
                subtitles = subsState,
                selectedClipId = selectedClipId
            )
        }

        // Step 3: Fast Interactive Storyboard Tracker (horizontal row of stacked clips)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Storyboard Track",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Duration: ${viewModel.getProjectMaxDuration() / 1000}s",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                    .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(project.clips.filter { it.trackIndex == 0 }.sortedBy { it.timelineOffsetMs }) { clip ->
                    val isSel = clip.id == selectedClipId
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(clip.colorStart, clip.colorEnd)
                                )
                            )
                            .border(
                                width = if (isSel) 2.dp else 0.5.dp,
                                color = if (isSel) Color(0xFF00FFCC) else Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { viewModel.selectClip(if (isSel) null else clip.id) }
                            .padding(6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column {
                            Text(
                                text = clip.name,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${clip.durationMs / 1000}s",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (clip.activeAIEffects.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "",
                                tint = Color(0xFF00FFCC),
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }

                // Add Clip fast trigger square
                item {
                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .border(0.5.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .clickable {
                                viewModel.addClipToTimeline(
                                    dummyName = "Shorts Beat Asset",
                                    color1 = Color(0xFFFF8C00),
                                    color2 = Color(0xFFFFD700),
                                    durationMs = 5000L
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, "", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Step 4: Rapid Playback Controller Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play time indicator
            Text(
                text = String.format("%02d:%02d", (playheadMs / 1000) / 60, (playheadMs / 1000) % 60),
                color = Color.LightGray,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            // Play / Pause big rounded button
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00FFCC))
                    .clickable { viewModel.togglePlayback() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Quick Caption trigger button
            IconButton(onClick = { viewModel.triggerAISubtitles() }) {
                Icon(Icons.Default.Subtitles, "AI Cap", tint = Color.LightGray)
            }
        }

        // Step 5: ONE-CLICK AI TEMPLATE DRAWER TRIGGER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF))
                    )
                )
                .clickable {
                    if (selectedClipId == null) {
                        // Highlight standard first clip to help beginners
                        if (project.clips.isNotEmpty()) {
                            viewModel.selectClip(project.clips.first().id)
                        }
                    }
                    isAITemplateDrawerOpen = true
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, "", tint = Color.White, modifier = Modifier.size(18.dp))
                Text(
                    text = "APPLY ONE-CLICK AI CAP-PACK TEMPLATES",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Dynamic Drawers representing overlay triggers
        AnimatedVisibility(
            visible = isAITemplateDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                color = Color(0xFF0F172A)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CapCut AI Rapid Compositing pack",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        IconButton(onClick = { isAITemplateDrawerOpen = false }) {
                            Icon(Icons.Default.Close, "", tint = Color.Gray)
                        }
                    }

                    Text(
                        text = "Instantly maps velocity curves, neon flares, and coordinate tremors to selected clip aligned to underlying beats.",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (selectedClipId == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Please select or tap a storyboard card first.", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(mockTemplates) { template ->
                                Box(
                                    modifier = Modifier
                                        .width(135.dp)
                                        .height(75.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(2.dp, template.second, RoundedCornerShape(8.dp))
                                        .background(template.second.copy(alpha = 0.12f))
                                        .clickable {
                                            viewModel.applyHyrbidAITemplate(template.first)
                                            isAITemplateDrawerOpen = false
                                        }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    Column {
                                        Icon(Icons.Default.AutoAwesome, "", tint = template.second, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(template.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        Text("TAP TO MAP", color = template.second, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
