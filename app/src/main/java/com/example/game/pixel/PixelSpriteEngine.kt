package com.example.game.pixel

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * True Pixel-Matrix Sprite Engine.
 * Builds crisp ARGB_8888 bitmaps from character-grid pixel matrices and draws them
 * using FilterQuality.None (equivalent to HTML5 imageSmoothingEnabled = false).
 */
object PixelSpriteEngine {

    private val spriteCache = mutableMapOf<String, ImageBitmap>()

    fun buildSprite(key: String, rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
        spriteCache[key]?.let { return it }
        val h = rows.size
        val w = rows.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until row.length) {
                val ch = row[x]
                val col = palette[ch] ?: AndroidColor.TRANSPARENT
                bmp.setPixel(x, y, col)
            }
        }
        val img = bmp.asImageBitmap()
        spriteCache[key] = img
        return img
    }

    fun DrawScope.drawPixelSprite(
        sprite: ImageBitmap,
        centerX: Float,
        centerY: Float,
        pixelScale: Float,
        flipHorizontal: Boolean = false,
        alpha: Float = 1f,
        tintFlashWhite: Boolean = false
    ) {
        val dstW = (sprite.width * pixelScale).toInt().coerceAtLeast(1)
        val dstH = (sprite.height * pixelScale).toInt().coerceAtLeast(1)
        val left = (centerX - dstW / 2f).toInt()
        val top = (centerY - dstH / 2f).toInt()

        val colorFilter = if (tintFlashWhite) {
            androidx.compose.ui.graphics.ColorFilter.tint(
                androidx.compose.ui.graphics.Color.White,
                androidx.compose.ui.graphics.BlendMode.SrcAtop
            )
        } else null

        if (flipHorizontal) {
            drawContext.canvas.save()
            drawContext.canvas.scale(-1f, 1f)
            drawImage(
                image = sprite,
                dstOffset = IntOffset(-(left + dstW), top),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.None
            )
            drawContext.canvas.restore()
        } else {
            drawImage(
                image = sprite,
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.None
            )
        }
    }

    // --- Flagship Sprites (24x16) ---

    fun getFlagshipSprite(goldenSkin: Boolean): ImageBitmap {
        val key = if (goldenSkin) "flagship_gold" else "flagship_rust"
        val palette = if (goldenSkin) {
            mapOf(
                'O' to AndroidColor.parseColor("#181512"),
                'H' to AndroidColor.parseColor("#C8A258"),
                'L' to AndroidColor.parseColor("#F5DF98"),
                'D' to AndroidColor.parseColor("#735622"),
                'R' to AndroidColor.parseColor("#C92431"),
                'G' to AndroidColor.parseColor("#38FF7A"),
                'E' to AndroidColor.parseColor("#66E3FF"),
                'W' to AndroidColor.parseColor("#FFF8DC")
            )
        } else {
            mapOf(
                'O' to AndroidColor.parseColor("#0B0D11"),
                'H' to AndroidColor.parseColor("#4B5363"),
                'L' to AndroidColor.parseColor("#7C8699"),
                'D' to AndroidColor.parseColor("#2B313D"),
                'R' to AndroidColor.parseColor("#8C1D24"),
                'G' to AndroidColor.parseColor("#38FF7A"),
                'E' to AndroidColor.parseColor("#FF7A2F"),
                'W' to AndroidColor.parseColor("#C8A258")
            )
        }
        val rows = listOf(
            "...........OO...........",
            "..........OLLO..........",
            ".........OLWWLO.........",
            "........OOHHHOO.........",
            ".......OOHRRHHOO........",
            "......OOHHGGHHOO........",
            ".....ODHHHHHHHDO........",
            "...OODHHLLWWLLHHDOO.....",
            "..OLHHHHHHHHHHHHHHLO....",
            ".OOHHRHHHHHHHHHHRHHOO...",
            "OODDDHHHHWWWWWHHHHDDDO..",
            "O..ODHHHHHHHHHHHHDO..O..",
            "...ODDDHHHRRHHHDDDO.....",
            "....OODDDHHHHDDDOO......",
            ".....OOEEO..OEEOO.......",
            "......OEE....EEO........"
        )
        return buildSprite(key, rows, palette)
    }

    // --- Void Salvage Debris Sprites (12x12) ---

    fun getDebrisSprite(kind: Int): ImageBitmap {
        return when (kind) {
            0 -> buildSprite(
                "debris_scrap",
                listOf(
                    "....OOOO....",
                    "..OOHLLHOO..",
                    ".OHHDDDDHHO.",
                    "OHLDDHHDDLHO",
                    "OHDHHOOHHDHO",
                    "ODHHDRRDHHDO",
                    "ODHDDDDDDHDO",
                    ".OHHLLHHHHO.",
                    "..OODDHDOO..",
                    "....OOOO...."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#11141A"),
                    'H' to AndroidColor.parseColor("#6C7485"),
                    'L' to AndroidColor.parseColor("#9DA6B8"),
                    'D' to AndroidColor.parseColor("#3B424F"),
                    'R' to AndroidColor.parseColor("#A65432")
                )
            )
            1 -> buildSprite(
                "debris_ceramite",
                listOf(
                    "...OOOOOO...",
                    "..OLLBBLLO..",
                    ".OLBBBBBBBO.",
                    "OLBBWWWWBBLO",
                    "OBBWWBBWWBBO",
                    "OBBDDDDDDBBO",
                    ".OBDDGGDDBO.",
                    "..OBBBBBBO..",
                    "...OOOOOO..."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#12151C"),
                    'B' to AndroidColor.parseColor("#5C7EA3"),
                    'L' to AndroidColor.parseColor("#9BC5F0"),
                    'W' to AndroidColor.parseColor("#E3F2FF"),
                    'D' to AndroidColor.parseColor("#2E4259"),
                    'G' to AndroidColor.parseColor("#C8A258")
                )
            )
            2 -> buildSprite(
                "debris_fuel",
                listOf(
                    "...OOOOOO...",
                    "..OOGGGGOO..",
                    "..OORRRROO..",
                    ".OORFFFFROO.",
                    ".OORFYYFROO.",
                    ".OORFYYFROO.",
                    ".OORFFFFROO.",
                    "..OORRRROO..",
                    "..OOGGGGOO..",
                    "...OOOOOO..."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#141214"),
                    'G' to AndroidColor.parseColor("#8B93A3"),
                    'R' to AndroidColor.parseColor("#9E251F"),
                    'F' to AndroidColor.parseColor("#FF6B2B"),
                    'Y' to AndroidColor.parseColor("#FFD25A")
                )
            )
            else -> buildSprite(
                "debris_relic",
                listOf(
                    "..OOOOOOOO..",
                    ".OGGGGGGGGO.",
                    "OGGLLLLLLGGO",
                    "OGDDWWWWDDGO",
                    "OGDWCCCCWDGO",
                    "OGDWCCCCWDGO",
                    "OGDDWWWWDDGO",
                    "OGGDDDDDDGGO",
                    ".OGGGGGGGGO.",
                    "..OOOOOOOO.."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#14100C"),
                    'G' to AndroidColor.parseColor("#C8A258"),
                    'L' to AndroidColor.parseColor("#FFF0A6"),
                    'D' to AndroidColor.parseColor("#5E431A"),
                    'W' to AndroidColor.parseColor("#8C1D24"),
                    'C' to AndroidColor.parseColor("#38FF7A")
                )
            )
        }
    }

    // --- 6 Hero Battle Pixel Sprites (16x16) ---

    fun getHeroBattleSprite(heroId: String): ImageBitmap {
        val basePalette = when (heroId) {
            "tielong" -> mapOf(
                'O' to AndroidColor.parseColor("#0D0F14"),
                'A' to AndroidColor.parseColor("#2A303D"),
                'G' to AndroidColor.parseColor("#E0B85A"),
                'C' to AndroidColor.parseColor("#A81D26"),
                'E' to AndroidColor.parseColor("#FFE87A"),
                'W' to AndroidColor.parseColor("#FFD54F"),
                'S' to AndroidColor.parseColor("#D9B293")
            )
            "lanbo" -> mapOf(
                'O' to AndroidColor.parseColor("#0D0F14"),
                'A' to AndroidColor.parseColor("#1E222B"),
                'G' to AndroidColor.parseColor("#C8A258"),
                'C' to AndroidColor.parseColor("#2E1418"),
                'E' to AndroidColor.parseColor("#FF2E3D"),
                'W' to AndroidColor.parseColor("#FF6A2B"),
                'S' to AndroidColor.parseColor("#CCA489")
            )
            "gore" -> mapOf(
                'O' to AndroidColor.parseColor("#0D0F14"),
                'A' to AndroidColor.parseColor("#3B3F4A"),
                'G' to AndroidColor.parseColor("#B58E46"),
                'C' to AndroidColor.parseColor("#8C1D24"),
                'E' to AndroidColor.parseColor("#FF3333"),
                'W' to AndroidColor.parseColor("#CBD5E1"),
                'S' to AndroidColor.parseColor("#6E7787")
            )
            "vera" -> mapOf(
                'O' to AndroidColor.parseColor("#120D10"),
                'A' to AndroidColor.parseColor("#6E141C"),
                'G' to AndroidColor.parseColor("#EBD08A"),
                'C' to AndroidColor.parseColor("#A61C28"),
                'E' to AndroidColor.parseColor("#FFF4C2"),
                'W' to AndroidColor.parseColor("#FF9933"),
                'S' to AndroidColor.parseColor("#F0CEB6")
            )
            "omega" -> mapOf(
                'O' to AndroidColor.parseColor("#0A100D"),
                'A' to AndroidColor.parseColor("#7D1A21"),
                'G' to AndroidColor.parseColor("#B89852"),
                'C' to AndroidColor.parseColor("#4A1015"),
                'E' to AndroidColor.parseColor("#38FF7A"),
                'W' to AndroidColor.parseColor("#38FF7A"),
                'S' to AndroidColor.parseColor("#6B7280")
            )
            else -> mapOf( // cassius
                'O' to AndroidColor.parseColor("#0D111A"),
                'A' to AndroidColor.parseColor("#2A3347"),
                'G' to AndroidColor.parseColor("#F2D27E"),
                'C' to AndroidColor.parseColor("#9C1826"),
                'E' to AndroidColor.parseColor("#66E3FF"),
                'W' to AndroidColor.parseColor("#8AF0FF"),
                'S' to AndroidColor.parseColor("#D6C7B2")
            )
        }

        val rows = when (heroId) {
            "gore" -> listOf(
                "....OO.OO.......",
                "...OAAOAAO......",
                "...OAEAEAO...WW.",
                "..OGAAAAAG..WWO.",
                ".OAGGGGGGAO.WWO.",
                ".OACAAAAACOOWO..",
                ".OACAGAGACOWO...",
                "..OAAAAAAAWO....",
                "..OAGGGGGAO.....",
                "..OACAAACAO.....",
                "..OAAOOAAO......",
                "..OAA..AAO......",
                "..OGG..GGO......",
                "..OOO..OOO......"
            )
            "lanbo" -> listOf(
                "............WW..",
                "....OOOO...WWW..",
                "...OSSSSO..WWO..",
                "...OSEESO.WWO...",
                "..OGAAAAGWWO....",
                ".OCAGGGGGAO.....",
                ".OCAAAAAAO......",
                ".OCAGAAAGO......",
                "..OAAAAAAO......",
                "..OAAOOAAO......",
                "..OAA..AAO......",
                "..OGG..GGO......",
                "..OOO..OOO......"
            )
            "vera" -> listOf(
                "....GGGG........",
                "...OSSSSO...WW..",
                "...OSEESO..WEW..",
                "..OAAAAAAO..WG..",
                ".OCAGGGGACO.OG..",
                ".OCAACAAACO.OG..",
                ".OCAAAAAAAO.OG..",
                "..OCAAAAACO.OG..",
                "..OCAGGAGCO.....",
                "..OAAOOAAO......",
                "..OAA..AAO......",
                "..OOO..OOO......"
            )
            "omega" -> listOf(
                "..G.OOOO.G......",
                ".GOOAAAAOOG..WW.",
                "..OAEEEEAO..WEW.",
                "..OAAAAAAO..OG..",
                ".OCAGGGGACOOG...",
                ".OCAEEAAACO.....",
                ".OCAAAAAAAO.....",
                "..OAGGGGGAO.....",
                "..OAAOOAAO......",
                "..OGG..GGO......",
                "..OOO..OOO......"
            )
            "cassius" -> listOf(
                "...G.GG.G.......",
                "..GOOAAOOG...W..",
                "...OAEAEAO..WWW.",
                ".OCAGGGGACO.WWW.",
                ".OCAGGGGGCO.WG..",
                ".OCAAAAAAACOOG..",
                ".OCAGGGGACO.....",
                "..OAAAAAAAO.....",
                "..OAGGGGGAO.....",
                "..OAAOOAAO......",
                "..OGG..GGO......",
                "..OOO..OOO......"
            )
            else -> listOf( // tielong
                "....GGGG....WWW.",
                "...OSSSSO..WWGW.",
                "...OSEESO..WWGW.",
                "..OGAAAAGO..OG..",
                ".OCAGGGGACO.OG..",
                ".OCAAWWAAAOOG...",
                ".OCAAAAAAAO.....",
                "..OAGGGGGAO.....",
                "..OAAOOAAO......",
                "..OAA..AAO......",
                "..OGG..GGO......",
                "..OOO..OOO......"
            )
        }
        return buildSprite("hero_$heroId", rows, basePalette)
    }

    // --- 3 Enemy Faction Pixel Sprites (14x13) ---

    fun getEnemySprite(kind: Int): ImageBitmap {
        return when (kind) {
            0 -> buildSprite( // 绿皮废铁帮
                "enemy_ork",
                listOf(
                    "....OOOO......",
                    "...OGGGGO..MM.",
                    "..OGEGEGO.MMM.",
                    "..OGGWWGO.MM..",
                    ".OOMGGGGMOO...",
                    ".OMMRRRRMMO...",
                    "..OMMMMMMO....",
                    "..OGG..GGO....",
                    "..OMM..MMO....",
                    "..OOO..OOO...."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#0E120C"),
                    'G' to AndroidColor.parseColor("#54A832"),
                    'E' to AndroidColor.parseColor("#FF3333"),
                    'W' to AndroidColor.parseColor("#F5F0D8"),
                    'M' to AndroidColor.parseColor("#5E5650"),
                    'R' to AndroidColor.parseColor("#9C3A22")
                )
            )
            1 -> buildSprite( // 噬星蝗潮
                "enemy_swarm",
                listOf(
                    "..PP....PP....",
                    ".PPPP..PPPP...",
                    "..OOBBBBOO....",
                    ".OBBEBBEEBO...",
                    "OOBBBBBBBBOO..",
                    ".OOBPPPPBOO...",
                    "..OBB..BBO....",
                    ".OBB....BBO...",
                    ".OO......OO..."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#130B1A"),
                    'B' to AndroidColor.parseColor("#7D3AC1"),
                    'P' to AndroidColor.parseColor("#D966FF"),
                    'E' to AndroidColor.parseColor("#38FF7A")
                )
            )
            else -> buildSprite( // 裂隙畸变体 Boss
                "enemy_rift",
                listOf(
                    ".RR..OO..RR...",
                    "..RRODDORR....",
                    "..ODEGGEDO....",
                    ".ODDDDDDDDO...",
                    "ODDRRWWWRRDO..",
                    "ODDDDDDDDDDO..",
                    ".ODDRRRRDOO...",
                    "..ODD..DDO....",
                    ".ODD....DDO...",
                    ".OOO....OOO..."
                ),
                mapOf(
                    'O' to AndroidColor.parseColor("#0D0712"),
                    'D' to AndroidColor.parseColor("#3B1B4A"),
                    'R' to AndroidColor.parseColor("#FF2E4D"),
                    'G' to AndroidColor.parseColor("#38FF7A"),
                    'W' to AndroidColor.parseColor("#FFD25A")
                )
            )
        }
    }
}
