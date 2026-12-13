package dev.thunderstorm.client.util

import net.minecraft.client.MinecraftClient
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.screen.slot.SlotActionType

object InventoryUtils {

    private val mc get() = MinecraftClient.getInstance()

    fun findItem(item: Item, hotbarOnly: Boolean = false): Int {
        val player = mc.player ?: return -1
        val inv = player.inventory
        val end = if (hotbarOnly) 9 else 36
        for (i in 0 until end) {
            if (inv.getStack(i).item == item) return i
        }
        return -1
    }

    fun findItemInHotbar(item: Item): Int = findItem(item, true)

    fun swapToHotbar(slot: Int) {
        val player = mc.player ?: return
        if (slot in 0..8) {
            player.inventory.selectedSlot = slot
        }
    }

    /** Convert inventory index (0-35) to screen handler slot id */
    fun invToSlot(invIndex: Int): Int {
        return when {
            invIndex in 0..8 -> invIndex + 36   // hotbar
            invIndex in 9..35 -> invIndex        // main inv
            else -> -1
        }
    }

    fun swapToOffhand(invIndex: Int) {
        val player = mc.player ?: return
        val manager = mc.interactionManager ?: return
        val slot = invToSlot(invIndex)
        if (slot == -1) return
        // 40 = offhand in player screen handler
        manager.clickSlot(player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, player)
    }

    fun getStack(invIndex: Int): ItemStack {
        val player = mc.player ?: return ItemStack.EMPTY
        return player.inventory.getStack(invIndex)
    }
}
