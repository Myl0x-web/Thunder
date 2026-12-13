package dev.thunderstorm.client.modules.visuals

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.modules.settings.NumberSetting

class ESP : Module("ESP", Category.VISUALS, "See entities through walls") {

    val style = register(ModeSetting("Style", "Box", listOf("Box", "Square", "Skeleton")))
    val range = register(NumberSetting("Range", 50.0, 1.0, 50.0, 1.0))
    val colorMode = register(ModeSetting("Color", "Red", listOf(
        "Red", "Green", "Blue", "Yellow", "Purple", "Cyan", "Orange", "Pink",
        "White", "Black", "Lime", "Magenta", "Gold", "Sky", "Crimson", "Violet",
        "Aqua", "Coral", "Mint", "Rose"
    )))
    val showHealth = register(BooleanSetting("Show HP", true))
    val showArmor = register(BooleanSetting("Show Armor", true))
    val playersOnly = register(BooleanSetting("Players Only", true))
}
