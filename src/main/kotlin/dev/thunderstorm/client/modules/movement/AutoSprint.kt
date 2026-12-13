package dev.thunderstorm.client.modules.movement

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting

class AutoSprint : Module("Auto Sprint", Category.MOVEMENT, "Automatically sprint when moving") {

    private val disableInWater = register(BooleanSetting("Disable in Water", true))
    private val slowOnHit = register(BooleanSetting("Slow on Hit", false))

    override fun onTick() {
        val player = mc.player ?: return
        if (mc.currentScreen != null) return

        if (disableInWater.value && player.isTouchingWater) {
            player.isSprinting = false
            return
        }

        if (slowOnHit.value && player.hurtTime > 0) {
            player.isSprinting = false
            return
        }

        if (player.forwardSpeed > 0 && !player.isSneaking && !player.horizontalCollision) {
            player.isSprinting = true
        }
    }
}
