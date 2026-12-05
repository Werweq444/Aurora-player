package com.aurora.player.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MusicRepository(private val context: Context) {

    suspend fun loadTracks(): List<Track> = withContext(Dispatchers.IO) {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 30000"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val albumArtBase = Uri.parse("content://media/external/audio/albumart")

        val result = mutableListOf<Track>()
        context.contentResolver.query(collection, projection, selection, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val artist = c.getString(artistCol).orEmpty()
                result += Track(
                    id = id,
                    title = c.getString(titleCol).orEmpty().ifBlank { "Без названия" },
                    artist = if (artist == "<unknown>" || artist.isBlank()) "Неизвестный исполнитель" else artist,
                    album = c.getString(albumCol).orEmpty(),
                    durationMs = c.getLong(durCol),
                    uri = ContentUris.withAppendedId(collection, id),
                    artUri = ContentUris.withAppendedId(albumArtBase, c.getLong(albumIdCol)),
                    path = c.getString(dataCol),
                )
            }
        }
        result
    }

    companion object {
        private val animatedExt = listOf("gif", "webp")
        private val folderNames = listOf("cover", "folder", "animated", "front")

        /**
         * Анимированная обложка лежит рядом с треком:
         *  - «Название трека.gif» (или .webp) — для одного трека,
         *  - cover.gif / folder.webp — для всей папки.
         * Возвращает файл или null.
         */
        fun findAnimatedCover(track: Track): File? {
            val file = track.path?.let(::File) ?: return null
            val dir = file.parentFile ?: return null
            val base = file.nameWithoutExtension
            for (ext in animatedExt) {
                File(dir, "$base.$ext").takeIf { it.isFile }?.let { return it }
            }
            for (name in folderNames) for (ext in animatedExt) {
                File(dir, "$name.$ext").takeIf { it.isFile }?.let { return it }
            }
            return null
        }
    }
}
