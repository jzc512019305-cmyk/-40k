package com.example.game.data

import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate

/**
 * Result & progress models plus high-precision English art prompts for:
 * - Lilith (Gothic Dark-Fantasy Velvet Siren Empress)
 * - All 30 Heroes
 * - All 6 Cathedral Space Warships
 * - All 8 Equipment Slots & 4 Signature Equipment Sets
 */
sealed interface PortraitAiResult {
    data class Success(val savedPath: String) : PortraitAiResult
    data class Error(val message: String, val promptToCopy: String) : PortraitAiResult
}

data class AiBatchProgress(
    val active: Boolean = false,
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val currentLabel: String = "",
    val activeKey: String? = null
)

object PortraitPromptsData {

    const val LILITH_ART_KEY = "lilith"

    const val LILITH_PROMPT: String =
        "Masterpiece dark gothic dark-fantasy sci-fi anime illustration, 2.5D semi-realistic painterly style, voluptuous gothic dark-fantasy siren empress Lilith of the Void Bazaar in ornate plum velvet and filigree rose-gold imperial armor gown, high jeweled collar, flowing silver-violet hair, delicate amethyst crystal horns, holding a glowing golden wax-sealed pact scroll, mischievous alluring aristocratic smile, luminous magenta eyes, floating crimson rose petals and golden stardust in a dark cathedral vault, dramatic volumetric rim lighting, ultra detailed, 8k artstation"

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
        val uniqueCue = when (template.id) {
            "valdor" -> "colossal gilded emperor guardian with twin seraph wings and flaming colossal power greatsword"
            "cassius" -> "frost-crowned imperial primarch admiral in glacier-steel baroque armor summoning crystalline ice storms"
            "lanbo" -> "scarred berserker rogue blade-master dual-wielding glowing crimson serrated chain-blades with lightning sparks"
            "seraphina" -> "radiant battle-sister saintess with white hair, golden flame wings, and holy plasma flamer"
            "cawlton" -> "towering mechanical arch-magos with emerald plasma cannon, brass spider-arms, and glowing green halo"
            "gore" -> "hulking chained executioner in dark crimson spiked plate wielding a massive motorized chain-hook cleaver"
            else -> "wielding ${template.weaponName}"
        }
        return "Masterpiece dark gothic space opera character portrait, painterly oil and digital concept art, half-body vertical tarot framing, ${template.name} (${template.title}), $factionStyle, $uniqueCue, $rarityStyle, dark obsidian background with volumetric dust and gothic arches, ultra crisp face and metallic armor texture, 8k artstation"
    }

    fun promptForShip(ship: ShipSpec): String {
        val classVisual = when (ship.id) {
            "rust_raider" -> "weathered gothic iron void-frigate warship with scarred steel hull, brass aquila prow, glowing cyan plasma thrusters, industrial tractor crane"
            "swift_hound" -> "sleek predatory dark-steel interceptor frigate with razor armored prow, twin emerald thrusters, glowing cyan target optics"
            "cog_explorer" -> "mechanicus crimson-and-brass cathedral explorer frigate adorned with massive cogwheel hull ornaments, emerald plasma coils, relic cranes"
            "dauntless_cruiser" -> "massive gothic space cruiser with multi-tier cathedral spires, broadside macro-cannon batteries, twin glowing orange plasma drives, gilded ram prow"
            "templar_cruiser" -> "imperial crusade battle-cruiser draped in crimson cathedral banners, towering gothic bell-towers, glowing stained-glass hull windows"
            "celestial_glory" -> "colossal 12-kilometer golden cathedral space battleship flagship, dazzling gilded baroque spires, gigantic twin-winged aquila prow, triple plasma beam emitters, radiant golden energy halo in deep starlight"
            else -> "gothic cathedral space warship with gilded brass prow and plasma engines"
        }
        return "Epic dark gothic sci-fi space opera warship concept art, dramatic side-three-quarter angle floating in deep obsidian void nebula, $classVisual, volumetric starlight rim glow, crisp metallic paneling, 8k cinematic painting"
    }

    fun promptForSlot(slot: EquipSlot): String {
        return "Dark gothic sci-fi RPG game icon illustration of ${slot.displayName} (${slot.name.lowercase()}), ornate gilded brass and obsidian ceramite relic with glowing runic crystal core, centered on dark velvet background, dramatic rim lighting, ultra detailed painterly game asset"
    }

    fun promptForEquipSet(set: EquipSet): String {
        val motif = when (set) {
            EquipSet.IRON_SANCTUARY -> "deep cobalt steel and gilded gold imperial sanctuary armor set adorned with twin-winged aquila emblems and glowing cyan force shields"
            EquipSet.BLOOD_CARNAGE -> "obsidian black and molten lava crimson spiked berserker armor set wrapped in heavy chains, serrated chain-blades, and burning skulls"
            EquipSet.MACHINE_OVERDRIVE -> "dark crimson tech-priest robes with ornate brass cogwheels, glowing emerald plasma tubes, bionic servo-claws, and circuit halos"
            EquipSet.CELESTIAL_PRISM -> "sacred platinum-white and radiant gold celestial primarch armor set infused with rainbow prismatic crystal cores and seraph light wings"
        }
        return "Dark gothic sci-fi RPG legendary equipment set showcase, $motif, ornate baroque metallic craftsmanship, dramatic studio rim lighting on dark obsidian background, 8k painterly game art"
    }
}
