package dev.thunderstorm.client.render

import dev.thunderstorm.client.modules.ModuleManager
import dev.thunderstorm.client.modules.visuals.ESP
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.player.PlayerEntity

object ESPRenderer {
    fun init() {}
    fun renderHud(context: DrawContext) {
        val esp = ModuleManager.getByName("ESP") as? ESP ?: return
        if (!esp.enabled) return
        val mc = MinecraftClient.getInstance()
        val player = mc.player ?: return
        val world = mc.world ?: return
        val tr = mc.textRenderer
        val range = esp.range.value
        var y = 40
        for (entity in world.entities) {
            if (entity !is LivingEntity || !entity.isAlive || entity === player) continue
            if (esp.playersOnly.value && entity !is PlayerEntity) continue
            val dist = player.distanceTo(entity).toDouble()
            if (dist > range) continue
            val hp = if (esp.showHealth.value) " ${"%.1f".format(entity.health)}" else ""
            context.drawText(tr, "[${"%.1f".format(dist)}] ${entity.name.string}$hp", 4, y, 0xFFFF5555.toInt(), true)
            y += 11
            if (y > mc.window.scaledHeight - 20) break
        }
    }
}
