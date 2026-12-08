package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.game.data.HeroesData
import com.example.game.data.PortraitAiResult
import com.example.game.data.PortraitPromptsData
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSlot
import com.example.game.model.GameState
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.io.File

/**
 * 【高清立绘工坊】 (Backed by persistent app-private disk storage ArtStorageManager).
 * Supports:
 * - Batch multi-image upload with automatic filename matching (lilith.png / hero_26.png / 断刃·蓝波.webp / gear_weapon.png)
 * - Single-slot local upload & reset for Lilith, all 30 Heroes, and all 8 Equipment Slots
 * - Built-in 【AI 绘制立绘】 button (routes through PortraitAiRepository -> shows friendly notice & one-tap copy English Prompt)
 */
@Composable
fun ArtStudioDialog(
    state: GameState,
    initialTab: Int = 0, // 0=莉莉丝, 1=30英雄, 2=8装备槽
    onUploadSingleArt: (artKey: String, uri: Uri) -> Unit,
    onBatchUploadArt: (uris: List<Uri>) -> Unit,
    onDeleteArt: (artKey: String) -> Unit,
    onRequestAiPortrait: suspend (artKey: String, prompt: String) -> PortraitAiResult,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var pendingSingleKey by remember { mutableStateOf<String?>(null) }
    var aiPromptModalData by remember { mutableStateOf<Pair<String, String>?>(null) } // title to (notice + prompt)
    var aiNoticeMessage by remember { mutableStateOf<String?>(null) }

    val singlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val key = pendingSingleKey
        if (uri != null && key != null) {
            onUploadSingleArt(key, uri)
        }
        pendingSingleKey = null
    }

    val batchPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            onBatchUploadArt(uris)
        }
    }

    fun triggerAiDraw(title: String, artKey: String, prompt: String) {
        scope.launch {
            when (val res = onRequestAiPortrait(artKey, prompt)) {
                is PortraitAiResult.Success -> onShowToast("AI 绘制完成并已永久写入立绘库！")
                is PortraitAiResult.RequiresSetup -> {
                    aiNoticeMessage = res.message
                    aiPromptModalData = title to res.promptToCopy
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "✦ 高清立绘工坊 · 永久本地资产库",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "独立二进制持久存储（突破 5MB 限制）· 已存 ${state.customArtPaths.size} 张高清图",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("art_studio_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭立绘工坊", tint = BrassBright)
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Batch Upload Banner
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = IronPanel,
                    border = BorderStroke(1.dp, CrtGreen.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            batchPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("art_studio_batch_upload_button")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = "批量导入立绘",
                            tint = CrtGreen,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "批量导入多张本地高清立绘（自动按文件名匹配）",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrtGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "支持 PNG/JPG/WebP：如 lilith.png / hero_26.png / 断刃·蓝波.webp / gear_weapon.png",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 3 Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClickableChip(
                        label = "♡ 莉莉丝",
                        selected = selectedTab == 0,
                        accent = Color(0xFFFF4DA6),
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f),
                        testTag = "art_studio_tab_lilith"
                    )
                    ClickableChip(
                        label = "30名英雄",
                        selected = selectedTab == 1,
                        accent = BrassBright,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "art_studio_tab_heroes"
                    )
                    ClickableChip(
                        label = "8大装备槽",
                        selected = selectedTab == 2,
                        accent = CrtGreen,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f),
                        testTag = "art_studio_tab_gear"
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Content List
                when (selectedTab) {
                    0 -> {
                        val lilithPath = state.customArtPaths[PortraitPromptsData.LILITH_ART_KEY] ?: state.customTemptressUri
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                ArtSlotItemCard(
                                    title = "靡音妖姬 · 莉莉丝（充值弹窗破框主角）",
                                    artKey = PortraitPromptsData.LILITH_ART_KEY,
                                    savedPath = lilithPath,
                                    accentColor = Color(0xFFFF4DA6),
                                    prompt = PortraitPromptsData.LILITH_PROMPT,
                                    previewFallback = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFF280B3B)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("♡ 莉莉丝\n紫丝魅影", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF9A8D4))
                                        }
                                    },
                                    onUpload = {
                                        pendingSingleKey = PortraitPromptsData.LILITH_ART_KEY
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw("靡音妖姬 · 莉莉丝", PortraitPromptsData.LILITH_ART_KEY, PortraitPromptsData.LILITH_PROMPT) },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(PortraitPromptsData.LILITH_PROMPT))
                                        onShowToast("已复制【莉莉丝】暗黑哥特厚涂英文 Prompt！")
                                    },
                                    onDelete = { onDeleteArt(PortraitPromptsData.LILITH_ART_KEY) }
                                )
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            itemsIndexed(HeroesData.allHeroes, key = { _, h -> h.id }) { index, hero ->
                                val key = "hero_${hero.id}"
                                val savedPath = state.customArtPaths[key] ?: state.heroes[hero.id]?.customPortraitUri
                                val prompt = remember(hero.id) { PortraitPromptsData.promptForHero(hero) }
                                ArtSlotItemCard(
                                    title = "#${index + 1} ${hero.name}（${hero.rarity.shortLabel}·${hero.faction.displayName}）",
                                    artKey = "hero_${index + 1} / $key",
                                    savedPath = savedPath,
                                    accentColor = hero.rarity.color,
                                    prompt = prompt,
                                    previewFallback = {
                                        HeroPortraitArtwork(template = hero, modifier = Modifier.fillMaxSize())
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(hero.name, key, prompt) },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(prompt))
                                        onShowToast("已复制【${hero.name}】英文生图 Prompt！")
                                    },
                                    onDelete = { onDeleteArt(key) }
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            itemsIndexed(EquipSlot.entries, key = { _, s -> s.name }) { _, slot ->
                                val key = "gear_${slot.name.lowercase()}"
                                val savedPath = state.customArtPaths[key]
                                val prompt = remember(slot.name) { PortraitPromptsData.promptForSlot(slot) }
                                ArtSlotItemCard(
                                    title = "${slot.displayName}（${slot.mainStatLabel}）",
                                    artKey = key,
                                    savedPath = savedPath,
                                    accentColor = BrassBright,
                                    prompt = prompt,
                                    previewFallback = {
                                        EquipmentArtCanvas(
                                            slot = slot,
                                            rarity = EquipRarity.PRISMATIC,
                                            set = null,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(slot.displayName, key, prompt) },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(prompt))
                                        onShowToast("已复制【${slot.shortName}】英文生图 Prompt！")
                                    },
                                    onDelete = { onDeleteArt(key) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Friendly AI Notice + Copyable Prompt Dialog
    aiPromptModalData?.let { (title, promptText) ->
        Dialog(onDismissRequest = { aiPromptModalData = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = SteelPlate,
                border = BorderStroke(1.5.dp, BrassGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "AI 绘制立绘 · $title",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = aiNoticeMessage ?: "请复制下方英文 Prompt 在外部生图后上传至立绘工坊。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Parchment
                    )
                    Spacer(Modifier.height(8.dp))
                    CrtTerminalBox {
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GothicActionButton(
                            text = "关闭",
                            onClick = { aiPromptModalData = null },
                            modifier = Modifier.weight(0.8f)
                        )
                        GothicActionButton(
                            text = "一键复制英文 Prompt",
                            onClick = {
                                clipboard.setText(AnnotatedString(promptText))
                                onShowToast("已复制【$title】英文 Prompt 到剪贴板！")
                                aiPromptModalData = null
                            },
                            isCrt = true,
                            testTag = "art_studio_copy_prompt_confirm",
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtSlotItemCard(
    title: String,
    artKey: String,
    savedPath: String?,
    accentColor: Color,
    prompt: String,
    previewFallback: @Composable () -> Unit,
    onUpload: () -> Unit,
    onAiDraw: () -> Unit,
    onCopyPrompt: () -> Unit,
    onDelete: () -> Unit
) {
    val cleanModel: Any? = savedPath?.takeIf { it.isNotBlank() }?.let { raw ->
        val p = raw.substringBefore("?t=")
        if (p.startsWith("/")) File(p) else raw
    }

    GothicCard(borderColor = if (cleanModel != null) CrtGreen else BrassDim, contentPadding = PaddingValues(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp, 78.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.5.dp, accentColor, RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
            ) {
                if (cleanModel != null) {
                    AsyncImage(
                        model = cleanModel,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    previewFallback()
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "文件名键: $artKey · ${if (cleanModel != null) "已绑定高清真图" else "默认塔罗纹章"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (cleanModel != null) CrtGreen else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallStudioAction(
                        icon = Icons.Filled.AddPhotoAlternate,
                        label = "上传",
                        tint = BrassBright,
                        onClick = onUpload,
                        modifier = Modifier.weight(1f)
                    )
                    SmallStudioAction(
                        icon = Icons.Filled.AutoAwesome,
                        label = "AI绘制",
                        tint = Color(0xFFFF79C6),
                        onClick = onAiDraw,
                        modifier = Modifier.weight(1.1f)
                    )
                    SmallStudioAction(
                        icon = Icons.Filled.ContentCopy,
                        label = "Prompt",
                        tint = CrtGreen,
                        onClick = onCopyPrompt,
                        modifier = Modifier.weight(1.1f)
                    )
                    if (cleanModel != null) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ObsidianHull)
                                .border(1.dp, CrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .clickable(onClick = onDelete),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "清除自定义立绘", tint = CrimsonBright, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallStudioAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(ObsidianHull)
            .border(1.dp, tint.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
