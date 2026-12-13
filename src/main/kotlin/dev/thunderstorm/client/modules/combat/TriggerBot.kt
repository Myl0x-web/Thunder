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
import net.minecraft.item.AxeItem
import net.minecraft.item.Items
import net.minecraft.util.Hand
import net.minecraft.util.hit.EntityHitResult
import net.minecraft.util.hit.HitResult

class TriggerBot : Module("Trigger Bot", Category.COMBAT, "Automatically attacks when crosshair is on target") {

    private val mode = register(ModeSetting("Mode", "Combo", listOf("Crit", "Combo", "Click"), "Attack mode"))
    private val range = register(NumberSetting("Attack Distance", 3.0, 1.0, 5.0, 0.1))
    private val onlyJump = register(BooleanSetting("Only on Jump", false, "Crit mode: attack only while jumping"))
    private val throughWalls = register(BooleanSetting("Through Walls", false))
    private val breakShield = register(BooleanSetting("Break Shield", true, "Use axe to break shield then switch back"))
    private val targetPlayers = register(BooleanSetting("Players", true))
    private val targetMobs = register(BooleanSetting("Mobs", true))
    private val targetAnimals = register(BooleanSetting("Animals", false))

    // Combo specific
    private val firstHitRange = register(NumberSetting("First Hit Dist", 3.5, 1.0, 5.0, 0.1))
    private val letHitYou = register(BooleanSetting("Let Target Hit You", false))
    private val strafe = register(BooleanSetting("Auto Strafe", false, "Move side to side while attacking"))

    private var lastAttackTime = 0L
    private var originalSlot = -1
    private var shieldBreakPhase = 0

    override fun onTick() {
        val player = mc.player ?: return
        if (mc.currentScreen != null) return

        val hit = mc.crosshairTarget
        if (hit == null || hit.type != HitResult.Type.ENTITY) return

        val entity = (hit as EntityHitResult).entity
        if (entity !is LivingEntity || !entity.isAlive) return
        if (player.distanceTo(entity) > range.value) return

        if (!isValidTarget(entity)) return

        when (mode.value) {
            "Crit" -> handleCrit(player, entity)
            "Combo" -> handleCombo(player, entity)
            "Click" -> handleClick(player, entity)
        }
    }

    private fun isValidTarget(entity: LivingEntity): Boolean {
        return when {
            entity is PlayerEntity && targetPlayers.value -> true
            entity is HostileEntity && targetMobs.value -> true
            entity is AnimalEntity && targetAnimals.value -> true
            else -> false
        }
    }

    private fun handleCrit(player: net.minecraft.client.network.ClientPlayerEntity, target: LivingEntity) {
        if (onlyJump.value && player.isOnGround) return
        if (!throughWalls.value && !player.canSee(target)) return

        if (breakShield.value && target is PlayerEntity && target.isBlocking) {
            tryBreakShield(player)
            return
        }

        if (player.getAttackCooldownProgress(0.5f) >= 0.9f) {
            mc.interactionManager?.attackEntity(player, target)
            player.swingHand(Hand.MAIN_HAND)
            lastAttackTime = System.currentTimeMillis()
        }
    }

    private fun handleCombo(player: net.minecraft.client.network.ClientPlayerEntity, target: LivingEntity) {
        if (player.distanceTo(target) > firstHitRange.value && lastAttackTime == 0L) return

        if (strafe.value) {
            // Simple left-right strafe
            val time = System.currentTimeMillis() / 300
            if (time % 2 == 0L) {
            } else {
            }
        }

        if (player.getAttackCooldownProgress(0.5f) >= 0.85f) {
            mc.interactionManager?.attackEntity(player, target)
            player.swingHand(Hand.MAIN_HAND)
            lastAttackTime = System.currentTimeMillis()
        }
    }

    private fun handleClick(player: net.minecraft.client.network.ClientPlayerEntity, target: LivingEntity) {
        // Fast click style
        if (System.currentTimeMillis() - lastAttackTime > 50) {
            mc.interactionManager?.attackEntity(player, target)
            player.swingHand(Hand.MAIN_HAND)
            lastAttackTime = System.currentTimeMillis()
        }
    }

    private fun tryBreakShield(player: net.minecraft.client.network.ClientPlayerEntity) {
        val inv = player.inventory
        var axeSlot = -1
        for (i in 0 until 9) {
            val stack = inv.getStack(i)
            if (stack.item is AxeItem) {
                axeSlot = i
                break
            }
        }
        if (axeSlot == -1) return

        if (originalSlot == -1) originalSlot = inv.selectedSlot
        inv.selectedSlot = axeSlot

        // Attack to break
        val hit = mc.crosshairTarget
        if (hit is EntityHitResult) {
            mc.interactionManager?.attackEntity(player, hit.entity)
            player.swingHand(Hand.MAIN_HAND)
        }

        // Restore after short delay logic simplified
        if (System.currentTimeMillis() - lastAttackTime > 200) {
            inv.selectedSlot = originalSlot
            originalSlot = -1
        }
    }
}
