package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtBg
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.CrtGreenDim
import com.example.ui.theme.GothicXiaoWeiFontFamily
import com.example.ui.theme.IronPanel
import com.example.ui.theme.NotoSerifScFontFamily
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.WaxCrimson
import kotlin.math.cos
import kotlin.math.sin

/**
 * 6 Emotion & Scarcity-Differentiated Baroque Dark-Gothic Frame Variants.
 */
enum class GothicFrameVariant {
    IRON_BRASS,         // Standard forged-iron & aged-brass baroque panel
    GOLDEN_HALL,        // Gilded imperial hall (Gacha / VIP / Ship Dock) with top sheen sweep
    CRIMSON_WAX,        // Velvet crimson wax-seal frame (10x pull / urgent warrants / bosses)
    VELVET_LILITH,      // Slaanesh velvet plum + rose-gold filigree + breathing neon pink aura
    PRISMATIC_SUPREME,  // Rotating conic rainbow prism rim + twinkling 4-point star glints
    CRT_TERMINAL        // Military emerald CRT telemetry box with horizontal scanlines & pulsing LED
}

enum class GothicButtonStyle {
    GOLD,
    CRIMSON,
    EMERALD,
    AMETHYST
}

val GoldFoilGradientColors = listOf(
    Color(0xFFFFF5CC),
    Color(0xFFE8BE6E),
    Color(0xFFC8963E),
    Color(0xFF9A6B24)
)

/**
 * Multi-layer metallic gold-foil typography (vertical brass gradient + crisp dark drop shadow).
 */
@Composable
fun GoldFoilText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    fontFamily: FontFamily = GothicXiaoWeiFontFamily,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = 0.8.sp,
    maxLines: Int = 1
) {
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.28f).sp,
            letterSpacing = letterSpacing,
            fontFeatureSettings = "tnum",
            brush = Brush.verticalGradient(GoldFoilGradientColors),
            shadow = Shadow(
                color = Color(0xCC050406),
                offset = Offset(0f, 3f),
                blurRadius = 5f
            )
        )
    )
}

/**
 * Baroque Dark-Gothic Ornate Container:
 * - Forged iron / velvet gradient backdrop + subtle diagonal gothic lattice pattern
 * - Dual beveled metallic border (dark bronze outer + 1dp bright inner highlight + recessed top shadow)
 * - 4-corner Canvas-drawn Baroque brass filigree brackets & corner rivets + top-center diamond stud
 * - Variant-specific live animations (gold sweep / breathing pink aura / rotating prism / CRT scanlines)
 */
