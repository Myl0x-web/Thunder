package dev.thunderstorm.client.render

import dev.thunderstorm.client.modules.ModuleManager
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext

object ArrayListRenderer {

    fun render(context: DrawContext) {
        val mc = MinecraftClient.getInstance()
        val tr = mc.textRenderer
        val enabled = ModuleManager.modules.filter { it.enabled }.sortedByDescending { it.name.length }

        var y = 4
        enabled.forEachIndexed { index, module ->
            val text = module.name
            val width = tr.getWidth(text)
            val x = mc.window.scaledWidth - width - 6

            // Gradient-ish background
            context.fill(x - 4, y - 1, mc.window.scaledWidth - 2, y + 11, 0xAA0A0A12.toInt())
            context.fill(x - 4, y - 1, x - 2, y + 11, 0xFF00E5FF.toInt())

            val color = rainbow(index * 30)
            context.drawText(tr, text, x, y, color, true)
            y += 12
        }
    }

    private fun rainbow(delay: Int): Int {
        var state = Math.ceil((System.currentTimeMillis() + delay) / 20.0).toInt() % 360
        return java.awt.Color.HSBtoRGB(state / 360f, 0.8f, 1f)
    }
}
