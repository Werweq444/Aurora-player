package com.aurora.player.ui.components

import android.content.Context
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.aurora.player.data.MusicRepository
import com.aurora.player.data.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Общий загрузчик картинок: умеет анимированные GIF и WebP. */
private object Images {
    @Volatile
    private var loader: ImageLoader? = null

    fun get(context: Context): ImageLoader = loader ?: synchronized(this) {
        loader ?: ImageLoader.Builder(context.applicationContext)
            .components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
                else add(GifDecoder.Factory())
            }
            .build()
            .also { loader = it }
    }
}

@Composable
private fun rememberKenBurns(enabled: Boolean): State<Float> {
    if (!enabled) return remember { mutableStateOf(1f) }
    val transition = rememberInfiniteTransition(label = "kenburns")
    return transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Reverse),
        label = "kenburnsScale",
    )
}

/**
 * Обложка трека.
 *
 * Если рядом с файлом лежит «Название трека.gif/.webp» или cover.gif — показываем её анимированной.
 * Иначе берём встроенную обложку, а для крупного плеера ([kenBurns]) добавляем
 * медленный зум, чтобы картинка «жила».
 *
 * [animated] = false нужно в списках: там анимация только тратит батарею.
 */
@Composable
fun Cover(
    track: Track?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    animated: Boolean = true,
    kenBurns: Boolean = false,
) {
    val context = LocalContext.current
    val animatedFile = remember(track?.id, animated) {
        if (animated && track != null) MusicRepository.findAnimatedCover(track) else null
    }
    val scale by rememberKenBurns(kenBurns && animatedFile == null)

    Box(modifier.clip(shape).background(Color(0xFF222228))) {
        Icon(
            Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.size(28.dp).align(Alignment.Center),
        )
        if (track != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(animatedFile ?: track.artUri)
                    .crossfade(450)
                    .build(),
                imageLoader = Images.get(context),
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = scale; scaleY = scale },
            )
        }
    }
}

/** Доминирующий цвет обложки; плавно перетекает при смене трека. */
@Composable
fun rememberCoverColor(track: Track?): Color {
    val context = LocalContext.current
    var target by remember { mutableStateOf(Color(0xFF2A2430)) }

    LaunchedEffect(track?.id) {
        if (track == null) return@LaunchedEffect
        val request = ImageRequest.Builder(context)
            .data(track.artUri)
            .allowHardware(false)
            .size(128)
            .build()
        val result = context.imageLoader.execute(request) as? SuccessResult ?: return@LaunchedEffect
        val bitmap = runCatching { result.drawable.toBitmap() }.getOrNull() ?: return@LaunchedEffect
        val palette = withContext(Dispatchers.Default) { Palette.from(bitmap).generate() }
        val swatch = palette.darkVibrantSwatch ?: palette.vibrantSwatch ?: palette.dominantSwatch
        swatch?.let { target = Color(it.rgb) }
    }
    return animateColorAsState(target, tween(800), label = "coverColor").value
}
