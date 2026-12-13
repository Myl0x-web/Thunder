package dev.thunderstorm.client.modules.settings

sealed class Setting<T>(
    val name: String,
    var value: T,
    val description: String = ""
) {
    fun set(newValue: T) {
        value = newValue
    }
}

class BooleanSetting(name: String, default: Boolean, description: String = "") : Setting<Boolean>(name, default, description)

class NumberSetting(
    name: String,
    default: Double,
    val min: Double,
    val max: Double,
    val step: Double = 0.1,
    description: String = ""
) : Setting<Double>(name, default, description) {
    fun getFloat(): Float = value.toFloat()
    fun getInt(): Int = value.toInt()
}

class ModeSetting(
    name: String,
    default: String,
    val modes: List<String>,
    description: String = ""
) : Setting<String>(name, default, description) {
    fun cycle() {
        val idx = modes.indexOf(value)
        value = modes[(idx + 1) % modes.size]
    }
}

class ColorSetting(
    name: String,
    default: Int = 0xFFFFFFFF.toInt(),
    description: String = ""
) : Setting<Int>(name, default, description)
