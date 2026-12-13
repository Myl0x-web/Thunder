package dev.thunderstorm.client.modules.movement

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.NumberSetting

class NoSlow : Module("NoSlow", Category.MOVEMENT, "Reduce or remove slowdown from items and water") {

    val food = register(BooleanSetting("Food", true, "No slow while eating"))
    val water = register(BooleanSetting("Water", true, "No slow in water"))
    val speed = register(NumberSetting("Bypass Speed", 15.0, 1.0, 30.0, 1.0, "Higher = less slowdown"))
}
