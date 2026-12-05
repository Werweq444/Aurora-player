package com.aurora.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aurora.player.data.FavoritesStore
import com.aurora.player.data.MusicRepository
import com.aurora.player.data.Track
import com.aurora.player.player.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuroraViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MusicRepository(app)
    val player = PlayerController(app)
    val favorites = FavoritesStore(app)

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    init {
        player.connect()
    }

    fun load() {
        viewModelScope.launch {
            val list = repo.loadTracks()
            player.setLibrary(list)
            _tracks.value = list
            _loaded.value = true
        }
    }

    override fun onCleared() {
        player.release()
    }
}
