package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.AccentPlay
import com.example.video.VideoPlayerSurface

class MainActivity : ComponentActivity() {
    private val viewModel: AzeFlixViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var playingUrl by remember { mutableStateOf<String?>(null) }
                var activeTab by remember { mutableStateOf("home") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DarkBg,
                    bottomBar = {
                        if (playingUrl == null) {
                            AzeFlixBottomNavigation(
                                activeTab = activeTab,
                                onTabSelected = { activeTab = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (playingUrl != null) {
                            VideoPlayerSurface(
                                videoUrl = playingUrl!!,
                                onBack = { playingUrl = null }
                            )
                        } else {
                            when (activeTab) {
                                "home" -> {
                                    AzeFlixCatalogScreen(
                                        viewModel = viewModel,
                                        onPlayStream = { url -> playingUrl = url }
                                    )
                                }
                                "bookmark" -> {
                                    AzeFlixMockTabScreen(
                                        title = "Yaddaş",
                                        description = "Yadda saxladığınız filmlər və seriallar tezliklə burada görünəcək."
                                    )
                                }
                                "settings" -> {
                                    AzeFlixMockTabScreen(
                                        title = "Ayarlar",
                                        description = "AzeFlix tətbiq ayarları və stream tənzimləmələri."
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AzeFlixBottomNavigation(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = DarkCard,
        tonalElevation = 8.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = activeTab == "home",
            onClick = { onTabSelected("home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkBg,
                selectedTextColor = Color.White,
                indicatorColor = AccentPlay,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            ),
            icon = { Icon(Icons.Default.Home, contentDescription = "Ana Səhifə") },
            label = { Text("Ana Səhifə", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        )
        NavigationBarItem(
            selected = activeTab == "bookmark",
            onClick = { onTabSelected("bookmark") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkBg,
                selectedTextColor = Color.White,
                indicatorColor = AccentPlay,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            ),
            icon = { Icon(Icons.Default.Star, contentDescription = "Yaddaş") },
            label = { Text("Yaddaş", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        )
        NavigationBarItem(
            selected = activeTab == "settings",
            onClick = { onTabSelected("settings") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DarkBg,
                selectedTextColor = Color.White,
                indicatorColor = AccentPlay,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            ),
            icon = { Icon(Icons.Default.Settings, contentDescription = "Ayarlar") },
            label = { Text("Ayarlar", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        )
    }
}

@Composable
fun AzeFlixMockTabScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (title == "Yaddaş") Icons.Default.Star else Icons.Default.Settings,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 32.dp),
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AzeFlixCatalogScreen(
    viewModel: AzeFlixViewModel,
    onPlayStream: (String) -> Unit
) {
    val uiState by viewModel.rawState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Aze",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.testTag("app_title")
                )
                Text(
                    text = "Flix",
                    color = TextSecondary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(
                onClick = { viewModel.loadStreams() },
                modifier = Modifier
                    .background(DarkSurface, CircleShape)
                    .testTag("refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Yenilə",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            prefix = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.padding(end = 8.dp)
                )
            },
            placeholder = { Text("Filmləri axtar...", color = TextSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = TextMuted,
                unfocusedBorderColor = DarkSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val state = uiState) {
                is AzeFlixUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Filmlər və dizilər yüklənir...",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                is AzeFlixUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = state.message,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadStreams() },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface)
                            ) {
                                Text("Yenidən cəhd et", color = Color.White)
                            }
                        }
                    }
                }
                is AzeFlixUiState.Success -> {
                    val filteredList = state.items.filter {
                        it.title.contains(searchQuery, ignoreCase = true)
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Featured Hero Section (Displays the first item beautifully)
                        if (filteredList.isNotEmpty() && searchQuery.isEmpty()) {
                            val heroItem = filteredList.first()
                            AzeFlixHeroBanner(
                                heroItem = heroItem,
                                onPlay = { onPlayStream(heroItem.streamUrl) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // List Section Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Axtarış Nəticələri" else "Bütün Filmlər",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                            Text(
                                text = "Server: 82.194.0.345",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (filteredList.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Axtarışa uyğun film tapılmadı.",
                                    color = TextSecondary,
                                    fontSize = 16.sp
                                )
                            }
                        } else {
                            // Professional Movie Grid View
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                // Skip the first item if displayed in hero, unless user has active search
                                val listToShow = if (filteredList.size > 1 && searchQuery.isEmpty()) {
                                    filteredList.subList(1, filteredList.size)
                                } else {
                                    filteredList
                                }

                                items(listToShow) { item ->
                                    AzeFlixItemGridCard(
                                        item = item,
                                        onClick = { onPlayStream(item.streamUrl) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AzeFlixHeroBanner(
    heroItem: MediaItemData,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.77f) // Wide 16:9 like aspect-video
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!heroItem.logoUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = heroItem.logoUrl,
                    contentDescription = heroItem.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurface, DarkCard)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            // Dark gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                            startY = 100f
                        )
                    )
            )

            // Centered Glassmorphic Play button
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Oynat",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Text overlay at bottom-left
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "YENİ ƏLAVƏ EDİLDİ",
                    color = AccentPlay,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = heroItem.title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun AzeFlixItemGridCard(
    item: MediaItemData,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("stream_item_${item.title.replace(" ", "_")}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f), // Elegant vertical movie poster style 3:4
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!item.logoUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = item.logoUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // HD / 4K badge
                val isHD = item.title.contains("HD", ignoreCase = true)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isHD) "HD" else "4K",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Centered subtle Play hover icon
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Oynat",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Title and meta
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = item.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                lineHeight = 16.sp
            )
            Text(
                text = "Film / Dizi",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
