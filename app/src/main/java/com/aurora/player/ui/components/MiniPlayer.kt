package com.aurora.player.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.player.player.PlayerState
import com.aurora.player.ui.theme.TextSecondary

/** Плавающая «таблетка» мини-плеера над нижней навигацией. */
@Composable
fun MiniPlayer(
    state: PlayerState,
    tint: Color,
    liked: Boolean,
    onLike: () -> Unit,
    onTogglePlay: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = state.current ?: return
    val bg by animateColorAsState(lerp(Color(0xFF141417), tint, 0.5f), tween(700), label = "miniBg")
    val shape = RoundedCornerShape(36.dp)

    Row(
        modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .drawBehind {
                // тонкая линия прогресса по нижнему краю
                val h = 3.dp.toPx()
                drawRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(0f, size.height - h),
                    size = Size(size.width * state.progress, h),
                )
            }
            .bouncyClick(0.97f, onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(track, Modifier.size(48.dp), CircleShape, animated = false)
        Spacer(Modifier.width(12.dp))
        AnimatedContent(
            targetState = track,
            transitionSpec = {
                (slideInVertically(tween(300)) { it / 2 } + fadeIn(tween(300))) togetherWith
                    (slideOutVertically(tween(250)) { -it / 2 } + fadeOut(tween(200)))
            },
            modifier = Modifier.weight(1f),
            label = "miniTitle",
        ) { t ->
            Column {
                Text(
                    t.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    t.artist,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 8.dp, end = 6.dp),
        ) {
            LikeButton(liked, onLike, size = 24.dp)
            Row(Modifier.bouncyClick(0.85f, onTogglePlay)) {
                PlayPauseIcon(state.isPlaying, Color.White, 32.dp)
            }
        }
    }
}
