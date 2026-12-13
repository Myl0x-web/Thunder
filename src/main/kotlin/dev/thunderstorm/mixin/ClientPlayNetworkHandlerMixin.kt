package dev.thunderstorm.mixin

import net.minecraft.client.network.ClientPlayNetworkHandler
import org.spongepowered.asm.mixin.Mixin

@Mixin(ClientPlayNetworkHandler::class)
class ClientPlayNetworkHandlerMixin
