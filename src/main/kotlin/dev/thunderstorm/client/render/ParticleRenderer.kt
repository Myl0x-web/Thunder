package dev.thunderstorm.client.render

import dev.thunderstorm.client.modules.ModuleManager
import dev.thunderstorm.client.modules.visuals.Particles
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.util.math.Vec3d
import kotlin.random.Random

object ParticleRenderer {
    var active = false
    private val particles = mutableListOf<Particle>()

    data class Particle(
        var x: Double,
        var y: Double,
        var vx: Double,
        var vy: Double,
        var life: Int,
        val maxLife: Int,
        val type: String,
        val color: Int
    )

    fun spawn(x: Double, y: Double, type: String, color: Int, count: Int) {
        repeat(count) {
            particles += Particle(
                x + Random.nextDouble(-10.0, 10.0),
                y + Random.nextDouble(-5.0, 5.0),
                Random.nextDouble(-1.5, 1.5),
                Random.nextDouble(-2.0, -0.5),
                40 + Random.nextInt(30),
                70,
                type,
                color
            )
        }
    }

    fun render(context: DrawContext, tickDelta: Float) {
        if (!active) return
        val module = ModuleManager.getByName("Particles") as? Particles ?: return
        if (!module.enabled) return

        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.05 // gravity
            p.life--

            if (p.life <= 0) {
                iterator.remove()
                continue
            }

            val alpha = (p.life.toFloat() / p.maxLife * 255).toInt().coerceIn(0, 255)
            val col = (alpha shl 24) or (p.color and 0x00FFFFFF)

            when (p.type) {
                "Heart", "Snowflake", "Circle" -> {
                    context.fill(p.x.toInt(), p.y.toInt(), p.x.toInt() + 3, p.y.toInt() + 3, col)
                }
                else -> {
                    context.fill(p.x.toInt(), p.y.toInt(), p.x.toInt() + 2, p.y.toInt() + 2, col)
                }
            }
        }
    }
}