@Composable
fun GothicFrame(
    modifier: Modifier = Modifier,
    variant: GothicFrameVariant = GothicFrameVariant.IRON_BRASS,
    accentOverride: Color? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "gothic_frame_${variant.name}")
    val sweepPhase by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep_phase"
    )
    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse_phase"
    )
    val prismAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "prism_angle"
    )

    val shape = RoundedCornerShape(7.dp)
    val bgColors = when (variant) {
        GothicFrameVariant.IRON_BRASS -> listOf(Color(0xFF1A1E28), Color(0xFF12151C), Color(0xFF0D0F15))
        GothicFrameVariant.GOLDEN_HALL -> listOf(Color(0xFF231D15), Color(0xFF161310), Color(0xFF0E0C0A))
        GothicFrameVariant.CRIMSON_WAX -> listOf(Color(0xFF2B1117), Color(0xFF1A0B10), Color(0xFF11070A))
        GothicFrameVariant.VELVET_LILITH -> listOf(Color(0xFF2C102F), Color(0xFF1B0B21), Color(0xFF110716))
        GothicFrameVariant.PRISMATIC_SUPREME -> listOf(Color(0xFF201533), Color(0xFF151226), Color(0xFF0D0C18))
        GothicFrameVariant.CRT_TERMINAL -> listOf(Color(0xFF07170E), CrtBg, Color(0xFF040D08))
    }

    val outerStrokeColor = accentOverride ?: when (variant) {
        GothicFrameVariant.IRON_BRASS -> Color(0xFF6B542E)
        GothicFrameVariant.GOLDEN_HALL -> BrassGold
        GothicFrameVariant.CRIMSON_WAX -> CrimsonBright
        GothicFrameVariant.VELVET_LILITH -> Color(0xFFFF5EB5)
        GothicFrameVariant.PRISMATIC_SUPREME -> Color(0xFFFF80F5)
        GothicFrameVariant.CRT_TERMINAL -> CrtGreenDim
    }
    val filigreeColor = when (variant) {
        GothicFrameVariant.IRON_BRASS -> BrassGold
        GothicFrameVariant.GOLDEN_HALL -> BrassBright
        GothicFrameVariant.CRIMSON_WAX -> BrassBright
        GothicFrameVariant.VELVET_LILITH -> Color(0xFFFFB2D9)
        GothicFrameVariant.PRISMATIC_SUPREME -> Color(0xFFFFF3C4)
        GothicFrameVariant.CRT_TERMINAL -> CrtGreen
    }
    val innerHighlightColor = when (variant) {
        GothicFrameVariant.CRT_TERMINAL -> CrtGreen.copy(alpha = 0.35f)
        GothicFrameVariant.VELVET_LILITH -> Color(0xFFFF8AD4).copy(alpha = 0.55f)
        GothicFrameVariant.PRISMATIC_SUPREME -> Color(0xFF88F7FF).copy(alpha = 0.55f)
        else -> BrassBright.copy(alpha = 0.42f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(bgColors))
            .drawBehind {
                val w = size.width
                val h = size.height
                val pulse = 0.5f + 0.5f * sin(pulsePhase)

                // 1. Subtle background texture (diagonal gothic lattice OR CRT horizontal scanlines)
                if (variant == GothicFrameVariant.CRT_TERMINAL) {
                    var y = 3f
                    while (y < h) {
                        drawLine(
                            color = CrtGreen.copy(alpha = 0.055f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                        y += 5f
                    }
                } else {
                    val step = 28f
                    var x = -h
                    while (x < w + h) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.022f),
                            start = Offset(x, 0f),
                            end = Offset(x + h, h),
                            strokeWidth = 1f
                        )
                        x += step
                    }
                }

                // 2. Variant atmospheric glow (Lilith breathing magenta glow / Gold top sheen)
                if (variant == GothicFrameVariant.VELVET_LILITH) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF4DA6).copy(alpha = 0.14f + 0.09f * pulse),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, 0f),
                            radius = w * 0.85f
                        )
                    )
                    // Floating rose stardust motes
                    for (i in 0..5) {
                        val sx = w * (0.12f + i * 0.15f)
                        val sy = h * (0.22f + 0.55f * ((sin(pulsePhase + i * 1.4f) + 1f) * 0.5f))
                        drawCircle(
                            color = Color(0xFFFFB8E6).copy(alpha = 0.25f + 0.25f * pulse),
                            radius = if (i % 2 == 0) 2.2f else 1.5f,
                            center = Offset(sx, sy)
                        )
                    }
                } else if (variant == GothicFrameVariant.GOLDEN_HALL) {
                    val sx = w * sweepPhase
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, BrassBright.copy(alpha = 0.65f), Color.Transparent),
                            startX = sx - 70f,
                            endX = sx + 70f
                        ),
                        start = Offset(0f, 3f),
                        end = Offset(w, 3f),
                        strokeWidth = 2.5f
                    )
                }

                // 3. Recessed inner top/bottom depth shadow
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.34f), Color.Transparent),
                        startY = 0f,
                        endY = 18f
                    ),
                    size = Size(w, 18f)
                )
            }
            .drawWithContent {
                drawContent()
                val w = size.width
                val h = size.height
                val pulse = 0.5f + 0.5f * sin(pulsePhase)
                val cr = 7.dp.toPx()

                // Outer Metallic / Rotating Prismatic Border
                if (variant == GothicFrameVariant.PRISMATIC_SUPREME) {
                    rotate(degrees = prismAngle, pivot = Offset(w / 2f, h / 2f)) {
                        drawRoundRect(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFF5CE1),
                                    Color(0xFF66F7FF),
                                    Color(0xFFFFE066),
                                    Color(0xFF9B7BFF),
                                    Color(0xFFFF5CE1)
                                ),
                                center = Offset(w / 2f, h / 2f)
                            ),
                            topLeft = Offset(1.5f, 1.5f),
                            size = Size(w - 3f, h - 3f),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = 2.6f)
                        )
                    }
                } else {
                    drawRoundRect(
                        color = outerStrokeColor.copy(alpha = if (variant == GothicFrameVariant.VELVET_LILITH) 0.72f + 0.25f * pulse else 0.92f),
                        topLeft = Offset(1.2f, 1.2f),
                        size = Size(w - 2.4f, h - 2.4f),
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = if (variant == GothicFrameVariant.GOLDEN_HALL) 2.2f else 1.7f)
                    )
                }

                // Inner 1dp Bevel Highlight Line
                drawRoundRect(
                    color = innerHighlightColor,
                    topLeft = Offset(4.2f, 4.2f),
                    size = Size(w - 8.4f, h - 8.4f),
                    cornerRadius = CornerRadius((cr - 2f).coerceAtLeast(2f), (cr - 2f).coerceAtLeast(2f)),
                    style = Stroke(width = 0.9f)
                )

                // Baroque Corner Filigree Brackets & Rivets
                if (variant == GothicFrameVariant.CRT_TERMINAL) {
                    drawCrtCornerBrackets(w, h, CrtGreen, pulse)
                } else {
                    drawBaroqueCorners(w, h, filigreeColor, variant == GothicFrameVariant.PRISMATIC_SUPREME, pulse)
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

private fun DrawScope.drawBaroqueCorners(
    w: Float,
    h: Float,
    color: Color,
    withSparkles: Boolean,
    pulse: Float
) {
    val len = 14.dp.toPx().coerceAtMost(minOf(w, h) * 0.25f)
    val inset = 2.5f
    val sw = 2.0f

    // Top-Left Bracket + Scroll Curl + Rivet
    drawLine(color, Offset(inset, inset + len), Offset(inset, inset), sw, StrokeCap.Round)
    drawLine(color, Offset(inset, inset), Offset(inset + len, inset), sw, StrokeCap.Round)
    drawCircle(color, radius = 2.1f, center = Offset(inset + 5.5f, inset + 5.5f))

    // Top-Right Bracket
    drawLine(color, Offset(w - inset - len, inset), Offset(w - inset, inset), sw, StrokeCap.Round)
    drawLine(color, Offset(w - inset, inset), Offset(w - inset, inset + len), sw, StrokeCap.Round)
    drawCircle(color, radius = 2.1f, center = Offset(w - inset - 5.5f, inset + 5.5f))

    // Bottom-Left Bracket
    drawLine(color, Offset(inset, h - inset - len), Offset(inset, h - inset), sw, StrokeCap.Round)
    drawLine(color, Offset(inset, h - inset), Offset(inset + len, h - inset), sw, StrokeCap.Round)
    drawCircle(color, radius = 2.1f, center = Offset(inset + 5.5f, h - inset - 5.5f))

    // Bottom-Right Bracket
    drawLine(color, Offset(w - inset - len, h - inset), Offset(w - inset, h - inset), sw, StrokeCap.Round)
    drawLine(color, Offset(w - inset, h - inset - len), Offset(w - inset, h - inset), sw, StrokeCap.Round)
    drawCircle(color, radius = 2.1f, center = Offset(w - inset - 5.5f, h - inset - 5.5f))

    // Top-Center Diamond Crown Stud
    val cx = w / 2f
    val diamond = Path().apply {
        moveTo(cx, inset - 0.5f)
        lineTo(cx + 5.5f, inset + 3.5f)
        lineTo(cx, inset + 7.5f)
        lineTo(cx - 5.5f, inset + 3.5f)
        close()
    }
    drawPath(diamond, color = color.copy(alpha = 0.92f))

    // Prismatic 4-point corner sparkles
    if (withSparkles) {
        val sp = 4.5f + 2.5f * pulse
        val glints = listOf(Offset(inset + 10f, inset + 10f), Offset(w - inset - 10f, inset + 10f))
        glints.forEach { g ->
            drawLine(Color.White.copy(alpha = 0.85f), Offset(g.x - sp, g.y), Offset(g.x + sp, g.y), 1.4f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(g.x, g.y - sp), Offset(g.x, g.y + sp), 1.4f)
        }
    }
}

private fun DrawScope.drawCrtCornerBrackets(w: Float, h: Float, green: Color, pulse: Float) {
    val len = 9.dp.toPx()
    val sw = 1.6f
    drawLine(green, Offset(2f, 2f + len), Offset(2f, 2f), sw)
    drawLine(green, Offset(2f, 2f), Offset(2f + len, 2f), sw)
    drawLine(green, Offset(w - 2f - len, 2f), Offset(w - 2f, 2f), sw)
    drawLine(green, Offset(w - 2f, 2f), Offset(w - 2f, 2f + len), sw)
    drawLine(green, Offset(2f, h - 2f - len), Offset(2f, h - 2f), sw)
    drawLine(green, Offset(2f, h - 2f), Offset(2f + len, h - 2f), sw)
    drawLine(green, Offset(w - 2f - len, h - 2f), Offset(w - 2f, h - 2f), sw)
    drawLine(green, Offset(w - 2f, h - 2f - len), Offset(w - 2f, h - 2f), sw)
    // Pulsing CRT LED in top-right
    drawCircle(
        color = green.copy(alpha = 0.28f + 0.35f * pulse),
        radius = 5.5f,
        center = Offset(w - 10f, 10f)
    )
    drawCircle(
        color = green.copy(alpha = 0.65f + 0.35f * pulse),
        radius = 2.6f,
        center = Offset(w - 10f, 10f)
    )
}

/**
 * 3D Sculpted Metallic Embossed Button:
 * - Vertical forged metal gradient + 1dp top bright specular edge + 3dp sculpted solid bottom pedestal
 * - 4 corner brass rivets + periodic diagonal light shimmer sweep
 * - Mechanical press-down damping (`translationY = +2.dp` when pressed)
 */
@Composable
fun GothicEmbossedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GothicButtonStyle = GothicButtonStyle.GOLD,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val infinite = rememberInfiniteTransition(label = "btn_shimmer")
    val shimmerX by infinite.animateFloat(
        initialValue = -0.45f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer_x"
    )

    val topGrad: List<Color>
    val basePedestal: Color
    val borderColor: Color
    val specularColor: Color
    val textColor: Color
    val rivetColor: Color

    if (!enabled) {
        topGrad = listOf(Color(0xFF282C36), Color(0xFF1C1F27))
        basePedestal = Color(0xFF111319)
        borderColor = BrassDim.copy(alpha = 0.35f)
        specularColor = Color.White.copy(alpha = 0.08f)
        textColor = Color(0xFF7B808C)
        rivetColor = Color(0xFF555966)
    } else {
        when (style) {
            GothicButtonStyle.GOLD -> {
                topGrad = listOf(Color(0xFFF3D58D), Color(0xFFC89B45), Color(0xFF8C6322))
                basePedestal = Color(0xFF4F340E)
                borderColor = Color(0xFFFFE9A8)
                specularColor = Color(0xFFFFF8DC)
                textColor = Color(0xFF161006)
                rivetColor = Color(0xFFFFF2C2)
            }
            GothicButtonStyle.CRIMSON -> {
                topGrad = listOf(Color(0xFFC82D38), Color(0xFF8C1922), Color(0xFF580C12))
                basePedestal = Color(0xFF330508)
                borderColor = BrassGold
                specularColor = Color(0xFFFF969D)
                textColor = Parchment
                rivetColor = BrassBright
            }
            GothicButtonStyle.EMERALD -> {
                topGrad = listOf(Color(0xFF1A5A39), Color(0xFF0E3A24), Color(0xFF082416))
                basePedestal = Color(0xFF04140C)
                borderColor = CrtGreen
                specularColor = CrtGreen.copy(alpha = 0.8f)
                textColor = Color(0xFFB4FFD1)
                rivetColor = CrtGreen
            }
            GothicButtonStyle.AMETHYST -> {
                topGrad = listOf(Color(0xFF9C27B0), Color(0xFF6A147A), Color(0xFF3E0A4A))
                basePedestal = Color(0xFF22042B)
                borderColor = Color(0xFFFF88DF)
                specularColor = Color(0xFFFFC4F0)
                textColor = Color(0xFFFFF0FA)
                rivetColor = Color(0xFFFFD0F5)
            }
        }
    }

    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .heightIn(min = 42.dp)
            .graphicsLayer {
                translationY = if (pressed && enabled) 2.dp.toPx() else 0f
            }
            .clip(shape)
            .background(basePedestal)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = specularColor),
                onClick = onClick
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .drawBehind {
                val w = size.width
                val h = size.height
                val pedestalH = if (pressed && enabled) 1.dp.toPx() else 3.dp.toPx()
                val faceH = (h - pedestalH).coerceAtLeast(10f)
                val cr = 6.dp.toPx()

                // Sculpted metallic button face
                drawRoundRect(
                    brush = Brush.verticalGradient(topGrad, startY = 0f, endY = faceH),
                    topLeft = Offset.Zero,
                    size = Size(w, faceH),
                    cornerRadius = CornerRadius(cr, cr)
                )

                // Diagonal shimmer light sweep on enabled buttons
                if (enabled) {
                    val sx = w * shimmerX
                    val bandW = w * 0.28f
                    val shimmerPath = Path().apply {
                        moveTo(sx, 0f)
                        lineTo(sx + bandW, 0f)
                        lineTo(sx + bandW - faceH * 0.55f, faceH)
                        lineTo(sx - faceH * 0.55f, faceH)
                        close()
                    }
                    drawPath(
                        path = shimmerPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.24f), Color.Transparent),
                            startX = sx - faceH * 0.55f,
                            endX = sx + bandW
                        )
                    )
                }

                // 1dp Bright top specular highlight
                drawLine(
                    color = specularColor.copy(alpha = 0.72f),
                    start = Offset(6f, 1.5f),
                    end = Offset(w - 6f, 1.5f),
                    strokeWidth = 1.2f
                )

                // Metallic rim border
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(1f, 1f),
                    size = Size(w - 2f, faceH - 1.5f),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.4f)
                )

                // 4 Corner mini-rivets
                val rx = 6.dp.toPx()
                val ry = 5.5.dp.toPx()
                drawCircle(rivetColor.copy(alpha = 0.8f), 1.6f, Offset(rx, ry))
                drawCircle(rivetColor.copy(alpha = 0.8f), 1.6f, Offset(w - rx, ry))
                drawCircle(rivetColor.copy(alpha = 0.8f), 1.6f, Offset(rx, (faceH - ry).coerceAtLeast(ry)))
                drawCircle(rivetColor.copy(alpha = 0.8f), 1.6f, Offset(w - rx, (faceH - ry).coerceAtLeast(ry)))
            }
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = if (pressed && enabled) 7.dp else 9.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = NotoSerifScFontFamily,
                fontWeight = FontWeight.ExtraBold,
                shadow = if (style != GothicButtonStyle.GOLD && enabled) {
                    Shadow(Color.Black.copy(alpha = 0.75f), Offset(0f, 1.5f), 2f)
                } else null
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
