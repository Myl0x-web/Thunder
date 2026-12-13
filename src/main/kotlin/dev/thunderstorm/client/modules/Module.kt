package dev.thunderstorm.client.modules

import dev.thunderstorm.client.modules.settings.Setting
import net.minecraft.client.MinecraftClient
import org.lwjgl.glfw.GLFW

abstract class Module(
    val name: String,
    val category: Category,
    val description: String = ""
) {
    var enabled = false
        private set

    var keyBind: Int = GLFW.GLFW_KEY_UNKNOWN
    val settings = mutableListOf<Setting<*>>()

    protected val mc: MinecraftClient
        get() = MinecraftClient.getInstance()

    fun toggle() {
        if (enabled) disable() else enable()
    }

    fun enable() {
        if (enabled) return
        enabled = true
        onEnable()
    }

    fun disable() {
        if (!enabled) return
        enabled = false
        onDisable()
    }

    open fun onEnable() {}
    open fun onDisable() {}
    open fun onTick() {}
    open fun onRender() {}

    protected fun <T : Setting<*>> register(setting: T): T {
        settings.add(setting)
        return setting
    }
}
