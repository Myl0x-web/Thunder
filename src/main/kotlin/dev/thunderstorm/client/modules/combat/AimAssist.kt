package dev.thunderstorm.client.modules.combat

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.modules.settings.NumberSetting
import net.minecraft.entity.Entity
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.mob.HostileEntity
import net.minecraft.entity.passive.AnimalEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.math.MathHelper
import net.minecraft.util.math.Vec3d
import kotlin.math.atan2
import kotlin.math.sqrt

class AimAssist : Module("Aim Assist", Category.COMBAT, "Smooth aim assistance toward targets") {

    private val range = register(NumberSetting("Distance", 4.0, 1.0, 5.0, 0.1, "Aim range in blocks"))
    private val smoothness = register(NumberSetting("Smoothness", 20.0, 1.0, 50.0, 1.0, "Higher = slower turn"))
    private val bodyPart = register(ModeSetting("Body Part", "Chest", listOf("Head", "Chest", "Legs", "Pants", "Random"), "Target body part"))
    private val turnSpeed = register(NumberSetting("Turn Speed", 25.0, 1.0, 50.0, 1.0, "Max rotation speed"))
    private val targetPlayers = register(BooleanSetting("Players", true))
    private val targetMobs = register(BooleanSetting("Mobs", true))
    private val targetAnimals = register(BooleanSetting("Animals", false))

    private var currentTarget: LivingEntity? = null

    override fun onTick() {
        val player = mc.player ?: return
        val world = mc.world ?: return

        if (mc.currentScreen != null) return

        val targets = world.entities
            .filterIsInstance<LivingEntity>()
            .filter { it !== player && it.isAlive && player.distanceTo(it) <= range.value }
            .filter { entity ->
                when {
                    entity is PlayerEntity && targetPlayers.value -> true
                    entity is HostileEntity && targetMobs.value -> true
                    entity is AnimalEntity && targetAnimals.value -> true
                    else -> false
                }
            }
            .sortedBy { player.distanceTo(it) }

        currentTarget = targets.firstOrNull()

        val target = currentTarget ?: return

        val aimPoint = getAimPoint(target)
        val (neededYaw, neededPitch) = getRotations(player.eyePos, aimPoint)

        val currentYaw = player.yaw
        val currentPitch = player.pitch

        val yawDiff = MathHelper.wrapDegrees(neededYaw - currentYaw)
        val pitchDiff = neededPitch - currentPitch

        val smoothFactor = (smoothness.value / 50.0).coerceIn(0.02, 1.0)
        val maxDelta = turnSpeed.value * 0.15

        val deltaYaw = (yawDiff * smoothFactor).coerceIn(-maxDelta, maxDelta)
        val deltaPitch = (pitchDiff * smoothFactor).coerceIn(-maxDelta, maxDelta)

        player.yaw = currentYaw + deltaYaw.toFloat()
        player.pitch = (currentPitch + deltaPitch.toFloat()).coerceIn(-90f, 90f)
    }

    private fun getAimPoint(entity: LivingEntity): Vec3d {
        val box = entity.boundingBox
        val y = when (bodyPart.value) {
            "Head" -> box.maxY - 0.15
            "Chest" -> box.minY + (box.maxY - box.minY) * 0.7
            "Legs" -> box.minY + (box.maxY - box.minY) * 0.25
            "Pants" -> box.minY + (box.maxY - box.minY) * 0.4
            "Random" -> box.minY + (box.maxY - box.minY) * (0.3 + Math.random() * 0.5)
            else -> box.center.y
        }
        return Vec3d(box.center.x, y, box.center.z)
    }

    private fun getRotations(from: Vec3d, to: Vec3d): Pair<Float, Float> {
        val diff = to.subtract(from)
        val dist = sqrt(diff.x * diff.x + diff.z * diff.z)
        val yaw = Math.toDegrees(atan2(diff.z, diff.x)).toFloat() - 90f
        val pitch = -Math.toDegrees(atan2(diff.y, dist)).toFloat()
        return yaw to pitch
    }
}
