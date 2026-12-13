package dev.thunderstorm.client

import dev.thunderstorm.client.gui.ClickGuiScreen
import dev.thunderstorm.client.modules.ModuleManager
import dev.thunderstorm.client.modules.combat.AutoSwap
import dev.thunderstorm.client.render.ArrayListRenderer
import dev.thunderstorm.client.render.ESPRenderer
import dev.thunderstorm.client.render.ParticleRenderer
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.MinecraftClient
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import org.lwjgl.glfw.GLFW

object ThunderStormClient : ClientModInitializer {
    lateinit var openGuiKey: KeyBinding
    private val pressedKeys = mutableSetOf<Int>()

    override fun onInitializeClient() {
        ModuleManager.init()
        ESPRenderer.init()
        openGuiKey = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "key.thunderstorm.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
            )
        )
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(ClickGuiScreen())
            }
            handleModuleKeybinds(client)
            ModuleManager.onTick(client)
        }
        HudRenderCallback.EVENT.register { context, _ ->
            ArrayListRenderer.render(context)
            ParticleRenderer.render(context, 0f)
            ESPRenderer.renderHud(context)
        }
        dev.thunderstorm.ThunderStorm.LOGGER.info("ThunderStorm ready")
    }

    private fun handleModuleKeybinds(client: MinecraftClient) {
        if (client.currentScreen != null) return
        val window = client.window.handle
        ModuleManager.modules.forEach { module ->
            val key = module.keyBind
            if (key == GLFW.GLFW_KEY_UNKNOWN) return@forEach
            val isDown = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS
            val wasDown = pressedKeys.contains(key)
            if (isDown && !wasDown) {
                if (module.name == "Auto Swap") (module as? AutoSwap)?.performSwap()
                else module.toggle()
            }
            if (isDown) pressedKeys.add(key) else pressedKeys.remove(key)
        }
    }
}
