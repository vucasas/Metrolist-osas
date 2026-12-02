package com.metrolist.shared.library

import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.navigation.AlbumSeed
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Liste « À écouter plus tard » : albums, EPs et singles mis de côté (stockée dans les préférences). */
object ListenLaterStore {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(AlbumSeed.serializer())

    fun all(): List<AlbumSeed> {
        val raw = Settings.shared.listenLaterAlbums
        if (raw.isBlank()) return emptyList()
        return runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
    }

    fun contains(id: String): Boolean = all().any { it.id == id }

    fun add(seed: AlbumSeed) {
        val current = all()
        if (current.any { it.id == seed.id }) return
        save(listOf(seed) + current)
    }

    fun remove(id: String) = save(all().filterNot { it.id == id })

    private fun save(list: List<AlbumSeed>) {
        Settings.shared.listenLaterAlbums = json.encodeToString(serializer, list)
    }
}
