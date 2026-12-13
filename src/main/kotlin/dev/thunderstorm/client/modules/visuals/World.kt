package dev.thunderstorm.client.modules.visuals

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.modules.settings.NumberSetting

class World : Module("World", Category.VISUALS, "Change time, weather and fog") {
    val changeTime = register(BooleanSetting("Time", false))
    val timeMode = register(ModeSetting("Time Mode", "Night", listOf("Day", "Night", "Sunset", "Sunrise", "Midnight")))
    val changeWeather = register(BooleanSetting("Weather", false))
    val weatherMode = register(ModeSetting("Weather Mode", "Clear", listOf("Clear", "Rain", "Thunder", "Snow")))
    val fog = register(BooleanSetting("Fog", false))
    val fogDistance = register(NumberSetting("Fog Distance", 20.0, 1.0, 50.0, 1.0))
    val fogColor = register(ModeSetting("Fog Color", "White", listOf(
        "Red", "Green", "Blue", "Yellow", "Purple", "Cyan", "Orange", "Pink", "White", "Black"
    )))

    override fun onTick() {
        val world = mc.world ?: return
        if (changeTime.value) {
            val time = when (timeMode.value) {
                "Day" -> 1000L; "Night" -> 13000L; "Sunset" -> 12000L
                "Sunrise" -> 23000L; "Midnight" -> 18000L; else -> 1000L
            }
            world.setTime(time, time, false)
        }
        if (changeWeather.value) {
            when (weatherMode.value) {
                "Clear" -> { world.setRainGradient(0f); world.setThunderGradient(0f) }
                "Rain" -> { world.setRainGradient(1f); world.setThunderGradient(0f) }
                "Thunder" -> { world.setRainGradient(1f); world.setThunderGradient(1f) }
                "Snow" -> world.setRainGradient(1f)
            }
        }
    }
}
