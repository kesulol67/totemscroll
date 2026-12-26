package com.totemscroll;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class TotemScroll implements ClientModInitializer {
    private int lastSlot = -1;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.interactionManager == null || client.currentScreen != null) {
                lastSlot = -1;
                return;
            }
            int slot = client.player.getInventory().getSelectedSlot();
            if (lastSlot != -1 && slot != lastSlot) {
                ItemStack held = client.player.getInventory().getStack(slot);
                boolean offhandHasTotem = client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                if (held.isOf(Items.TOTEM_OF_UNDYING) && !offhandHasTotem) {
                    // Name the totem's exact slot, so a late hotbar update can't swap the wrong item.
                    // Hotbar slots 0-8 are 36-44 on the player screen; button 40 is the offhand.
                    client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId,
                        36 + slot, 40, SlotActionType.SWAP, client.player);
                }
            }
            lastSlot = slot;
        });
    }
}
