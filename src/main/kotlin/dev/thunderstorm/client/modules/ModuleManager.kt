package dev.thunderstorm.client.modules

import dev.thunderstorm.client.modules.combat.*
import dev.thunderstorm.client.modules.movement.AutoSprint
import dev.thunderstorm.client.modules.movement.NoSlow
import dev.thunderstorm.client.modules.visuals.ESP
import dev.thunderstorm.client.modules.visuals.Particles
import dev.thunderstorm.client.modules.visuals.World
import net.minecraft.client.MinecraftClient
import org.lwjgl.glfw.GLFW

object ModuleManager {
    val modules = mutableListOf<Module>()

    fun init() {
        // Combat
        modules += AimAssist()
        modules += TriggerBot()
        modules += AutoTotem()
        modules += AutoSwap()

        // Movement
        modules += AutoSprint()
        modules += NoSlow()

        // Visuals
        modules += Particles()
        modules += World()
        modules += ESP()

        // ArrayList is always on via renderer
    }

    fun getByCategory(category: Category): List<Module> =
        modules.filter { it.category == category }

    fun getByName(name: String): Module? =
        modules.find { it.name.equals(name, ignoreCase = true) }

    fun onTick(client: MinecraftClient) {
        // Keybind handling
        modules.forEach { module ->
            if (module.keyBind != GLFW.GLFW_KEY_UNKNOWN) {
                // Simple press detection handled in GUI / separate key system
            }
            if (module.enabled) {
                module.onTick()
            }
        }
    }
}
