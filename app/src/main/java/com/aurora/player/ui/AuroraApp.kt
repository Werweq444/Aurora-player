package com.aurora.player.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurora.player.AuroraViewModel
import com.aurora.player.ui.components.MiniPlayer
import com.aurora.player.ui.components.bouncyClick
import com.aurora.player.ui.components.rememberCoverColor
import com.aurora.player.ui.screens.HomeScreen
import com.aurora.player.ui.screens.NowPlayingScreen
import com.aurora.player.ui.screens.SearchScreen
import com.aurora.player.ui.screens.TracksScreen
import com.aurora.player.ui.theme.Bg
import kotlinx.coroutines.launch

@Composable
fun AuroraApp(vm: AuroraViewModel) {
    val tracks by vm.tracks.collectAsStateWithLifecycle()
    val player by vm.player.state.collectAsStateWithLifecycle()
    val favorites by vm.favorites.ids.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tint = rememberCoverColor(player.current)

    // 0 — плеер свёрнут (виден мини-плеер), 1 — раскрыт на весь экран
    val expand = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val openSpec = spring<Float>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)

    BackHandler(enabled = expand.value > 0.02f) {
        scope.launch { expand.animateTo(0f, openSpec) }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Bg)) {
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val navShiftPx = with(LocalDensity.current) { 240.dp.toPx() }

        // экраны с мягким переходом между вкладками
        Crossfade(targetState = tab, animationSpec = tween(280), label = "tabs") { page ->
            when (page) {
                0 -> HomeScreen(tracks, player, vm.player::play, vm.player::shuffleAll)
                1 -> TracksScreen(tracks, player, vm.player::play, vm.player::shuffleAll)
                else -> SearchScreen(tracks, player, vm.player::play)
            }
        }

        // мини-плеер + нижняя навигация; уезжают вниз, пока открыт большой плеер
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .graphicsLayer {
                    translationY = expand.value * navShiftPx
                    alpha = 1f - expand.value
                },
        ) {
            AnimatedVisibility(
                visible = player.current != null,
                enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                Column {
                    MiniPlayer(
                        state = player,
                        tint = tint,
                        liked = player.current?.mediaId in favorites,
                        onLike = { player.current?.let { vm.favorites.toggle(it.mediaId) } },
                        onTogglePlay = vm.player::togglePlay,
                        onClick = { scope.launch { expand.animateTo(1f, openSpec) } },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            BottomNav(selected = tab, onSelect = { tab = it })
        }

        // полноэкранный плеер: выезжает снизу, закрывается свайпом вниз
        if (expand.value > 0.001f && player.current != null) {
            NowPlayingScreen(
                state = player,
                tint = tint,
                liked = player.current?.mediaId in favorites,
                onCollapse = { scope.launch { expand.animateTo(0f, openSpec) } },
                onLike = { player.current?.let { vm.favorites.toggle(it.mediaId) } },
                onTogglePlay = vm.player::togglePlay,
                onNext = vm.player::next,
                onPrevious = vm.player::previous,
                onSeek = vm.player::seekTo,
                onShuffle = vm.player::toggleShuffle,
                onRepeat = vm.player::cycleRepeat,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = (1f - expand.value) * heightPx
                        alpha = (expand.value * 3f).coerceIn(0f, 1f)
                    }
                    .pointerInput(Unit) { detectTapGestures { } } // не пропускаем касания вниз
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            scope.launch {
                                expand.snapTo((expand.value - delta / heightPx).coerceIn(0f, 1f))
                            }
                        },
                        onDragStopped = { velocity ->
                            val close = velocity > 900f || (velocity > -900f && expand.value < 0.65f)
                            scope.launch { expand.animateTo(if (close) 0f else 1f, openSpec) }
                        },
                    ),
            )
        }
    }
}

@Composable
private fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val icons = listOf(Icons.Rounded.Home, Icons.Rounded.LibraryMusic, Icons.Rounded.Search)
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF1A1A1E))
            .padding(8.dp),
    ) {
        icons.forEachIndexed { index, icon ->
            val isSelected = index == selected
            val bg by animateColorAsState(
                if (isSelected) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                tween(250), label = "navBg",
            )
            val tint by animateColorAsState(
                if (isSelected) Color.White else Color(0xFF8E8E96),
                tween(250), label = "navTint",
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(bg)
                    .bouncyClick(0.9f) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
            }
        }
    }
}
