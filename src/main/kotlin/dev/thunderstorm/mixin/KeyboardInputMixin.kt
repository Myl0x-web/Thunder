package dev.thunderstorm.mixin

import net.minecraft.client.input.KeyboardInput
import org.spongepowered.asm.mixin.Mixin

@Mixin(KeyboardInput::class)
class KeyboardInputMixin
