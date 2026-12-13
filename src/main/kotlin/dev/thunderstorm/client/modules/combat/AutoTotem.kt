package dev.thunderstorm.client.modules.combat

import dev.thunderstorm.client.modules.Category
import dev.thunderstorm.client.modules.Module
import dev.thunderstorm.client.modules.settings.BooleanSetting
import dev.thunderstorm.client.modules.settings.NumberSetting
import dev.thunderstorm.client.util.InventoryUtils
import net.minecraft.item.Items
import net.minecraft.screen.slot.SlotActionType

class AutoTotem : Module("Auto Totem", Category.COMBAT, "Automatically equip totem when low HP") {

    private val toMainHand = register(BooleanSetting("Main Hand", false))
    private val toOffHand = register(BooleanSetting("Off Hand", true))
    private val healthThreshold = register(NumberSetting("HP Threshold", 8.0, 1.0, 20.0, 0.5, "Equip when health <= this"))

    private var lastSwap = 0L
    private val cooldown = 250L

    override fun onTick() {
        val player = mc.player ?: return
        if (mc.currentScreen != null) return
        if (System.currentTimeMillis() - lastSwap < cooldown) return

        val health = player.health + player.absorptionAmount
        if (health > healthThreshold.value) return

        val offHas = player.offHandStack.item == Items.TOTEM_OF_UNDYING
        val mainHas = player.mainHandStack.item == Items.TOTEM_OF_UNDYING

        if ((toOffHand.value && offHas) || (toMainHand.value && mainHas)) return

        val totemInvIndex = InventoryUtils.findItem(Items.TOTEM_OF_UNDYING)
        if (totemInvIndex == -1) return

        val manager = mc.interactionManager ?: return

        if (toOffHand.value && !offHas) {
            InventoryUtils.swapToOffhand(totemInvIndex)
            lastSwap = System.currentTimeMillis()
            return
        }

        if (toMainHand.value && !mainHas) {
            if (totemInvIndex in 0..8) {
                player.inventory.selectedSlot = totemInvIndex
            } else {
                val hotbarSlot = player.inventory.selectedSlot
                val screenSlot = InventoryUtils.invToSlot(totemInvIndex)
                manager.clickSlot(player.playerScreenHandler.syncId, screenSlot, hotbarSlot, SlotActionType.SWAP, player)
            }
            lastSwap = System.currentTimeMillis()
        }
    }
}
