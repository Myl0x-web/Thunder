package dev.thunderstorm.client.modules.combat

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.ModeSetting
import dev.thunderstorm.client.util.InventoryUtils
import net.minecraft.item.Items
import net.minecraft.screen.slot.SlotActionType

class AutoSwap : Module("Auto Swap", Category.COMBAT, "Quick swap between useful items") {

    private val firstItem = register(ModeSetting("First Swap", "Totem", listOf("Totem", "Head", "Shield")))
    private val secondItem = register(ModeSetting("Second Swap", "Shield", listOf("Totem", "Head", "Shield")))
    private val toMain = register(BooleanSetting("To Main Hand", true))
    private val toOff = register(BooleanSetting("To Off Hand", false))

    private var lastSwapTime = 0L
    private var phase = 0

    fun performSwap() {
        val player = mc.player ?: return
        if (System.currentTimeMillis() - lastSwapTime < 150) return

        val targetMode = if (phase == 0) firstItem.value else secondItem.value
        phase = 1 - phase

        val item = when (targetMode) {
            "Totem" -> Items.TOTEM_OF_UNDYING
            "Head" -> Items.PLAYER_HEAD
            "Shield" -> Items.SHIELD
            else -> return
        }

        val invIndex = InventoryUtils.findItem(item)
        if (invIndex == -1) return
        val manager = mc.interactionManager ?: return

        if (toOff.value) {
            InventoryUtils.swapToOffhand(invIndex)
        } else if (toMain.value) {
            if (invIndex in 0..8) {
                player.inventory.selectedSlot = invIndex
            } else {
                val hotbar = player.inventory.selectedSlot
                val screenSlot = InventoryUtils.invToSlot(invIndex)
                manager.clickSlot(player.playerScreenHandler.syncId, screenSlot, hotbar, SlotActionType.SWAP, player)
            }
        }
        lastSwapTime = System.currentTimeMillis()
    }

    override fun onTick() {
        // Keybind driven
    }
}
