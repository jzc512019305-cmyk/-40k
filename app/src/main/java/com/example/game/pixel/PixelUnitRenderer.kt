package com.example.game.pixel

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.model.PixelBodyTemplate
import com.example.game.model.PixelUnitConfig
import com.example.game.model.PixelWeaponType
import com.example.game.model.PlanetConfig
import kotlin.math.sin

/**
 * Modular Pixel-Assembly Renderer for all 60 units (30 heroes + 30 enemies) and 8 planets.
 * Renders crisp ARGB_8888 pixel matrices with FilterQuality.None (imageSmoothingEnabled = false).
 */
object PixelUnitRenderer {

    private val unitCache = mutableMapOf<String, ImageBitmap>()
    private val planetCache = mutableMapOf<String, ImageBitmap>()

    private fun parseHex(hex: String, fallback: Int = AndroidColor.GRAY): Int {
        return try {
            AndroidColor.parseColor(hex)
        } catch (_: Exception) {
            fallback
        }
    }

    private fun darken(color: Int, factor: Float = 0.6f): Int {
        val r = (AndroidColor.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (AndroidColor.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (AndroidColor.blue(color) * factor).toInt().coerceIn(0, 255)
        return AndroidColor.argb(255, r, g, b)
    }

    private fun bodyMatrix(body: PixelBodyTemplate, frame: Int): List<String> {
        val step = frame % 2
        return when (body) {
            PixelBodyTemplate.HUMAN -> if (step == 0) listOf(
                ".....OOOO.......",
                "....OSSSSO......",
                "....OSEESO......",
                "...OPPPPPP......",
                "..OPTTTTTPO.....",
                "..OPPPPPPP......",
                "...OPPPPP.......",
                "...OPTTPO.......",
                "...OD..DO.......",
                "...OD..DO.......",
                "...OO..OO......."
            ) else listOf(
                ".....OOOO.......",
                "....OSSSSO......",
                "....OSEESO......",
                "...OPPPPPP......",
                "..OPTTTTTPO.....",
                "..OPPPPPPP......",
                "...OPPPPP.......",
                "...OPTTPO.......",
                "..OD....DO......",
                "..OO....OO......",
                "................"
            )

            PixelBodyTemplate.ARMORED -> if (step == 0) listOf(
                "....OOOOOO......",
                "...OPPPPPPO.....",
                "...OPEEEEPO.....",
                ".OTTPPPPPPTTO...",
                "OTPPTTTTTTPPTO..",
                "OTPPPPPPPPPPTO..",
                ".ODPPTTTTPPDO...",
                "..OPPPPPPPPO....",
                "..OPPP..PPPO....",
                "..ODDD..DDDO....",
                "..OTTT..TTTO....",
                "..OOOO..OOOO...."
            ) else listOf(
                "....OOOOOO......",
                "...OPPPPPPO.....",
                "...OPEEEEPO.....",
                ".OTTPPPPPPTTO...",
                "OTPPTTTTTTPPTO..",
                "OTPPPPPPPPPPTO..",
                ".ODPPTTTTPPDO...",
                "..OPPPPPPPPO....",
                ".OPPP....PPPO...",
                ".ODDD....DDDO...",
                ".OTTT....TTTO...",
                ".OOOO....OOOO..."
            )

            PixelBodyTemplate.DAEMON_SMALL -> if (step == 0) listOf(
                "..TT....TT......",
                "...TO..OT.......",
                "...OPPPPO.......",
                "...OPEEPO.......",
                "..OPDDDDPO......",
                ".OPPPTTPPPO.....",
                "..ODPPPPDO......",
                "...OPPPPO.......",
                "..ODP..PDO......",
                "..OO....OO......",
                "................"
            ) else listOf(
                "..TT....TT......",
                "...TO..OT.......",
                "...OPPPPO.......",
                "...OPEEPO.......",
                "..OPDDDDPO......",
                ".OPPPTTPPPO.....",
                "..ODPPPPDO......",
                "...OPPPPO.......",
                ".ODP....PDO.....",
                ".OO......OO.....",
                "................"
            )

            PixelBodyTemplate.ORK -> if (step == 0) listOf(
                "...OOOOOO.......",
                "..OPPPPPPO......",
                "..OPEPPPEO......",
                "..OPWPPWPO......",
                ".ODDDDDDDDO.....",
                "ODDDTTTTDDDO....",
                "ODDPPPPPPDDO....",
                ".ODDDDDDDDO.....",
                "..OPP..PPO......",
                "..ODD..DDO......",
                "..OOO..OOO......"
            ) else listOf(
                "...OOOOOO.......",
                "..OPPPPPPO......",
                "..OPEPPPEO......",
                "..OPWPPWPO......",
                ".ODDDDDDDDO.....",
                "ODDDTTTTDDDO....",
                "ODDPPPPPPDDO....",
                ".ODDDDDDDDO.....",
                ".OPP....PPO.....",
                ".ODD....DDO.....",
                ".OOO....OOO....."
            )

            PixelBodyTemplate.BUG -> if (step == 0) listOf(
                ".TT......TT.....",
                "..TTOOOOTT......",
                "..OPPPPPPO......",
                ".OPPEPPPEPO.....",
                "OOPPPPPPPPOO....",
                ".ODPPTTPPDO.....",
                "OD.ODPPDO.DO....",
                "O..OD..DO..O....",
                "...O....O.......",
                "................"
            ) else listOf(
                "..TT....TT......",
                "..TTOOOOTT......",
                "..OPPPPPPO......",
                ".OPPEPPPEPO.....",
                "OOPPPPPPPPOO....",
                ".ODPPTTPPDO.....",
                ".ODODPPDODO.....",
                "..O.O..O.O......",
                "..O......O......",
                "................"
            )

            PixelBodyTemplate.BOSS_GIANT -> listOf(
                "......TT....TT..........",
                ".......TOOOOT...........",
                "......OPPPPPPO..........",
                ".....OPPEEEEPPO.........",
                "...OTTTPPPPPPTTTO.......",
                "..OTPPPTTTTTTPPPTO......",
                ".OTPPPPPPPPPPPPPPTO.....",
                ".ODPPPPTTTTTTPPPPDO.....",
                "..ODPPPPPTTPPPPPDO......",
                "..OPPPPPPPPPPPPPPO......",
                "...OPPPPPPPPPPPPO.......",
                "...ODDDPPPPPPDDDO.......",
                "...OPPPP....PPPPO.......",
                "..OPPPP......PPPPO......",
                "..OTTTT......TTTTO......",
                "..OOOOO......OOOOO......"
            )
        }
    }

    private fun getOrBuildUnitBitmap(config: PixelUnitConfig, frame: Int): ImageBitmap {
        val fIdx = frame % 2
        val key = "${config.id}_$fIdx"
        unitCache[key]?.let { return it }

        val isGiant = config.body == PixelBodyTemplate.BOSS_GIANT
        val width = if (isGiant) 24 else 18
        val height = if (isGiant) 22 else 16
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        val outline = AndroidColor.parseColor("#0B0D12")
        val primary = parseHex(config.primaryHex)
        val secondary = parseHex(config.secondaryHex)
        val trim = parseHex(config.trimHex)
        val glow = parseHex(config.glowHex)
        val weaponCol = parseHex(config.weaponHex)
        val skin = AndroidColor.parseColor("#D8B89C")
        val ivory = AndroidColor.parseColor("#F5F0D8")

        fun setPx(x: Int, y: Int, col: Int) {
            if (x in 0 until width && y in 0 until height) bmp.setPixel(x, y, col)
        }

        // 1. Optional Wings behind body (Boss Daemons / Seraphina / Valdor / Cassius)
        if (config.hasWings) {
            val wingY = if (isGiant) 2 else 1
            for (i in 0 until (if (isGiant) 6 else 4)) {
                setPx(i, wingY + i, trim)
                setPx(i + 1, wingY + i, secondary)
                setPx(i, wingY + i + 1, outline)
                if (isGiant) {
                    setPx(width - 2 - i, wingY + i, trim)
                    setPx(width - 3 - i, wingY + i, secondary)
                }
            }
        }

        // 2. Optional Heavy Shoulder Cannon
        if (config.hasHeavyCannon) {
            val cy = if (isGiant) 3 else 2
            for (x in (width - 7) until (width - 1)) {
                setPx(x, cy, outline)
                setPx(x, cy + 1, trim)
                setPx(x, cy + 2, outline)
            }
            setPx(width - 1, cy + 1, glow)
        }

        // 3. Body template pixels
        val mat = bodyMatrix(config.body, fIdx)
        val offsetY = if (isGiant) 3 else 2
        val offsetX = if (isGiant) 0 else 1
        for (y in mat.indices) {
            val row = mat[y]
            for (x in row.indices) {
                val ch = row[x]
                val col = when (ch) {
                    'O' -> outline
                    'P' -> primary
                    'D' -> secondary
                    'T' -> trim
                    'E' -> glow
                    'S' -> skin
                    'W' -> ivory
                    else -> continue
                }
                setPx(x + offsetX, y + offsetY, col)
            }
        }

        // 4. Modular Weapon Overlay on Right Hand side
        val wx = if (isGiant) 17 else 12
        val wy = if (isGiant) 9 else 6
        when (config.weapon) {
            PixelWeaponType.CHAINSWORD -> {
                for (i in 0..5) {
                    setPx(wx + i / 2, wy - i, weaponCol)
                    setPx(wx + i / 2 + 1, wy - i, if (i % 2 == 0) trim else outline)
                }
                setPx(wx, wy + 1, trim)
            }
            PixelWeaponType.GREAT_AXE -> {
                for (i in -1..6) setPx(wx + 1, wy - i + 1, trim)
                for (dy in 0..3) for (dx in 0..2) setPx(wx + 2 + dx, wy - 4 + dy, weaponCol)
                setPx(wx + 4, wy - 3, glow)
            }
            PixelWeaponType.THUNDER_HAMMER -> {
                for (i in 0..5) setPx(wx + 1, wy - i + 1, trim)
                for (dy in 0..2) for (dx in -1..3) setPx(wx + 1 + dx, wy - 5 + dy, weaponCol)
                setPx(wx + 2, wy - 4, glow)
            }
            PixelWeaponType.BOLTER -> {
                for (dx in 0..4) {
                    setPx(wx + dx, wy, outline)
                    setPx(wx + dx, wy + 1, weaponCol)
                }
                setPx(wx + 4, wy + 1, glow)
                setPx(wx + 1, wy + 2, trim)
            }
            PixelWeaponType.FLAMER -> {
                for (dx in 0..4) {
                    setPx(wx + dx, wy, trim)
                    setPx(wx + dx, wy + 1, weaponCol)
                }
                setPx(wx + 5, wy, glow)
                setPx(wx + 5, wy + 1, glow)
            }
            PixelWeaponType.LASER_CANNON -> {
                for (dx in 0..5) {
                    setPx(wx + dx, wy, outline)
                    setPx(wx + dx, wy + 1, weaponCol)
                    setPx(wx + dx, wy + 2, outline)
                }
                setPx(wx + 5, wy + 1, glow)
            }
            PixelWeaponType.STAFF -> {
                for (dy in -4..4) setPx(wx + 2, wy + dy, trim)
                setPx(wx + 2, wy - 5, glow)
                setPx(wx + 1, wy - 4, glow)
                setPx(wx + 3, wy - 4, glow)
            }
            PixelWeaponType.HOOK_CHAIN -> {
                for (dy in -3..2) setPx(wx + 1, wy + dy, weaponCol)
                setPx(wx + 2, wy - 3, trim)
                setPx(wx + 3, wy - 2, glow)
                setPx(wx + 3, wy - 4, glow)
            }
            PixelWeaponType.SCYTHE -> {
                for (dy in -4..4) setPx(wx + 1, wy + dy, trim)
                for (dx in 1..4) setPx(wx + 1 + dx, wy - 4 + dx / 2, weaponCol)
                setPx(wx + 4, wy - 3, glow)
            }
            PixelWeaponType.SHIELD_BLADE -> {
                for (dy in -2..3) for (dx in 0..2) {
                    setPx(wx + dx, wy + dy, if (dx == 1) trim else weaponCol)
                }
                setPx(wx + 1, wy, glow)
            }
            PixelWeaponType.CLAWS -> {
                setPx(wx + 1, wy - 1, weaponCol)
                setPx(wx + 2, wy - 2, glow)
                setPx(wx + 2, wy, weaponCol)
                setPx(wx + 3, wy + 1, glow)
            }
        }

        val img = bmp.asImageBitmap()
        unitCache[key] = img
        return img
    }

    /**
     * Core modular pixel renderer: draws any hero or enemy with optional attack lunge,
     * hit-flash white, and pulsing Boss pixel aura.
     */
    fun DrawScope.drawPixelUnit(
        config: PixelUnitConfig,
        centerX: Float,
        centerY: Float,
        pixelScale: Float,
        frame: Int,
        flipHorizontal: Boolean = false,
        lungeOffsetPx: Float = 0f,
        hitFlashWhite: Boolean = false,
        animPhaseSec: Float = 0f
    ) {
        val sprite = getOrBuildUnitBitmap(config, frame)
        val drawX = centerX + lungeOffsetPx
        val effectiveScale = if (config.body == PixelBodyTemplate.BOSS_GIANT) pixelScale * 1.12f else pixelScale
        val dstW = (sprite.width * effectiveScale).toInt().coerceAtLeast(1)
        val dstH = (sprite.height * effectiveScale).toInt().coerceAtLeast(1)

        // Boss / Gold / Red exclusive pulsing pixel aura
        if (config.hasBossAura) {
            val auraColor = Color(parseHex(config.glowHex))
            val pulse = 0.22f + 0.14f * sin(animPhaseSec * 6f)
            val rad = dstW * 0.56f
            drawCircle(
                color = auraColor.copy(alpha = pulse),
                radius = rad,
                center = Offset(drawX, centerY)
            )
            drawCircle(
                color = auraColor.copy(alpha = 0.65f),
                radius = rad * 0.86f,
                center = Offset(drawX, centerY),
                style = Stroke(width = 2.5f)
            )
        }

        val left = (drawX - dstW / 2f).toInt()
        val top = (centerY - dstH / 2f).toInt()
        val filter = if (hitFlashWhite) ColorFilter.tint(Color.White, BlendMode.SrcAtop) else null

        if (flipHorizontal) {
            drawContext.canvas.save()
            drawContext.canvas.scale(-1f, 1f)
            drawImage(
                image = sprite,
                dstOffset = IntOffset(-(left + dstW), top),
                dstSize = IntSize(dstW, dstH),
                colorFilter = filter,
                filterQuality = FilterQuality.None
            )
            drawContext.canvas.restore()
        } else {
            drawImage(
                image = sprite,
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(dstW, dstH),
                colorFilter = filter,
                filterQuality = FilterQuality.None
            )
        }
    }

    /**
     * Crisp 16x16 pixel-art planet bitmap for the 8-Planet Expedition Selector.
     */
    fun getPixelPlanetBitmap(planet: PlanetConfig): ImageBitmap {
        planetCache[planet.id]?.let { return it }
        val size = 16
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c1 = parseHex(planet.primaryHex)
        val c2 = parseHex(planet.secondaryHex)
        val dark = darken(c2, 0.55f)
        val ring = parseHex(planet.ringHex)
        val outline = AndroidColor.parseColor("#0B0D12")

        val cx = 7.5f
        val cy = 7.5f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - cx
                val dy = y - cy
                val distSq = dx * dx + dy * dy
                if (distSq <= 27f) {
                    val isEdge = distSq > 20f
                    val col = when {
                        isEdge -> outline
                        dx + dy > 3.5f -> dark
                        (x + y * 2) % 5 == 0 -> c2
                        else -> c1
                    }
                    bmp.setPixel(x, y, col)
                }
            }
        }
        // Diagonal orbital ring pixels
        for (i in 1..14) {
            val rx = i
            val ry = (11 - i / 2).coerceIn(1, 14)
            if (i < 4 || i > 11 || ry >= 8) {
                bmp.setPixel(rx, ry, ring)
            }
        }
        val img = bmp.asImageBitmap()
        planetCache[planet.id] = img
        return img
    }
}
