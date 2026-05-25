package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StoreAsset

@Composable
fun StorePanel(
    modifier: Modifier = Modifier,
    assets: List<StoreAsset>,
    onDownloadAsset: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Effects") }
    val categories = listOf("Effects", "LUTs", "Sound Effects", "Fonts Store")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp)
    ) {
        // Section 1: Promo Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF), Color(0xFF06B6D4))
                    )
                )
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("PRO MARKETPLACE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Unlock Cyber Horizon Pack",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Get 40+ trending transitions & sound waves for Free",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .align(Alignment.CenterEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CloudDownload, "", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 2: Category Selector Row
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory),
            containerColor = Color.Transparent,
            contentColor = Color(0xFF00FFCC),
            edgePadding = 0.dp,
            divider = {},
            indicator = { tabPositions ->
                if (tabPositions.isNotEmpty()) {
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategory)])
                            .height(3.dp)
                            .background(Color(0xFF00FFCC), RoundedCornerShape(3.dp))
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = {
                        Text(
                            text = cat,
                            fontSize = 12.sp,
                            fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    selectedContentColor = Color(0xFF00FFCC),
                    unselectedContentColor = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 3: GRID Items
        val filteredAssets = assets.filter { it.category == selectedCategory }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredAssets) { asset ->
                StoreItemCard(asset = asset, onDownload = { onDownloadAsset(asset.id) })
            }
        }
    }
}

@Composable
fun StoreItemCard(
    asset: StoreAsset,
    onDownload: () -> Unit
) {
    var animateDownload by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(135.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(asset.previewColor.copy(alpha = 0.2f))
                        .border(1.dp, asset.previewColor, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (asset.category == "Effects") Icons.Default.AutoAwesome
                                     else if (asset.category == "LUTs") Icons.Default.FilterVintage
                                     else if (asset.category == "Fonts Store") Icons.Default.FontDownload
                                     else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = asset.previewColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(text = "${asset.sizeMb}MB", color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column {
                Text(
                    text = asset.name,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = asset.description,
                    color = Color.Gray,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Default.TrendingUp, "", tint = Color(0xFF00FFCC), modifier = Modifier.size(10.dp))
                    Text(text = asset.installsCount, color = Color(0xFF00FFCC), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                if (asset.isDownloaded) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(100.dp))
                            .border(0.5.dp, Color(0xFF10B981), RoundedCornerShape(100.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Installed", color = Color(0xFF10B981), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF3B82F6))
                            .clickable {
                                animateDownload = true
                                onDownload()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (animateDownload) {
                            CircularProgressIndicator(modifier = Modifier.size(8.dp), strokeWidth = 1.dp, color = Color.White)
                        } else {
                            Icon(Icons.Default.CloudDownload, "", tint = Color.White, modifier = Modifier.size(10.dp))
                        }
                        Text("Get", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
