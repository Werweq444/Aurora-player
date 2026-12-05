package com.aurora.player.data

import android.net.Uri

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri,
    val artUri: Uri,
    /** Путь к файлу, нужен только чтобы искать рядом анимированную обложку. */
    val path: String?,
) {
    val mediaId: String get() = id.toString()
}
