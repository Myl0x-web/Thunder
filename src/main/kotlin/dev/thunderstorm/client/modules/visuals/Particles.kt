package dev.thunderstorm.client.modules.visuals

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.modules.settings.NumberSetting
import dev.thunderstorm.client.render.ParticleRenderer

class Particles : Module("Particles", Category.VISUALS, "Custom particle effects") {

    val particleType = register(ModeSetting("Type", "Heart", listOf(
        "Snowflake", "Circle", "Square", "Cube", "Lightning", "Heart", "Bone"
    )))
    val amount = register(NumberSetting("Amount", 10.0, 1.0, 50.0, 1.0))
    val onTotemPop = register(BooleanSetting("On Totem Pop", true))
    val onWalk = register(BooleanSetting("On Walk", false))
    val onHit = register(BooleanSetting("On Hit", true))
    val onShieldBreak = register(BooleanSetting("On Shield Break", true))
    val onEat = register(BooleanSetting("On Eat", false))
    val color1 = register(ModeSetting("Color 1", "Red", listOf(
        "Red", "Green", "Blue", "Yellow", "Purple", "Cyan", "Orange", "Pink",
        "White", "Black", "Lime", "Magenta", "Gold", "Sky", "Crimson", "Violet",
        "Aqua", "Coral", "Mint", "Rose"
    )))
    val rainbow = register(BooleanSetting("Rainbow / Fade", true))
    val color2 = register(ModeSetting("Color 2", "Purple", listOf(
        "Red", "Green", "Blue", "Yellow", "Purple", "Cyan", "Orange", "Pink",
        "White", "Black", "Lime", "Magenta", "Gold", "Sky", "Crimson", "Violet",
        "Aqua", "Coral", "Mint", "Rose"
    )))

    override fun onEnable() {
        ParticleRenderer.active = true
    }

    override fun onDisable() {
        ParticleRenderer.active = false
    }
}
