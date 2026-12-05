package com.aurora.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.aurora.player.player.PlayerState
import com.aurora.player.ui.components.Cover
import com.aurora.player.ui.components.GlassIconButton
import com.aurora.player.ui.components.LikeButton
import com.aurora.player.ui.components.PlayPauseIcon
import com.aurora.player.ui.components.SeekBar
import com.aurora.player.ui.components.bouncyClick
import com.aurora.player.ui.theme.Accent
import com.aurora.player.ui.theme.Bg
import com.aurora.player.ui.theme.TextSecondary
import com.aurora.player.ui.theme.formatTime
import com.aurora.player.ui.theme.glass

@Composable
fun NowPlayingScreen(
    state: PlayerState,
    tint: Color,
    liked: Boolean,
    onCollapse: () -> Unit,
    onLike: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = state.current ?: return
    val top by animateColorAsState(lerp(Bg, tint, 0.7f), tween(800), label = "npTop")

    Box(modifier.background(Bg)) {
        // размытая обложка как фон + цветной градиент сверху
        Cover(
            track,
            Modifier.fillMaxSize().blur(70.dp).alpha(0.55f),
            shape = RectangleShape,
            animated = false,
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(top.copy(alpha = 0.85f), Bg.copy(alpha = 0.92f), Bg))
            )
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // верхняя панель
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlassIconButton(Icons.Rounded.KeyboardArrowDown, onCollapse)
                Box(
                    Modifier
                        .glass(RoundedCornerShape(22.dp))
                        .padding(horizontal = 18.dp, vertical = 11.dp)
                ) {
                    Text("Сейчас играет", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                GlassIconButton(Icons.Rounded.MoreVert, {})
            }

            Spacer(Modifier.weight(1f))

            // обложка: при паузе чуть «проваливается», при смене трека перелистывается
            val coverScale by animateFloatAsState(
                if (state.isPlaying) 1f else 0.88f,
                spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
                label = "coverScale",
            )
            AnimatedContent(
                targetState = track,
                transitionSpec = {
                    (fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.9f)) togetherWith
                        (fadeOut(tween(250)) + scaleOut(tween(250), targetScale = 0.95f))
                },
                label = "coverSwap",
                modifier = Modifier.fillMaxWidth(),
            ) { t ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Cover(
                        t,
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .graphicsLayer { scaleX = coverScale; scaleY = coverScale }
                            .shadow(24.dp, RoundedCornerShape(32.dp), ambientColor = tint, spotColor = tint),
                        shape = RoundedCornerShape(32.dp),
                        animated = true,
                        kenBurns = state.isPlaying,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // название и исполнитель
            AnimatedContent(
                targetState = track,
                transitionSpec = {
                    (slideInVertically(tween(350)) { it / 3 } + fadeIn(tween(350))) togetherWith
                        (slideOutVertically(tween(250)) { -it / 3 } + fadeOut(tween(200)))
                },
                label = "npTitle",
            ) { t ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        t.title,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        t.artist,
                        color = TextSecondary,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // перемотка + время + «Далее»
            SeekBar(state.progress, onSeek)
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatTime(state.positionMs), color = TextSecondary, fontSize = 12.sp)
                val next = state.next
                if (next != null) {
                    Row(
                        Modifier
                            .weight(1f, fill = false)
                            .padding(horizontal = 12.dp)
                            .glass(RoundedCornerShape(18.dp))
                            .bouncyClick(0.95f, onNext)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Cover(next, Modifier.size(24.dp), RoundedCornerShape(6.dp), animated = false)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "Далее: ${next.title}",
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                }
                Text(formatTime(state.durationMs), color = TextSecondary, fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))

            // панель управления
            Row(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(36.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val repeatOn = state.repeatMode != Player.REPEAT_MODE_OFF
                Box(Modifier.bouncyClick(0.8f, onRepeat)) {
                    Icon(
                        if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Повтор",
                        tint = if (repeatOn) Accent else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(26.dp),
                    )
                }
                Box(Modifier.bouncyClick(0.8f, onPrevious)) {
                    Icon(Icons.Rounded.SkipPrevious, "Назад", tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Box(
                    Modifier
                        .size(68.dp)
                        .bouncyClick(0.9f, onTogglePlay)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    PlayPauseIcon(state.isPlaying, Color.Black, 38.dp)
                }
                Box(Modifier.bouncyClick(0.8f, onNext)) {
                    Icon(Icons.Rounded.SkipNext, "Вперёд", tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Box(Modifier.bouncyClick(0.8f, onShuffle)) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Перемешать",
                        tint = if (state.shuffle) Accent else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.glass(RoundedCornerShape(26.dp)).padding(horizontal = 18.dp, vertical = 12.dp)) {
                    LikeButton(liked, onLike, size = 24.dp)
                }
            }
        }
    }
}
