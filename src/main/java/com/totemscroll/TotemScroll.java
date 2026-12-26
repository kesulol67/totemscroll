package com.totemscroll;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class TotemScroll implements ClientModInitializer {
    private int lastSlot = -1;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getNetworkHandler() == null || client.currentScreen != null) {
                lastSlot = -1;
                return;
            }
            int slot = client.player.getInventory().getSelectedSlot();
            if (lastSlot != -1 && slot != lastSlot) {
                ItemStack held = client.player.getInventory().getStack(slot);
                boolean offhandHasTotem = client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                if (held.isOf(Items.TOTEM_OF_UNDYING) && !offhandHasTotem) {
                    // Same packet the vanilla "swap offhand" key (F) sends
                    client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
                }
            }
            lastSlot = slot;
        });
    }
}
