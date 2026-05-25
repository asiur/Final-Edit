package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Project
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.VideoEditorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Main Workspace Layout
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryDark)
                ) {
                    CineCapWorkspace()
                }
            }
        }
    }
}

@Composable
fun CineCapWorkspace(
    viewModel: VideoEditorViewModel = viewModel()
) {
    val activeProject by viewModel.activeProject.collectAsState()
    val projectsList by viewModel.projects.collectAsState()
    val editMode by viewModel.editMode.collectAsState()
    val activePanel by viewModel.activePanel.collectAsState()

    val playheadMs by viewModel.playheadMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val selectedClipId by viewModel.selectedClipId.collectAsState()
    val selectedAudioId by viewModel.selectedAudioId.collectAsState()
    val selectedTextId by viewModel.selectedTextId.collectAsState()

    val subtitles by viewModel.generatedSubtitles.collectAsState()
    val isGeneratingSubtitles by viewModel.isGeneratingSubtitles.collectAsState()
    val isSplittingBackground by viewModel.isSplittingBackground.collectAsState()
    val storeAssets by viewModel.storeAssets.collectAsState()
    val exportJobs by viewModel.exportJobs.collectAsState()

    var showProjectSelector by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PrimaryDark,
        topBar = {
            // Elegant Cosmic dark bar with neon details
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .systemBarsPadding(),
                color = SurfaceDark,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo + Project name selection dropdown trigger
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showProjectSelector = !showProjectSelector }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElegantCyan)
                                .border(1.dp, ElegantCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MovieFilter,
                                contentDescription = "Logo",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "CineCap Pro",
                                    color = SlateText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Icon(Icons.Default.ArrowDropDown, "", tint = ElegantCyan, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = activeProject?.name ?: "No project selected",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(130.dp)
                            )
                        }
                    }

                    // CENTRAL WORKSTATION SWITCHER: CapCut (Quick) vs KineMaster (Pro)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.Black)
                            .border(1.dp, FaintBorder, RoundedCornerShape(100.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick Mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (editMode == "QUICK") ElegantCyan else Color.Transparent)
                                .clickable { viewModel.setEditMode("QUICK") }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "",
                                    tint = if (editMode == "QUICK") Color.Black else SlateGrey,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "CAPCUT RAPID",
                                    color = if (editMode == "QUICK") Color.Black else SlateGrey,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Pro Mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (editMode == "PRO") Color(0xFF6366F1) else Color.Transparent)
                                .clickable { viewModel.setEditMode("PRO") }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DesktopMac,
                                    contentDescription = "",
                                    tint = if (editMode == "PRO") Color.White else SlateGrey,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "PRO STUDIO",
                                    color = if (editMode == "PRO") Color.White else SlateGrey,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    // Action buttons: Quick Export Queue trigger
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElegantCyan)
                            .clickable { viewModel.setPanel("EXPORT") }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("export_trigger"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Publish, "", tint = Color.Black, modifier = Modifier.size(14.dp))
                            Text("EXPORT", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        },
        bottomBar = {
            // High status black bottom navigation matching Material 3
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                // Panel tabs
                NavigationBarItem(
                    selected = activePanel == "TIMELINE",
                    onClick = { viewModel.setPanel("TIMELINE") },
                    icon = { Icon(Icons.Default.Timeline, "Timeline") },
                    label = { Text("Timeline", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = SlateGrey,
                        unselectedTextColor = SlateGrey
                    )
                )

                NavigationBarItem(
                    selected = activePanel == "AI_HUB",
                    onClick = { viewModel.setPanel("AI_HUB") },
                    icon = { Icon(Icons.Default.AutoAwesome, "AI Tools") },
                    label = { Text("AI Hub", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = SlateGrey,
                        unselectedTextColor = SlateGrey
                    )
                )

                NavigationBarItem(
                    selected = activePanel == "STORE",
                    onClick = { viewModel.setPanel("STORE") },
                    icon = { Icon(Icons.Default.ShoppingCart, "Asset Store") },
                    label = { Text("Store", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = SlateGrey,
                        unselectedTextColor = SlateGrey
                    )
                )

                NavigationBarItem(
                    selected = activePanel == "EXPORT",
                    onClick = { viewModel.setPanel("EXPORT") },
                    icon = { Icon(Icons.Default.Memory, "Transcode Console") },
                    label = { Text("Transcoder", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElegantCyan,
                        selectedTextColor = ElegantCyan,
                        indicatorColor = ElegantCyan.copy(alpha = 0.15f),
                        unselectedIconColor = SlateGrey,
                        unselectedTextColor = SlateGrey
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val project = activeProject
            if (project != null) {
                // Select and present active screens dynamically
                Crossfade(targetState = activePanel, label = "workspace_screen_swap") { panel ->
                    when (panel) {
                        "TIMELINE" -> {
                            if (editMode == "QUICK") {
                                QuickEditUI(
                                    viewModel = viewModel,
                                    project = project,
                                    playheadMs = playheadMs,
                                    isPlaying = isPlaying,
                                    selectedClipId = selectedClipId
                                )
                            } else {
                                ProEditUI(
                                    viewModel = viewModel,
                                    project = project,
                                    playheadMs = playheadMs,
                                    isPlaying = isPlaying,
                                    selectedClipId = selectedClipId,
                                    selectedAudioId = selectedAudioId,
                                    selectedTextId = selectedTextId
                                )
                            }
                        }
                        "AI_HUB" -> {
                            val activeClip = project.clips.find { it.id == selectedClipId }
                            AISmartHub(
                                activeClip = activeClip,
                                isGeneratingSubtitles = isGeneratingSubtitles,
                                isSplittingBackground = isSplittingBackground,
                                subtitles = subtitles,
                                onTriggerSubtitles = { viewModel.triggerAISubtitles() },
                                onToggleChromaKey = { id -> viewModel.toggleClipChromaKey(id) },
                                onToggleBackgroundRemover = { id -> viewModel.toggleClipBackgroundRemover(id) },
                                onToggleFaceBeauty = { id -> viewModel.toggleFaceBeauty(id) },
                                onSetBeautyLevel = { id, lvl -> viewModel.setFaceBeautyLevel(id, lvl) }
                            )
                        }
                        "STORE" -> {
                            StorePanel(
                                assets = storeAssets,
                                onDownloadAsset = { id -> viewModel.purchaseOrDownloadAsset(id) }
                            )
                        }
                        "EXPORT" -> {
                            ExportPanel(
                                projectDurationMs = viewModel.getProjectMaxDuration(),
                                exportJobs = exportJobs,
                                onQueueExport = { res, fps -> viewModel.queueExport(res, fps) },
                                onCancelJob = { id -> viewModel.removeExportJob(id) }
                            )
                        }
                    }
                }
            } else {
                // Empty state of active projects
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.MovieCreation, "", tint = Color.Gray, modifier = Modifier.size(50.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No projects configured inside CineCap.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }

            // Project selection Drop Down popup Drawer
            AnimatedVisibility(
                visible = showProjectSelector,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                Surface(
                    color = SurfaceDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, FaintBorder),
                    tonalElevation = 16.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Switch CineCap Project",
                            color = SlateText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            projectsList.forEach { p ->
                                val isAct = p.id == activeProject?.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isAct) ElegantCyan.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.3f))
                                        .border(0.5.dp, if (isAct) ElegantCyan else FaintBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.selectProject(p)
                                            showProjectSelector = false
                                        }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = p.name, color = SlateText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "Modified ${p.dateModified}", color = SlateGrey, fontSize = 9.sp)
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val layoutLabel = if (p.aspectWidth == 16) "16:9 Cinema" else "9:16 Shorts"
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = layoutLabel, color = Color.LightGray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }

                                        if (isAct) {
                                            Icon(Icons.Default.Check, "", tint = ElegantCyan, modifier = Modifier.size(16.dp))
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
}
