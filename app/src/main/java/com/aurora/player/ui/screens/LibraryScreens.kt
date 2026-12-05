package com.aurora.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.player.data.Track
import com.aurora.player.player.PlayerState
import com.aurora.player.ui.components.Cover
import com.aurora.player.ui.components.Equalizer
import com.aurora.player.ui.components.bouncyClick
import com.aurora.player.ui.theme.Accent
import com.aurora.player.ui.theme.TextSecondary
import com.aurora.player.ui.theme.formatTime
import com.aurora.player.ui.theme.glass
import java.util.Calendar

private val ListBottomPadding = 190.dp

@Composable
fun TrackRow(track: Track, current: Boolean, playing: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .bouncyClick(0.97f, onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(track, Modifier.size(52.dp), RoundedCornerShape(12.dp), animated = false)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                color = if (current) Accent else Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                track.artist,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (current) Equalizer(playing, Accent)
            else Text(formatTime(track.durationMs), color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun TracksScreen(
    tracks: List<Track>,
    state: PlayerState,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = ListBottomPadding),
    ) {
        item {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 18.dp)) {
                Text("Моя музыка", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${tracks.size} ${trackWord(tracks.size)}",
                    color = TextSecondary,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .bouncyClick(0.95f) { if (tracks.isNotEmpty()) onPlay(tracks, 0) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Слушать", color = Color.Black, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    }
                    Box(
                        Modifier
                            .size(56.dp)
                            .bouncyClick(0.88f) { onShuffle(tracks) }
                            .glass(CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Shuffle, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
        itemsIndexed(tracks, key = { _, t -> t.id }) { index, t ->
            TrackRow(t, state.current?.id == t.id, state.isPlaying) { onPlay(tracks, index) }
        }
    }
}

@Composable
fun HomeScreen(
    tracks: List<Track>,
    state: PlayerState,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
) {
    val forYou = remember(tracks) { tracks.shuffled().take(12) }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Что звучит этим утром?"
            in 12..17 -> "Что звучит этим днём?"
            in 18..22 -> "Что звучит этим вечером?"
            else -> "Что звучит этой ночью?"
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.verticalGradient(listOf(Accent.copy(alpha = 0.28f), Color.Transparent))
                )
        )
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(bottom = ListBottomPadding),
        ) {
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp)) {
                    Spacer(Modifier.height(90.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Моя волна", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                            Text(greeting, color = Color.White.copy(alpha = 0.75f), fontSize = 16.sp)
                        }
                        Box(
                            Modifier
                                .size(76.dp)
                                .bouncyClick(0.88f) { onShuffle(tracks) }
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, "Моя волна", tint = Color.Black, modifier = Modifier.size(42.dp))
                        }
                    }
                }
            }
            if (forYou.isNotEmpty()) {
                item {
                    Text(
                        "Для вас",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp, bottom = 12.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        itemsIndexed(forYou, key = { _, t -> t.id }) { index, t ->
                            Column(
                                Modifier
                                    .width(150.dp)
                                    .bouncyClick(0.94f) { onPlay(forYou, index) }
                            ) {
                                Cover(t, Modifier.size(150.dp), RoundedCornerShape(22.dp), animated = false)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    t.title,
                                    color = if (state.current?.id == t.id) Accent else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(t.artist, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        "Музыка не найдена. Добавь mp3-файлы в память телефона.",
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    tracks: List<Track>,
    state: PlayerState,
    onPlay: (List<Track>, Int) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Поиск по трекам и исполнителям", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = TextSecondary) },
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Accent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        )
        LazyColumn(contentPadding = PaddingValues(bottom = ListBottomPadding)) {
            itemsIndexed(results, key = { _, t -> t.id }) { index, t ->
                TrackRow(t, state.current?.id == t.id, state.isPlaying) { onPlay(results, index) }
            }
        }
    }
}

private fun trackWord(n: Int): String {
    val m100 = n % 100
    val m10 = n % 10
    return when {
        m100 in 11..14 -> "треков"
        m10 == 1 -> "трек"
        m10 in 2..4 -> "трека"
        else -> "треков"
    }
}
