package com.exxxee.backpack.mixin;

import com.exxxee.backpack.container.BackpackOverflow;
import com.exxxee.backpack.container.BackpackRecipeSupport;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void backpack$overflow(final int slot, final ItemStack stack, final CallbackInfoReturnable<Boolean> cir) {
        if (stack.isEmpty() || slot >= 0) return;

        Inventory inventory = (Inventory) (Object) this;
        Player player = inventory.player;
        if (player == null || player.level().isClientSide()) return;

        if (inventory.getSlotWithRemainingSpace(stack) != -1) return;
        if (inventory.getFreeSlot() != -1) return;

        if (BackpackOverflow.insert(player, stack)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "fillStackedContents(Lnet/minecraft/world/entity/player/StackedItemContents;)V", at = @At("TAIL"))
    private void backpack$accountModules(final StackedItemContents contents, final CallbackInfo ci) {
        BackpackRecipeSupport.account(((Inventory) (Object) this).player, contents);
    }
}
