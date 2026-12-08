package com.example.game.data

import com.example.game.model.EquipSlot
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate

/**
 * Curated dark-gothic painterly English prompts for Lilith, all 30 Heroes, and 8 Equipment Slots.
 * Plus a clean PortraitAiRepository interface so direct AI generation can be wired via Firebase AI Logic
 * if enabled, while gracefully surfacing a friendly notice & one-tap prompt copy when unprovisioned.
 */
sealed interface PortraitAiResult {
    data class Success(val savedPath: String) : PortraitAiResult
    data class RequiresSetup(val message: String, val promptToCopy: String) : PortraitAiResult
}

interface PortraitAiRepository {
    suspend fun generatePortrait(artKey: String, prompt: String): PortraitAiResult
}

class UnprovisionedPortraitAiRepository : PortraitAiRepository {
    override suspend fun generatePortrait(artKey: String, prompt: String): PortraitAiResult {
        return PortraitAiResult.RequiresSetup(
            message = "当前未启用 Firebase AI Logic 生图服务。您已可直接复制下方高质量暗黑哥特厚涂英文 Prompt，在外部生图后一键拖入/上传至【立绘工坊】即可永久保存！",
            promptToCopy = prompt
        )
    }
}

object PortraitPromptsData {

    const val LILITH_ART_KEY = "lilith"

    const val LILITH_PROMPT: String =
        "Masterpiece dark gothic sci-fi anime illustration, 2.5D semi-realistic painterly style, half-body portrait of Lilith the Velvet Temptress of the Void Bazaar, alluring glamorous aristocratic dark fantasy noblewoman with flowing silver-violet hair, ornate amethyst crystal horns, high-collar plum velvet and filigree rose-gold corset gown with sheer glowing runic lace sleeves, holding a glowing golden wax-sealed pact scroll, mischievous seductive smile, luminous magenta eyes, floating rose petals and golden stardust particles, dark cathedral arch lighting, dramatic rim light, ultra detailed, 8k artstation"

    fun promptForHero(template: HeroTemplate): String {
        val rarityStyle = when (template.rarity) {
            HeroRarity.RED -> "mythic primarch aura, radiant crimson and molten gold cathedral halo, breathtaking legendary centerpiece"
            HeroRarity.GOLD -> "heroic golden imperial filigree, glowing sacred brass rim lighting, epic commander presence"
            HeroRarity.PURPLE -> "mystic amethyst gothic atmosphere, ornate etched armor plates, dramatic chiaroscuro"
            HeroRarity.BLUE -> "veteran grimdark sci-fi trooper, weathered steel armor, cold plasma glow"
            HeroRarity.GREEN -> "gritty void-ship crew specialist, industrial riveted armor, emerald CRT terminal glow"
        }
        val factionStyle = when (template.faction.name) {
            "ASTAR_GUARD" -> "massive gothic power armor with oversized sculpted pauldrons, purity seals, imperial steel and brass"
            "COG_CONCLAVE" -> "crimson hooded tech-adept robes, brass mechanical servo-arms, glowing emerald bionic optics"
            "FLAME_OATH" -> "battle-sister ornate black-and-gold cathedral armor, silver halo, sacred brazier flames"
            "IMPERIAL_GUARD" -> "trench-worn void navy greatcoat, armored cuirass, weathered military insignia"
            else -> "extravagant rogue merchant captain velvet cloak, gilded baroque armor, ancient void relics"
        }
        return "Masterpiece dark gothic space opera character portrait, painterly oil and digital illustration, half-body vertical tarot framing, ${template.name} (${template.title}), $factionStyle, wielding ${template.weaponName}, $rarityStyle, dark obsidian background with volumetric dust and gothic arches, ultra crisp face and armor texture, 8k concept art"
    }

    fun promptForSlot(slot: EquipSlot): String {
        return "Dark gothic sci-fi RPG game icon illustration of ${slot.displayName} (${slot.name.lowercase()}), ornate gilded brass and obsidian ceramite relic with glowing runic crystal core, centered on dark velvet background, dramatic rim lighting, ultra detailed painterly game asset"
    }
}
