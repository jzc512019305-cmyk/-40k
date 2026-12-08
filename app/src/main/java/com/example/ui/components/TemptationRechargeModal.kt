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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val VelvetDeep = Color(0xFF1A0926)
private val VelvetMid = Color(0xFF331047)
private val RoseNeon = Color(0xFFFF4DA6)
private val RoseGold = Color(0xFFF9A8D4)
private val AmethystGlow = Color(0xFFC084FC)

/**
 * Temptation Recharge Modal featuring 【靡音妖姬·莉莉丝】.
 * Uses uploaded high-res art from ArtStorageManager when available; otherwise displays
 * a luxurious dark-purple velvet mystique silhouette + glowing pact frame with a prominent
 * central 【一键上传 / 生成莉莉丝高清立绘】 button (zero crude line faces!).
 */
@Composable
fun TemptationRechargeModal(
    popup: FlashOfferPopup,
    nowMs: Long,
    customTemptressUri: String?,
    isAiGeneratingLilith: Boolean = false,
    onAiGenerateLilith: () -> Unit = {},
    onCustomTemptressPicked: (Uri) -> Unit,
    onResetTemptressArt: () -> Unit,
    onOpenArtStudioForLilith: () -> Unit,
    onBuySandbox: () -> Unit,
    onDismiss: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onCustomTemptressPicked(uri)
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
            delay(680L)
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
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
        label = "prism_spin"
    )

    val playfulLines = remember(popup.triggerType) {
        val primary = when (popup.triggerType) {
            TemptationTriggerType.STAGE_DEFEAT ->
                "“哎呀~ 指挥官大人，刚才被那些粗鲁的怪物欺负了吗？只要轻轻点一下，人家就把这份滚烫的【神装密匣】亲手替您穿好哦♡”"
            TemptationTriggerType.HERO_STAR_UP ->
                "“大人刚才突破星阶的模样真迷人呢♡ 趁着星穹秘境还没关闭，签下这份极乐契约，让人家陪您再攀巅峰吧~”"
            TemptationTriggerType.RESOURCE_SHORTAGE ->
                "“前线兵力与补给告急了呀，大人？别硬撑着嘛……只需一点点商敕，人家仓库里亮晶晶的珍宝任您挑选哦♡”"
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
        TemptationRewardKind.MANPOWER_PACK_6 -> "• 紧急征兵：立得 +300 兵力 + 【帝国征兵令】×3\n• 额外附赠 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.MANPOWER_PACK_30 -> "• 无畏军团兵源箱：立得 +1,500 兵力 + 永久兵力上限 +50\n• 额外附赠 帝国征兵令 ×5 + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.AUTO_FORGE_MONTHLY_68 -> "• 永久解锁【装备锻造炉·自动锻造 + 自动熔炼低品装备】特权\n• 立得 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.WARP_PRIVILEGE_30 -> "• 永久解锁【曲速跃迁秒过】+【一键连推5关】刷关特权\n• 立得【曲速扫荡券】×15 + 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.SWEEP_PACK_12 -> "• 每日曲速补给：【曲速扫荡券】×20 + 兵力 +180\n• 额外附赠 虚空晶 ×${popup.crystalsReward}"
        TemptationRewardKind.SHIP_PURCHASE -> {
            val ship = popup.targetShipOrSkinId?.let { com.example.game.data.ShipsData.shipsById[it] }
            "• 永久解锁旗舰【${ship?.name ?: "帝国主力战舰"}】并自动入坞\n• ${ship?.perkSummary ?: "全队战力与拾荒大幅跃升"} + 虚空晶 ×${popup.crystalsReward}"
        }
        TemptationRewardKind.SKIN_PURCHASE -> {
            val skin = popup.targetShipOrSkinId?.let { com.example.game.data.ShipsData.skinsById[it] }
            "• 永久解锁涂装【${skin?.name ?: "至尊涂装"}】（属性永久叠加）\n• ${skin?.perkSummary ?: "全局属性大幅加成"} + 虚空晶 ×${popup.crystalsReward}"
        }
        TemptationRewardKind.HERO_SHARDS_PACK -> "• 【$heroName】碎片 ×${popup.shardsReward} + 1件随机史诗/传说装备\n• 星铸强化石 ×${popup.stonesReward} + 虚空晶 ×${popup.crystalsReward}"
    }

    val cleanModel: Any? = customTemptressUri?.takeIf { it.isNotBlank() }?.let { raw ->
        val p = raw.substringBefore("?t=")
        if (p.startsWith("/")) File(p) else raw
    }

    Dialog(
        onDismissRequest = { if (!contractSigned) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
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
                            .padding(start = 16.dp, end = 16.dp, top = 168.dp, bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Status Row: Rebate Flashing Badge + Countdown Timer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RoseNeon.copy(alpha = badgePulse))
                                    .border(1.dp, BrassBright, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "♡ ${popup.rebateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "秘境闭合倒计时 $timerText",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoseGold,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "【靡音妖姬 · 莉莉丝】",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoseNeon,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = popup.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(8.dp))

                        // Interactive Speech Bubble
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC240B36))
                                .border(1.dp, RoseNeon.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = currentLine,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 19.sp
                                ),
                                color = Color(0xFFFFE4F3),
                                textAlign = TextAlign.Start
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Reward Manifest Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianHull.copy(alpha = 0.75f))
                                .border(1.dp, BrassGold.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "✦ 极乐秘匣内容（沙盒模拟即刻到账）",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = rewardSummary,
                                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 17.sp),
                                    color = Parchment
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Primary Glowing Rose-Gold Contract CTA Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RoseNeon, Color(0xFFDB2777), BrassGold)
                                    )
                                )
                                .border(1.5.dp, BrassBright, RoundedCornerShape(24.dp))
                                .clickable(enabled = !contractSigned) {
                                    contractSigned = true
                                }
                                .testTag("lilith_accept_pact_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (contractSigned) {
                                    "♡ 契约缔结中 · 正在发放神装 ♡"
                                } else {
                                    "♡ 接受莉莉丝的馈赠 (¥${popup.priceRmb} 模拟支付) ♡"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Subtle Bottom-Right Refuse Link with Two-Tap Retention Trap
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "轻触上方立绘可触发私语互动",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = RoseGold.copy(alpha = 0.65f)
                            )
                            Text(
                                text = if (refusePrompted) "狠心离开" else "残忍拒绝",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = TextSecondary.copy(alpha = 0.58f),
                                modifier = Modifier
                                    .clickable(enabled = !contractSigned) {
                                        if (!refusePrompted) {
                                            refusePrompted = true
                                        } else {
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("lilith_refuse_button")
                            )
                        }
                    }
                }
            }

            // BREAK-OUT UPPER PORTRAIT STAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(252.dp)
                    .offset(y = 0.dp)
                    .graphicsLayer {
                        scaleX = shiverScale
                        scaleY = shiverScale
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        tapCount++
                        refusePrompted = false
                    }
                    .testTag("lilith_portrait_touch_area"),
                contentAlignment = Alignment.Center
            ) {
                if (cleanModel != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                2.dp,
                                Brush.linearGradient(listOf(RoseNeon, BrassBright, AmethystGlow)),
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        AsyncImage(
                            model = cleanModel,
                            contentDescription = "靡音妖姬莉莉丝自定义高清立绘",
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    // Luxury Velvet Mystique Silhouette + Glowing Pact Frame (zero crude line faces!)
                    LilithVelvetMystiqueFallback(
                        spinDeg = prismSpin,
                        blushActive = blushActive,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Prominent Center Button: Direct One-Click AI Generate Lilith Portrait
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xEE350E4B),
                            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(RoseNeon, BrassBright))),
                            modifier = Modifier
                                .clickable(enabled = !isAiGeneratingLilith) { onAiGenerateLilith() }
                                .testTag("lilith_center_ai_generate_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isAiGeneratingLilith) {
                                    CircularProgressIndicator(
                                        color = BrassBright,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "AI一键生成莉莉丝立绘",
                                        tint = BrassBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isAiGeneratingLilith) "AI 正在绘制莉莉丝..." else "✨ AI 一键生成莉莉丝立绘",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFE4F3),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "或点此打开立绘工坊配置 API Key / 上传本地图",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = RoseGold,
                            modifier = Modifier
                                .clickable { onOpenArtStudioForLilith() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("lilith_center_open_studio_button")
                        )
                    }
                }

                // Quick top-right AI generate + local photo upload + reset buttons
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC350E4B))
                            .border(1.dp, BrassBright, CircleShape)
                            .clickable(enabled = !isAiGeneratingLilith) { onAiGenerateLilith() }
                            .testTag("lilith_top_ai_generate_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAiGeneratingLilith) {
                            CircularProgressIndicator(color = BrassBright, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "AI一键生成莉莉丝立绘",
                                tint = BrassBright,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    if (cleanModel != null) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ObsidianHull.copy(alpha = 0.72f))
                                .border(1.dp, RoseGold.copy(alpha = 0.6f), CircleShape)
                                .clickable { onResetTemptressArt() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "恢复默认魅影",
                                tint = RoseGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianHull.copy(alpha = 0.72f))
                            .border(1.dp, RoseNeon.copy(alpha = 0.8f), CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("lilith_upload_custom_art_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "快速上传莉莉丝本地立绘",
                            tint = RoseGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * High-fashion Dark-Purple Velvet Mystique Silhouette + Glowing Rose-Gold Pact Seal.
 * Replaces crude geometric faces with a mysterious atmospheric tarot/pact card crest.
 */
@Composable
private fun LilithVelvetMystiqueFallback(
    spinDeg: Float,
    blushActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.48f

        // 1. Velvet Card Base with Rose-Gold Glow Border
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (blushActive) Color(0xFF5A1554) else Color(0xFF3E104B),
                    VelvetDeep,
                    Color(0xFF0E0414)
                ),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.72f
            ),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(RoseNeon, BrassBright, AmethystGlow, RoseNeon)),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 3.5f)
        )

        // Inner Gothic Pact Frame
        drawRoundRect(
            color = BrassGold.copy(alpha = 0.45f),
            topLeft = Offset(12f, 12f),
            size = Size(w - 24f, h - 24f),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 1.4f)
        )

        // 2. Rotating Slaanesh-Inspired Mystique Ring & Crystal Crescent Halo
        val haloR = size.minDimension * 0.36f
        rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(RoseNeon.copy(alpha = 0.75f), BrassBright.copy(alpha = 0.65f), AmethystGlow.copy(alpha = 0.75f), RoseNeon.copy(alpha = 0.75f))
                ),
                radius = haloR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.6f)
            )
            for (i in 0 until 12) {
                val a = (PI * 2.0 * i / 12.0).toFloat()
                val inner = haloR * 0.84f
                val outer = haloR * (if (i % 2 == 0) 1.15f else 1.03f)
                drawLine(
                    color = (if (i % 2 == 0) RoseNeon else BrassBright).copy(alpha = 0.6f),
                    start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                    end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
                    strokeWidth = 2f
                )
            }
        }

        // 3. Abstract Velvet Enchantress Shadow Silhouette (graceful draped veil & crystal horn motif, no face lines)
        val veil = Path().apply {
            moveTo(cx, cy - h * 0.30f)
            cubicTo(cx + w * 0.22f, cy - h * 0.16f, cx + w * 0.30f, cy + h * 0.18f, cx + w * 0.34f, h - 10f)
            lineTo(cx - w * 0.34f, h - 10f)
            cubicTo(cx - w * 0.30f, cy + h * 0.18f, cx - w * 0.22f, cy - h * 0.16f, cx, cy - h * 0.30f)
            close()
        }
        drawPath(
            veil,
            brush = Brush.verticalGradient(
                listOf(Color(0xAA1F082D), Color(0xDD12041A), Color(0xFF0A020F)),
                startY = cy - h * 0.3f,
                endY = h
            )
        )
        drawPath(veil, color = RoseNeon.copy(alpha = 0.42f), style = Stroke(width = 1.8f))

        // Twin Amethyst Crescent Horns Crest above veil
        for (dir in listOf(-1f, 1f)) {
            val horn = Path().apply {
                moveTo(cx + dir * w * 0.06f, cy - h * 0.25f)
                quadraticTo(cx + dir * w * 0.22f, cy - h * 0.38f, cx + dir * w * 0.15f, cy - h * 0.44f)
                quadraticTo(cx + dir * w * 0.14f, cy - h * 0.32f, cx + dir * w * 0.02f, cy - h * 0.23f)
                close()
            }
            drawPath(horn, brush = Brush.linearGradient(listOf(AmethystGlow, RoseNeon)))
        }

        // Floating Amethyst Rose Gem at top crown
        drawCircle(RoseNeon.copy(alpha = 0.4f), 14f, Offset(cx, cy - h * 0.34f))
        drawCircle(BrassBright, 5f, Offset(cx, cy - h * 0.34f))
    }
}
