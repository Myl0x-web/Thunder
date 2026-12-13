package dev.thunderstorm.mixin

import dev.thunderstorm.client.modules.ModuleManager
import dev.thunderstorm.client.modules.movement.NoSlow
import net.minecraft.client.network.ClientPlayerEntity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(ClientPlayerEntity::class)
abstract class ClientPlayerEntityMixin {
    @Inject(method = ["tickMovement"], at = [At("HEAD")])
    private fun onTickMovement(ci: CallbackInfo) {
        val noSlow = ModuleManager.getByName("NoSlow") as? NoSlow ?: return
        if (!noSlow.enabled) return
        val self = this as ClientPlayerEntity
        val factor = noSlow.speed.value / 30.0
        if (noSlow.food.value && self.isUsingItem) {
            val vel = self.velocity
            self.setVelocity(vel.x * (1.0 + 0.028 * factor), vel.y, vel.z * (1.0 + 0.028 * factor))
        }
        if (noSlow.water.value && self.isTouchingWater) {
            val vel = self.velocity
            self.setVelocity(vel.x * (1.0 + 0.035 * factor), vel.y, vel.z * (1.0 + 0.035 * factor))
        }
    }
}
