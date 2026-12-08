package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.game.data.HeroCatalog
import com.example.game.model.FlashOfferPopup
import com.example.game.model.TemptationRewardKind
import com.example.game.model.TemptationTriggerType
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val VelvetDeep = Color(0xFF1A0926)
private val VelvetMid = Color(0xFF331047)
private val RoseNeon = Color(0xFFFF4DA6)
private val RoseGold = Color(0xFFF9A8D4)
private val AmethystGlow = Color(0xFFC084FC)

/**
 * High-atmosphere Slaanesh-inspired (original IP) Temptation Recharge Modal
 * featuring 【靡音妖姬·莉莉丝】 with break-out gothic anime portrait, local photo override,
 * interactive speech bubbles, blush shiver animation, 15:00 countdown, and retention psychology.
 */
@Composable
fun TemptationRechargeModal(
    popup: FlashOfferPopup,
    nowMs: Long,
    customTemptressUri: String?,
    onCustomTemptressPicked: (String?) -> Unit,
    onBuySandbox: () -> Unit,
    onDismiss: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onCustomTemptressPicked(uri.toString())
    }

    val remainingSec = ((popup.expiresAtMs - nowMs).coerceAtLeast(0L) / 1000L)
    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val timerText = "%02d:%02d".format(mins, secs)

    var tapCount by remember { mutableIntStateOf(0) }
    var blushActive by remember { mutableStateOf(false) }
    var refusePrompted by remember { mutableStateOf(false) }
    var contractSigned by remember { mutableStateOf(false) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            blushActive = true
            delay(950L)
            blushActive = false
        }
    }

    LaunchedEffect(contractSigned) {
        if (contractSigned) {
            delay(720L)
            onBuySandbox()
        }
    }

    val shiverScale by animateFloatAsState(
        targetValue = if (blushActive) 1.045f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "lilith_shiver"
    )

    val infinite = rememberInfiniteTransition(label = "lilith_fx")
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "particles"
    )
    val badgePulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "badge_pulse"
    )
    val prismSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "prism_spin"
    )

    val playfulLines = remember(popup.triggerType) {
        val primary = when (popup.triggerType) {
            TemptationTriggerType.STAGE_DEFEAT ->
                "“哎呀~ 指挥官大人，刚才被那些粗鲁的怪物欺负了吗？只要轻轻点一下，人家就把这份滚烫的【神装密匣】亲手替您穿好哦♡”"
            TemptationTriggerType.HERO_STAR_UP ->
                "“大人刚才突破星阶的模样真迷人呢♡ 趁着星穹秘境还没关闭，签下这份极乐契约，让人家陪您再攀巅峰吧~”"
            TemptationTriggerType.RESOURCE_SHORTAGE ->
                "“库房告急了呀，大人？别硬撑着嘛……只需一点点商敕，人家仓库里亮晶晶的珍宝任您挑选哦♡”"
            TemptationTriggerType.ARMAMENT_PACK ->
                "“别克制自己的欲望嘛，大人……区区一点商敕，换我今晚的专属侍奉和成套绝世神装，您难道不好奇魔盒里还藏着什么秘密吗？”"
            TemptationTriggerType.GM_PREVIEW ->
                "“哎呀~ 指挥官大人主动召唤人家啦？只要轻轻点一下，人家就把这套闪耀的【炫彩神装】亲手替您穿好哦♡”"
        }
        listOf(
            primary,
            "“唔♡ 大人的指尖好烫呀……再戳人家的话，这件紫丝礼服上的火漆契约可就要滑落了哦~”",
            "“极乐商会的秘宝只留给最尊贵的浪商大人，您就忍心看人家在这深空里独自等待吗♡”",
            "“哼哼~ 听说别的指挥官都把炫彩八件套穿满了呢，大人可不能输给他们呀♡”"
        )
    }

    val currentLine = when {
        contractSigned -> "“嗯哼~ 就知道大人最疼人家了，快收下这份禁忌的恩赐吧♡”"
        refusePrompted -> "“真要丢下人家一个人吗？下次卡关可别红着眼回来求我哦~”"
        else -> playfulLines[tapCount % playfulLines.size]
    }

    val heroName = HeroCatalog.heroById[popup.heroId]?.name ?: "核心传奇"
    val rewardSummary = when (popup.rewardKind) {
        TemptationRewardKind.PURPLE_SET_PACK -> "• 4件【铁卫/血刃】史诗紫装套装\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.ORANGE_SELECT_PACK -> "• 4件【血刃/机魂】传说橙装大礼包\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.PRISMATIC_WEAPON_PACK -> "• 1件【苍穹至尊·炫彩武器】+ 1件【红·苍穹旗帜】\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL -> "• 1件【苍穹至尊·炫彩神装】+ 1件【超凡红装】\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.HERO_SHARDS_PACK -> "• 【$heroName】碎片 ×${popup.shardsReward} + 1件随机史诗/传说装备\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
    }

    Dialog(
        onDismissRequest = { if (!contractSigned) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Main Velvet Modal Card (starts lower so Lilith breaks out above the top rim!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 86.dp),
                shape = RoundedCornerShape(14.dp),
                color = VelvetDeep,
                border = BorderStroke(
                    2.dp,
                    Brush.linearGradient(listOf(RoseNeon, BrassBright, AmethystGlow, RoseNeon))
                ),
                shadowElevation = 18.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Floating Hearts & Stardust Particles Background
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(VelvetMid.copy(alpha = 0.85f), VelvetDeep, Color(0xFF12061A))
                            )
                        )
                        for (i in 0 until 14) {
                            val prog = (particlePhase + i * 0.17f) % 1f
                            val px = size.width * ((0.08f + i * 0.072f) % 0.92f) + sin(prog * 6.28f + i) * 12f
                            val py = size.height * (1f - prog)
                            val alpha = (1f - prog) * 0.6f
                            if (i % 3 == 0) {
                                // Tiny stylized heart silhouette
                                val r = 5.5f
                                drawCircle(RoseNeon.copy(alpha = alpha), r * 0.65f, Offset(px - r * 0.45f, py))
                                drawCircle(RoseNeon.copy(alpha = alpha), r * 0.65f, Offset(px + r * 0.45f, py))
                                val tri = Path().apply {
                                    moveTo(px - r, py + r * 0.2f)
                                    lineTo(px + r, py + r * 0.2f)
                                    lineTo(px, py + r * 1.45f)
                                    close()
                                }
                                drawPath(tri, RoseNeon.copy(alpha = alpha))
                            } else {
                                drawCircle(RoseGold.copy(alpha = alpha), radius = 2.8f, center = Offset(px, py))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 152.dp, start = 14.dp, end = 14.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Meta Badges: Rebate Flash + 15:00 Countdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(RoseNeon.copy(alpha = badgePulse), Color(0xFF9333EA))
                                        )
                                    )
                                    .border(1.dp, BrassBright, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "✦ ${popup.rebateLabel} ✦",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "秘境闭合倒计时 $timerText",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Dynamic Speech Bubble from Lilith
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF280D3A).copy(alpha = 0.94f))
                                .border(1.2.dp, RoseNeon.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 11.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "【极乐商会 · 靡音妖姬·莉莉丝】",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoseGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = currentLine,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = Color(0xFFFFF1F7)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Offer Title + Rewards Box
                        Text(
                            text = popup.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = BrassBright,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(ObsidianHull.copy(alpha = 0.85f))
                                .border(1.dp, AmethystGlow.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = rewardSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Parchment
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "触发来源：${popup.triggerReason} · 点击立绘可触发私语互动",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystGlow
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Primary Rose-Gold Glowing Contract Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFBE185D), RoseNeon, BrassGold, RoseNeon)
                                    )
                                )
                                .border(1.5.dp, Color(0xFFFFF5C2), RoundedCornerShape(8.dp))
                                .clickable(enabled = !contractSigned) {
                                    contractSigned = true
                                }
                                .testTag("lilith_sign_contract_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (contractSigned) "♡ 契约已成，正在奉上秘宝... ♡"
                                else "✦ 立即签下契约（模拟充值 ¥${popup.priceRmb}）✦",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        // Bottom Row: Tiny Gray "残忍拒绝" Retention Trap in Bottom-Right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "沙盒模拟支付 · 无真实扣费",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary.copy(alpha = 0.65f)
                            )
                            Text(
                                text = if (refusePrompted) "狠心离开" else "残忍拒绝",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (refusePrompted) RoseGold.copy(alpha = 0.7f) else TextSecondary.copy(alpha = 0.58f),
                                modifier = Modifier
                                    .clickable(enabled = !contractSigned) {
                                        if (!refusePrompted) {
                                            refusePrompted = true
                                        } else {
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("lilith_refuse_button")
                            )
                        }
                    }
                }
            }

            // Break-out Upper Portrait Stage (protrudes above modal card rim!)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(232.dp)
                    .offset(y = (-2).dp)
                    .graphicsLayer {
                        scaleX = shiverScale
                        scaleY = shiverScale
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        refusePrompted = false
                        tapCount++
                    }
                    .testTag("lilith_portrait_tap_area")
            ) {
                if (!customTemptressUri.isNullOrBlank()) {
                    AsyncImage(
                        model = customTemptressUri,
                        contentDescription = "靡音妖姬·莉莉丝 自定义立绘",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, RoseNeon, RoundedCornerShape(14.dp))
                    )
                } else {
                    LilithTemptressArtwork(
                        prismSpin = prismSpin,
                        blushActive = blushActive || contractSigned,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Subtle Top-Right Local Portrait Override Icon (and Reset Icon)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!customTemptressUri.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ObsidianHull.copy(alpha = 0.72f))
                                .border(1.dp, RoseGold.copy(alpha = 0.65f), CircleShape)
                                .clickable { onCustomTemptressPicked(null) }
                                .testTag("lilith_reset_portrait_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "恢复默认莉莉丝立绘",
                                tint = RoseGold,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianHull.copy(alpha = 0.72f))
                            .border(1.dp, RoseNeon.copy(alpha = 0.75f), CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("lilith_upload_portrait_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "上传高清莉莉丝本地立绘",
                            tint = RoseNeon,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stylized Anime Dark-Gothic Vector Portrait of 【靡音妖姬·莉莉丝】:
 * Curved dark-amethyst horns, flowing silver-lavender hair, rose-pink eyes,
 * glamorous deep-V purple lace gothic corset-gown silhouette, floating silk ribbons,
 * cradling a rotating prismatic treasure cube & crimson wax-sealed contract.
 */
@Composable
private fun LilithTemptressArtwork(
    prismSpin: Float,
    blushActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // 1. Rose-Violet Neon Aura Halo behind her
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(RoseNeon.copy(alpha = 0.50f), AmethystGlow.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, h * 0.44f),
                radius = w * 0.46f
            ),
            radius = w * 0.46f,
            center = Offset(cx, h * 0.44f)
        )

        // Floating Translucent Silk Ribbons
        val leftRibbon = Path().apply {
            moveTo(cx - w * 0.16f, h * 0.58f)
            cubicTo(cx - w * 0.42f, h * 0.46f, cx - w * 0.45f, h * 0.78f, cx - w * 0.28f, h * 0.94f)
        }
        val rightRibbon = Path().apply {
            moveTo(cx + w * 0.16f, h * 0.58f)
            cubicTo(cx + w * 0.42f, h * 0.44f, cx + w * 0.46f, h * 0.76f, cx + w * 0.28f, h * 0.94f)
        }
        drawPath(leftRibbon, RoseNeon.copy(alpha = 0.42f), style = Stroke(width = 14f, cap = StrokeCap.Round))
        drawPath(leftRibbon, RoseGold.copy(alpha = 0.85f), style = Stroke(width = 2.5f))
        drawPath(rightRibbon, AmethystGlow.copy(alpha = 0.42f), style = Stroke(width = 14f, cap = StrokeCap.Round))
        drawPath(rightRibbon, RoseGold.copy(alpha = 0.85f), style = Stroke(width = 2.5f))

        // 2. Flowing Long Silver-Violet Back Hair
        val backHair = Path().apply {
            moveTo(cx - w * 0.18f, h * 0.22f)
            quadraticTo(cx - w * 0.34f, h * 0.52f, cx - w * 0.28f, h * 0.96f)
            lineTo(cx + w * 0.28f, h * 0.96f)
            quadraticTo(cx + w * 0.34f, h * 0.52f, cx + w * 0.18f, h * 0.22f)
            close()
        }
        drawPath(
            backHair,
            brush = Brush.verticalGradient(listOf(Color(0xFFE9D5FF), Color(0xFF9333EA), Color(0xFF3B0764)))
        )

        // 3. Curved Dark Succubus Horns with Rose-Gold Rings
        for (side in listOf(-1f, 1f)) {
            val horn = Path().apply {
                moveTo(cx + side * w * 0.085f, h * 0.22f)
                quadraticTo(cx + side * w * 0.23f, h * 0.14f, cx + side * w * 0.18f, h * 0.02f)
                quadraticTo(cx + side * w * 0.14f, h * 0.12f, cx + side * w * 0.055f, h * 0.20f)
                close()
            }
            drawPath(horn, brush = Brush.linearGradient(listOf(Color(0xFF2E1065), Color(0xFF86198F))))
            drawPath(horn, RoseGold, style = Stroke(2f))
            // Gold horn band
            drawLine(
                BrassBright,
                Offset(cx + side * w * 0.11f, h * 0.17f),
                Offset(cx + side * w * 0.15f, h * 0.14f),
                strokeWidth = 3f
            )
        }

        // 4. Elegant Neck, Collarbone & Glamorous Gothic Corset-Gown Silhouette
        val skinLight = Color(0xFFFDE4DB)
        val skinShadow = Color(0xFFEBC0B5)
        // Neck & upper shoulders
        drawRoundRect(
            color = skinShadow,
            topLeft = Offset(cx - w * 0.045f, h * 0.40f),
            size = Size(w * 0.09f, h * 0.12f)
        )
        // Choker necklace with rose ruby
        drawLine(Color(0xFF1F0933), Offset(cx - w * 0.05f, h * 0.45f), Offset(cx + w * 0.05f, h * 0.45f), strokeWidth = 5f)
        drawCircle(RoseNeon, radius = 4.5f, center = Offset(cx, h * 0.46f))

        // Upper Torso & Stylized Curvaceous Gown Shoulders
        val shoulders = Path().apply {
            moveTo(cx - w * 0.20f, h * 0.56f)
            quadraticTo(cx - w * 0.14f, h * 0.46f, cx, h * 0.47f)
            quadraticTo(cx + w * 0.14f, h * 0.46f, cx + w * 0.20f, h * 0.56f)
            lineTo(cx + w * 0.15f, h * 0.78f)
            lineTo(cx - w * 0.15f, h * 0.78f)
            close()
        }
        drawPath(shoulders, brush = Brush.verticalGradient(listOf(skinLight, skinShadow)))

        // Glamorous Deep-V Purple Lace Gothic Corset Evening Gown
        val corsetGown = Path().apply {
            moveTo(cx - w * 0.22f, h * 0.57f)
            quadraticTo(cx - w * 0.13f, h * 0.53f, cx - w * 0.05f, h * 0.62f)
            lineTo(cx, h * 0.70f) // Deep-V neckline center
            lineTo(cx + w * 0.05f, h * 0.62f)
            quadraticTo(cx + w * 0.13f, h * 0.53f, cx + w * 0.22f, h * 0.57f)
            quadraticTo(cx + w * 0.26f, h * 0.70f, cx + w * 0.17f, h * 0.82f)
            lineTo(cx + w * 0.24f, h * 0.99f)
            lineTo(cx - w * 0.24f, h * 0.99f)
            lineTo(cx - w * 0.17f, h * 0.82f)
            quadraticTo(cx - w * 0.26f, h * 0.70f, cx - w * 0.22f, h * 0.57f)
            close()
        }
        drawPath(
            corsetGown,
            brush = Brush.verticalGradient(listOf(Color(0xFF581C87), Color(0xFF2E1065), Color(0xFF1A0529)))
        )
        drawPath(corsetGown, RoseGold, style = Stroke(2.4f))

        // Highlight curves & Gold Lace Corset Stays
        drawArc(
            color = RoseNeon.copy(alpha = 0.55f),
            startAngle = 15f,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.19f, h * 0.56f),
            size = Size(w * 0.17f, h * 0.17f),
            style = Stroke(2.2f)
        )
        drawArc(
            color = RoseNeon.copy(alpha = 0.55f),
            startAngle = 20f,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(cx + w * 0.02f, h * 0.56f),
            size = Size(w * 0.17f, h * 0.17f),
            style = Stroke(2.2f)
        )
        // Corset lacing criss-cross
        for (i in 0..2) {
            val ly = h * (0.74f + i * 0.06f)
            drawLine(BrassBright.copy(alpha = 0.8f), Offset(cx - w * 0.055f, ly), Offset(cx + w * 0.055f, ly + 8f), strokeWidth = 1.8f)
            drawLine(BrassBright.copy(alpha = 0.8f), Offset(cx + w * 0.055f, ly), Offset(cx - w * 0.055f, ly + 8f), strokeWidth = 1.8f)
        }

        // 5. Anime Face, Rose-Pink Eyes, Playful Smile & Rosy Blush
        val faceCenter = Offset(cx, h * 0.30f)
        val face = Path().apply {
            moveTo(cx - w * 0.105f, h * 0.22f)
            quadraticTo(cx - w * 0.115f, h * 0.36f, cx, h * 0.42f)
            quadraticTo(cx + w * 0.115f, h * 0.36f, cx + w * 0.105f, h * 0.22f)
            quadraticTo(cx, h * 0.16f, cx - w * 0.105f, h * 0.22f)
            close()
        }
        drawPath(face, brush = Brush.verticalGradient(listOf(skinLight, skinShadow)))

        // Rosy blush cheeks (brightens on tap/contract!)
        val blushAlpha = if (blushActive) 0.65f else 0.28f
        drawOval(RoseNeon.copy(alpha = blushAlpha), Offset(cx - w * 0.088f, h * 0.32f), Size(w * 0.048f, h * 0.028f))
        drawOval(RoseNeon.copy(alpha = blushAlpha), Offset(cx + w * 0.040f, h * 0.32f), Size(w * 0.048f, h * 0.028f))

        // Alluring Rose-Pink Anime Eyes with lashes & white specular catchlights
        for (side in listOf(-1f, 1f)) {
            val ex = cx + side * w * 0.046f
            val ey = h * 0.30f
            drawOval(Color(0xFF2B0A3D), Offset(ex - w * 0.028f, ey - h * 0.022f), Size(w * 0.056f, h * 0.044f))
            drawCircle(RoseNeon, radius = w * 0.019f, center = Offset(ex, ey))
            drawCircle(Color(0xFFFFD1EB), radius = w * 0.008f, center = Offset(ex - side * 3f, ey - 3f))
            // Winged eyeliner
            drawLine(
                Color(0xFF1A0529),
                Offset(ex - side * w * 0.024f, ey - h * 0.016f),
                Offset(ex + side * w * 0.036f, ey - h * 0.026f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        // Playful smile
        val smile = Path().apply {
            moveTo(cx - w * 0.024f, h * 0.368f)
            quadraticTo(cx, h * (if (blushActive) 0.392f else 0.382f), cx + w * 0.024f, h * 0.368f)
        }
        drawPath(smile, Color(0xFFBE185D), style = Stroke(width = 2.4f, cap = StrokeCap.Round))

        // Front Silver-Lavender Framing Bangs
        val bangs = Path().apply {
            moveTo(cx - w * 0.13f, h * 0.26f)
            quadraticTo(cx - w * 0.11f, h * 0.12f, cx, h * 0.13f)
            quadraticTo(cx + w * 0.11f, h * 0.12f, cx + w * 0.13f, h * 0.26f)
            lineTo(cx + w * 0.06f, h * 0.21f)
            lineTo(cx, h * 0.265f)
            lineTo(cx - w * 0.06f, h * 0.21f)
            close()
        }
        drawPath(bangs, brush = Brush.verticalGradient(listOf(Color(0xFFF5F3FF), Color(0xFFD8B4FE))))

        // 6. Floating Glowing Prismatic Treasure Box (left hand) & Wax-Sealed Contract (right hand)
        val boxCenter = Offset(cx - w * 0.27f, h * 0.72f)
        rotate(prismSpin, pivot = boxCenter) {
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(RoseNeon, BrassBright, Color(0xFF38FF7A), Color(0xFF38BDF8), AmethystGlow, RoseNeon)
                ),
                radius = w * 0.095f,
                center = boxCenter,
                alpha = 0.55f
            )
        }
        drawRect(
            brush = Brush.linearGradient(listOf(Color(0xFFFF66E5), BrassBright, Color(0xFF38BDF8))),
            topLeft = Offset(boxCenter.x - w * 0.055f, boxCenter.y - w * 0.055f),
            size = Size(w * 0.11f, w * 0.11f)
        )
        drawRect(Color.White, Offset(boxCenter.x - w * 0.055f, boxCenter.y - w * 0.055f), Size(w * 0.11f, w * 0.11f), style = Stroke(2f))

        // Crimson Wax-Sealed Contract Scroll on right side
        val scrollLeft = cx + w * 0.20f
        drawRoundRect(
            color = Color(0xFFF3E4C6),
            topLeft = Offset(scrollLeft, h * 0.66f),
            size = Size(w * 0.12f, h * 0.18f),
            style = Stroke(0f)
        )
        drawRect(Color(0xFFF3E4C6), Offset(scrollLeft, h * 0.66f), Size(w * 0.12f, h * 0.17f))
        drawRect(BrassGold, Offset(scrollLeft, h * 0.66f), Size(w * 0.12f, h * 0.17f), style = Stroke(2f))
        drawCircle(Color(0xFFB91C1C), radius = w * 0.028f, center = Offset(scrollLeft + w * 0.06f, h * 0.75f))
    }
}
