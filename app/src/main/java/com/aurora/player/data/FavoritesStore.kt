package com.aurora.player.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Лайкнутые треки, хранятся локально в SharedPreferences. */
class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("aurora", Context.MODE_PRIVATE)
    private val _ids = MutableStateFlow(prefs.getStringSet("favs", emptySet()).orEmpty().toSet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(id: String) {
        val next = _ids.value.toMutableSet().also { if (!it.add(id)) it.remove(id) }
        _ids.value = next
        prefs.edit().putStringSet("favs", next).apply()
    }
}
