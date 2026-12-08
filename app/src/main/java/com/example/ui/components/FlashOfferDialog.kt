package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.game.data.HeroCatalog
import com.example.game.model.FlashOfferPopup
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.WaxCrimson
import java.util.Locale

@Composable
fun FlashOfferDialog(
    popup: FlashOfferPopup,
    nowMs: Long,
    onBuySandbox: () -> Unit,
    onDismiss: () -> Unit
) {
    val hero = HeroCatalog.heroById[popup.heroId]
    val remainingSec = ((popup.expiresAtMs - nowMs).coerceAtLeast(0L)) / 1000L
    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(2.dp, BrassGold)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(CrimsonDark.copy(alpha = 0.9f), SteelPlate, ObsidianHull)
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "火漆密封 · 限时急敕")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "倒计时",
                            tint = CrimsonBright
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelLarge,
                            color = CrimsonBright
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("flash_offer_close")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "关闭礼包",
                                tint = Parchment
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = popup.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrassBright
                )
                Text(
                    text = popup.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment
                )

                Spacer(Modifier.height(10.dp))

                // Parchment seal reward box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(ParchmentDark)
                        .border(1.dp, BrassGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "触发来源：${popup.triggerReason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                    Text(
                        text = "• 【${hero?.name ?: popup.heroId}】英雄碎片 × ${popup.shardsReward}",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• 虚空晶 × ${popup.crystalsReward} + 累充经验 +¥${popup.priceRmb}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Parchment
                    )
                }

                Spacer(Modifier.height(14.dp))

                GothicActionButton(
                    text = "【沙盒模拟支付】 ¥${popup.priceRmb} 立刻启封",
                    onClick = onBuySandbox,
                    isCrimson = true,
                    testTag = "flash_offer_buy_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "超值 680% 返利 · 仅限当前演示沙盒模拟扣款",
                        style = MaterialTheme.typography.labelSmall,
                        color = WaxCrimson.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}
