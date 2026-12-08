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
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.game.data.AiArtGenerator
import com.example.game.data.AiBatchProgress
import com.example.game.data.HeroesData
import com.example.game.data.PortraitAiResult
import com.example.game.data.PortraitPromptsData
import com.example.game.data.ShipsData
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.GameState
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidPurple
import kotlinx.coroutines.launch
import java.io.File

/**
 * 【AI 高清立绘工坊 v5】
 * - Top bar: Custom Gemini API Key input (saved persistently in DataStore) + Status indicator
 * - 【一键批量生成核心立绘】 (Lilith + 4 Gold + 2 Red Heroes + Active Flagship) with live progress bar
 * - Batch multi-image local upload with automatic filename matching
 * - 4 Tabs: 莉莉丝 / 30英雄 / 6战舰 / 8装备&4套装
 * - Real one-click AI image generation (Imagen 3.0 -> Gemini 2.5 Flash Image fallback) with spinning feedback
 */
@Composable
fun ArtStudioDialog(
    state: GameState,
    aiBatchProgress: AiBatchProgress,
    initialTab: Int = 0, // 0=莉莉丝, 1=30英雄, 2=6战舰, 3=装备/套装
    onSaveCustomApiKey: (String) -> Unit,
    onUploadSingleArt: (artKey: String, uri: Uri) -> Unit,
    onBatchUploadArt: (uris: List<Uri>) -> Unit,
    onDeleteArt: (artKey: String) -> Unit,
    onRequestAiPortrait: suspend (artKey: String, prompt: String, aspectRatio: String) -> PortraitAiResult,
    onBatchGenerateCoreArt: () -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var pendingSingleKey by remember { mutableStateOf<String?>(null) }
    var generatingKey by remember { mutableStateOf<String?>(null) }
    var aiErrorModalData by remember { mutableStateOf<Pair<String, String>?>(null) }
    var aiErrorMessage by remember { mutableStateOf<String?>(null) }

    var apiKeyDraft by remember(state.customGeminiApiKey) { mutableStateOf(state.customGeminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    val hasResolvedKey = AiArtGenerator.resolveApiKey(state.customGeminiApiKey).isNotBlank()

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

    fun triggerAiDraw(title: String, artKey: String, prompt: String, aspectRatio: String = "3:4") {
        if (generatingKey != null || aiBatchProgress.active) return
        scope.launch {
            generatingKey = artKey
            val res = onRequestAiPortrait(artKey, prompt, aspectRatio)
            generatingKey = null
            when (res) {
                is PortraitAiResult.Success -> onShowToast("✨ AI 绘制完成：【$title】已永久写入立绘库并刷新！")
                is PortraitAiResult.Error -> {
                    aiErrorMessage = res.message
                    aiErrorModalData = title to res.promptToCopy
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
                .fillMaxHeight(0.90f),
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
                            text = "✦ AI 高清立绘工坊 · 永久资产库",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Imagen 3.0 / Gemini 2.5 双引擎直出 · 已存 ${state.customArtPaths.size} 张真图",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("art_studio_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭立绘工坊", tint = BrassBright)
                    }
                }

                // Gemini API Key Config Box
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianHull,
                    border = BorderStroke(1.dp, if (hasResolvedKey) CrtGreen.copy(alpha = 0.7f) else BrassGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Key, contentDescription = "API密钥", tint = BrassBright, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (hasResolvedKey) "Gemini API Key 已就绪（随时可一键生图）" else "填入 Gemini API Key 解锁一键 AI 生图",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasResolvedKey) CrtGreen else BrassBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = apiKeyDraft,
                                onValueChange = { apiKeyDraft = it },
                                placeholder = {
                                    Text(
                                        text = "输入 AIza...（本地加密持久化）",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                },
                                singleLine = true,
                                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showApiKey = !showApiKey }) {
                                        Icon(
                                            imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "切换显示密钥",
                                            tint = Parchment,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                textStyle = MaterialTheme.typography.labelMedium.copy(color = Parchment),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CrtGreen,
                                    unfocusedBorderColor = BrassDim,
                                    focusedContainerColor = IronPanel,
                                    unfocusedContainerColor = IronPanel
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("art_studio_api_key_input")
                            )
                            GothicActionButton(
                                text = "保存Key",
                                onClick = {
                                    onSaveCustomApiKey(apiKeyDraft.trim())
                                    onShowToast(if (apiKeyDraft.isBlank()) "已清空自定义 API Key" else "已保存 Gemini API Key！")
                                },
                                isCrt = true,
                                testTag = "art_studio_save_key_button",
                                modifier = Modifier.width(82.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Batch AI Generate Core Art + Local Multi-Upload Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF2C103A),
                        border = BorderStroke(1.dp, Color(0xFFFF4DA6)),
                        modifier = Modifier
                            .weight(1.25f)
                            .clickable(enabled = !aiBatchProgress.active && generatingKey == null) {
                                onBatchGenerateCoreArt()
                            }
                            .testTag("art_studio_batch_ai_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (aiBatchProgress.active) {
                                CircularProgressIndicator(
                                    color = Color(0xFFFF79C6),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = "批量生成", tint = Color(0xFFFF79C6), modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = if (aiBatchProgress.active) "正在绘制 ${aiBatchProgress.currentIndex}/${aiBatchProgress.totalCount}" else "✨ 一键批量生成核心立绘",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFA8DE),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (aiBatchProgress.active) aiBatchProgress.currentLabel else "莉莉丝+4金2红英雄+当前旗舰",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = IronPanel,
                        border = BorderStroke(1.dp, CrtGreen.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(0.85f)
                            .clickable {
                                batchPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("art_studio_batch_upload_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = "本地批量导入", tint = CrtGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Column {
                                Text("批量本地导入", style = MaterialTheme.typography.labelSmall, color = CrtGreen, fontWeight = FontWeight.Bold)
                                Text("按文件名自动绑定", style = MaterialTheme.typography.labelSmall, color = Parchment, maxLines = 1)
                            }
                        }
                    }
                }

                if (aiBatchProgress.active && aiBatchProgress.totalCount > 0) {
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { (aiBatchProgress.currentIndex.toFloat() / aiBatchProgress.totalCount).coerceIn(0f, 1f) },
                        color = Color(0xFFFF4DA6),
                        trackColor = ObsidianHull,
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                    )
                }

                Spacer(Modifier.height(8.dp))

                // 4 Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ClickableChip(
                        label = "♡莉莉丝",
                        selected = selectedTab == 0,
                        accent = Color(0xFFFF4DA6),
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(0.95f),
                        testTag = "art_studio_tab_lilith"
                    )
                    ClickableChip(
                        label = "30英雄",
                        selected = selectedTab == 1,
                        accent = BrassBright,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(0.95f),
                        testTag = "art_studio_tab_heroes"
                    )
                    ClickableChip(
                        label = "6战舰",
                        selected = selectedTab == 2,
                        accent = FrostCyan,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(0.9f),
                        testTag = "art_studio_tab_ships"
                    )
                    ClickableChip(
                        label = "装备/套装",
                        selected = selectedTab == 3,
                        accent = CrtGreen,
                        onClick = { selectedTab = 3 },
                        modifier = Modifier.weight(1.1f),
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
                                    isGenerating = generatingKey == PortraitPromptsData.LILITH_ART_KEY || aiBatchProgress.activeKey == PortraitPromptsData.LILITH_ART_KEY,
                                    previewFallback = {
                                        Box(
                                            modifier = Modifier.fillMaxSize().background(Color(0xFF280B3B)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("♡ 莉莉丝\n紫丝魅影", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF9A8D4))
                                        }
                                    },
                                    onUpload = {
                                        pendingSingleKey = PortraitPromptsData.LILITH_ART_KEY
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = {
                                        triggerAiDraw("靡音妖姬 · 莉莉丝", PortraitPromptsData.LILITH_ART_KEY, PortraitPromptsData.LILITH_PROMPT, "3:4")
                                    },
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
                                    isGenerating = generatingKey == key || aiBatchProgress.activeKey == key,
                                    previewFallback = {
                                        HeroPortraitArtwork(template = hero, modifier = Modifier.fillMaxSize())
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(hero.name, key, prompt, "3:4") },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(prompt))
                                        onShowToast("已复制【${hero.name}】英文生图 Prompt！")
                                    },
                                    onDelete = { onDeleteArt(key) }
                                )
                            }
                        }
                    }

                    2 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            itemsIndexed(ShipsData.allShips, key = { _, s -> s.id }) { _, ship ->
                                val key = ShipsData.artKeyForShip(ship.id)
                                val savedPath = state.customArtPaths[key]
                                val prompt = remember(ship.id) { PortraitPromptsData.promptForShip(ship) }
                                ArtSlotItemCard(
                                    title = "${ship.name}（${ship.shipClass.label}）",
                                    artKey = key,
                                    savedPath = savedPath,
                                    accentColor = ship.trimColor,
                                    isGenerating = generatingKey == key || aiBatchProgress.activeKey == key,
                                    previewFallback = {
                                        Box(
                                            modifier = Modifier.fillMaxSize().background(ship.hullColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ship.shipClass.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ship.trimColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(ship.name, key, prompt, "16:9") },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(prompt))
                                        onShowToast("已复制【${ship.name}】战舰概念图 Prompt！")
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
                            itemsIndexed(EquipSet.entries, key = { _, st -> "set_${st.name}" }) { _, eqSet ->
                                val key = "set_${eqSet.name.lowercase()}"
                                val savedPath = state.customArtPaths[key]
                                val prompt = remember(eqSet.name) { PortraitPromptsData.promptForEquipSet(eqSet) }
                                ArtSlotItemCard(
                                    title = "套装主题 · ${eqSet.displayName}",
                                    artKey = key,
                                    savedPath = savedPath,
                                    accentColor = eqSet.themeColor,
                                    isGenerating = generatingKey == key || aiBatchProgress.activeKey == key,
                                    previewFallback = {
                                        EquipmentArtCanvas(
                                            slot = EquipSlot.WEAPON,
                                            rarity = if (eqSet == EquipSet.CELESTIAL_PRISM) EquipRarity.PRISMATIC else EquipRarity.RED,
                                            set = eqSet,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(eqSet.displayName, key, prompt, "1:1") },
                                    onCopyPrompt = {
                                        clipboard.setText(AnnotatedString(prompt))
                                        onShowToast("已复制【${eqSet.displayName}】套装 Prompt！")
                                    },
                                    onDelete = { onDeleteArt(key) }
                                )
                            }
                            itemsIndexed(EquipSlot.entries, key = { _, s -> s.name }) { _, slot ->
                                val key = "gear_${slot.name.lowercase()}"
                                val savedPath = state.customArtPaths[key]
                                val prompt = remember(slot.name) { PortraitPromptsData.promptForSlot(slot) }
                                ArtSlotItemCard(
                                    title = "${slot.displayName}（${slot.mainStatLabel}）",
                                    artKey = key,
                                    savedPath = savedPath,
                                    accentColor = BrassBright,
                                    isGenerating = generatingKey == key || aiBatchProgress.activeKey == key,
                                    previewFallback = {
                                        EquipmentArtCanvas(
                                            slot = slot,
                                            rarity = EquipRarity.PRISMATIC,
                                            set = EquipSet.CELESTIAL_PRISM,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    },
                                    onUpload = {
                                        pendingSingleKey = key
                                        singlePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onAiDraw = { triggerAiDraw(slot.displayName, key, prompt, "1:1") },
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

    // Error Notice + Copyable Prompt Dialog
    aiErrorModalData?.let { (title, promptText) ->
        Dialog(onDismissRequest = { aiErrorModalData = null }) {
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
                        text = aiErrorMessage ?: "请检查上方 Gemini API Key，或复制英文 Prompt 外部生图后上传。",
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
                            onClick = { aiErrorModalData = null },
                            modifier = Modifier.weight(0.8f)
                        )
                        GothicActionButton(
                            text = "复制英文 Prompt",
                            onClick = {
                                clipboard.setText(AnnotatedString(promptText))
                                onShowToast("已复制【$title】英文 Prompt 到剪贴板！")
                                aiErrorModalData = null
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
    isGenerating: Boolean,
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
                if (isGenerating) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(ObsidianHull.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFF79C6), strokeWidth = 2.5.dp, modifier = Modifier.size(26.dp))
                    }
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
                    text = "键: $artKey · ${if (isGenerating) "AI 绘制中..." else if (cleanModel != null) "已绑定高清真图" else "默认高精渲染"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isGenerating) VoidPurple else if (cleanModel != null) CrtGreen else TextSecondary,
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
                        modifier = Modifier.weight(0.95f)
                    )
                    SmallStudioAction(
                        icon = Icons.Filled.AutoAwesome,
                        label = if (isGenerating) "生成中" else "✨AI生图",
                        tint = Color(0xFFFF79C6),
                        enabled = !isGenerating,
                        onClick = onAiDraw,
                        modifier = Modifier.weight(1.25f)
                    )
                    SmallStudioAction(
                        icon = Icons.Filled.ContentCopy,
                        label = "Prompt",
                        tint = CrtGreen,
                        onClick = onCopyPrompt,
                        modifier = Modifier.weight(1.0f)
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
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(ObsidianHull)
            .border(1.dp, tint.copy(alpha = if (enabled) 0.7f else 0.3f), RoundedCornerShape(4.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
