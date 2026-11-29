package com.streamhub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.streamhub.app.model.ContentCategory
import com.streamhub.app.model.MediaItem
import com.streamhub.app.model.SampleCatalog
import com.streamhub.app.model.SubscriptionTier
import com.streamhub.app.model.UserSubscription
import com.streamhub.app.ui.screens.SubscriptionScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                StreamHubApp()
            }
        }
    }
}

@Composable
fun StreamHubApp() {
    var subscription by remember { mutableStateOf(UserSubscription()) }
    var selectedCategory by remember { mutableStateOf(ContentCategory.MOVIES) }
    var showSubscriptionScreen by remember { mutableStateOf(false) }
    var activeItem by remember { mutableStateOf<MediaItem?>(null) }

    if (showSubscriptionScreen) {
        SubscriptionScreen(
            subscription = subscription,
            onSelectTier = { tier ->
                subscription = UserSubscription(
                    isActive = true,
                    tier = tier,
                    expiryDate = tier.calculateExpiryDate()
                )
            },
            onCancelSubscription = {
                subscription = UserSubscription(
                    isActive = false,
                    tier = SubscriptionTier.FREE,
                    expiryDate = null
                )
            },
            onBack = { showSubscriptionScreen = false }
        )
        return
    }

    val currentPlaying = activeItem
    if (currentPlaying != null) {
        PlayerScreen(
            item = currentPlaying,
            onClose = { activeItem = null }
        )
        return
    }

    val filteredItems = remember(selectedCategory) {
        SampleCatalog.items.filter { it.category == selectedCategory }
    }

    HomeCatalogScreen(
        selectedCategory = selectedCategory,
        onSelectCategory = { selectedCategory = it },
        items = filteredItems,
        subscription = subscription,
        onOpenSubscriptions = { showSubscriptionScreen = true },
        onPlayItem = { item ->
            val canWatch = !item.isPremiumOnly || subscription.isActive
            if (canWatch) {
                activeItem = item
            } else {
                showSubscriptionScreen = true
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeCatalogScreen(
    selectedCategory: ContentCategory,
    onSelectCategory: (ContentCategory) -> Unit,
    items: List<MediaItem>,
    subscription: UserSubscription,
    onOpenSubscriptions: () -> Unit,
    onPlayItem: (MediaItem) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StreamHub") },
                actions = {
                    TextButton(onClick = onOpenSubscriptions) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (subscription.isActive) subscription.tier.titleAr else "الباقات"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ContentCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.titleAr) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val locked = item.isPremiumOnly && !subscription.isActive
                    Card(
                        onClick = { onPlayItem(item) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                                Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = if (locked) Icons.Default.Lock else Icons.Default.PlayArrow,
                                contentDescription = if (locked) "يتطلب اشتراكاً" else "تشغيل"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerScreen(
    item: MediaItem,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val exoPlayer = remember(item.streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            if (item.streamUrl.isNotBlank()) {
                setMediaItem(ExoMediaItem.fromUri(item.streamUrl))
                prepare()
                playWhenReady = true
            }
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.title) },
                actions = {
                    Button(onClick = onClose) {
                        Text("إغلاق")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
            Text(text = item.subtitle, style = MaterialTheme.typography.bodyMedium)
            if (item.streamUrl.isBlank()) {
                Text(
                    text = "لم يتم تحديد رابط البث لهذا العنصر بعد.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
