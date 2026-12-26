package com.totemscroll.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Shadow protected Slot focusedSlot;

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void totemscroll$scroll(double mouseX, double mouseY, double horizontal, double vertical,
                                    CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (vertical == 0 || client.player == null || client.interactionManager == null) return;
        // Creative inventory numbers its slots differently
        if (client.player.isInCreativeMode()) return;
        if (focusedSlot == null || !focusedSlot.getStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        // Ignore an open cursor item
        if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) return;

        PlayerInventory inventory = client.player.getInventory();
        boolean inPlayerInventory = focusedSlot.inventory == inventory;
        if (inPlayerInventory && focusedSlot.getIndex() == PlayerInventory.OFF_HAND_SLOT) return;

        int target = -1;
        if (!client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            target = PlayerInventory.OFF_HAND_SLOT;
        } else if (!(inPlayerInventory && focusedSlot.getIndex() < 9)) {
            for (int i = 0; i < 9; i++) {
                if (inventory.getStack(i).isEmpty()) {
                    target = i;
                    break;
                }
            }
        }
        if (target == -1) return;

        client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId,
            focusedSlot.id, target, SlotActionType.SWAP, client.player);
        cir.setReturnValue(true);
    }
}
