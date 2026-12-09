package com.example.game.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Persistent high-resolution artwork storage backed by app-private filesDir/art_studio/.
 * Android equivalent of IndexedDB: avoids DataStore/SharedPreferences size caps, survives app
 * restarts without expiring content:// URI grants, and supports batch filename matching.
 */
object ArtStorageManager {

    private const val DIR_NAME = "art_studio"

    private fun artDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun sanitizeKey(key: String): String =
        key.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")

    fun getArtFile(context: Context, key: String): File =
        File(artDir(context), "${sanitizeKey(key)}.img")

    fun getSavedArtPath(context: Context, key: String): String? {
        val f = getArtFile(context, key)
        return if (f.exists() && f.length() > 0L) f.absolutePath else null
    }

    fun listSavedArtKeys(context: Context): Map<String, String> {
        val dir = artDir(context)
        val files = dir.listFiles() ?: return emptyMap()
        return files
            .filter { it.isFile && it.length() > 0L && it.name.endsWith(".img") }
            .associate { f ->
                val key = f.name.removeSuffix(".img")
                key to "${f.absolutePath}?t=${f.lastModified()}"
            }
    }

    suspend fun saveFromUri(context: Context, key: String, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dest = getArtFile(context, key)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            "${dest.absolutePath}?t=${dest.lastModified()}"
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveBytes(context: Context, key: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
        try {
            if (bytes.isEmpty()) return@withContext null
            val dest = getArtFile(context, key)
            dest.outputStream().use { output ->
                output.write(bytes)
            }
            "${dest.absolutePath}?t=${dest.lastModified()}"
        } catch (_: Exception) {
            null
        }
    }

    fun deleteArt(context: Context, key: String): Boolean {
        val f = getArtFile(context, key)
        return if (f.exists()) f.delete() else false
    }

    fun resolveDisplayName(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = c.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment ?: "image.png"
    }

    /**
     * Auto-matches a filename (e.g. "lilith.png", "hero_26.png", "ship_celestial_glory.png",
     * "断刃·蓝波.webp", "gear_weapon.jpg") to a canonical art storage key.
     */
    fun matchArtKeyFromFilename(filename: String): String? {
        val base = filename.substringBeforeLast('.').trim().lowercase()
        if (base.isBlank()) return null

        // 1. Lilith
        if (base.contains("lilith") || base.contains("莉莉丝") || base.contains("temptress") || base.contains("slaanesh")) {
            return "lilith"
        }

        // 2. Warships (ship_*) & Skins (skin_*)
        ShipsData.allShips.forEach { ship ->
            val idLow = ship.id.lowercase()
            if (base == idLow || base == "ship_$idLow" || base.contains(ship.shortName.lowercase())) {
                return ShipsData.artKeyForShip(ship.id)
            }
        }
        ShipsData.allSkins.forEach { skin ->
            val idLow = skin.id.lowercase()
            if (base == idLow || base == "skin_$idLow" || base.contains(skin.name.lowercase())) {
                return ShipsData.artKeyForSkin(skin.id)
            }
        }

        // 3. Equipment slots (gear_head .. gear_banner)
        val slotKeywords = mapOf(
            "gear_head" to listOf("gear_head", "head", "头部", "头盔"),
            "gear_chest" to listOf("gear_chest", "chest", "胸部", "胸甲"),
            "gear_hands" to listOf("gear_hands", "hands", "手部", "臂铠"),
            "gear_legs" to listOf("gear_legs", "legs", "腿部", "战靴"),
            "gear_cloak" to listOf("gear_cloak", "cloak", "披风", "斗篷"),
            "gear_weapon" to listOf("gear_weapon", "weapon", "武器", "神兵"),
            "gear_armor" to listOf("gear_armor", "armor", "防具", "护盾"),
            "gear_banner" to listOf("gear_banner", "banner", "旗帜", "战旗")
        )
        for ((key, tokens) in slotKeywords) {
            if (tokens.any { base == it || base.startsWith(it) }) return key
        }

        // 4. hero_1 .. hero_30 index match
        val indexMatch = Regex("hero[_\\-]?(\\d{1,2})").find(base)
        if (indexMatch != null) {
            val idx = indexMatch.groupValues[1].toIntOrNull()
            if (idx != null && idx in 1..HeroesData.allHeroes.size) {
                return "hero_${HeroesData.allHeroes[idx - 1].id}"
            }
        }

        // 5. Direct hero ID or Chinese name match
        HeroesData.allHeroes.forEach { hero ->
            val idLow = hero.id.lowercase()
            val nameLow = hero.name.lowercase()
            val shortName = hero.name.substringAfter("·").lowercase()
            if (base == idLow || base == "hero_$idLow" || base.contains(nameLow) ||
                (shortName.length >= 2 && base.contains(shortName))
            ) {
                return "hero_${hero.id}"
            }
        }

        return null
    }
}
