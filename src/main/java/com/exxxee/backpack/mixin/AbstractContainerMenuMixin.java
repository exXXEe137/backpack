package com.exxxee.backpack.mixin;

import com.exxxee.backpack.Inventory.menu.QuickMove;
import com.exxxee.backpack.api.IBackpackHost;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {

    @ModifyExpressionValue(
            method = "doClick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack backpack$afterQuickMove(ItemStack moved, @Local(argsOnly = true, ordinal = 0) int slotIndex, @Local(argsOnly = true) Player player) {
        AbstractContainerMenu host = (AbstractContainerMenu) (Object) this;
        // 结果槽（合成/烧炼产物）在背包塞不下时溢出进当前打开的模块
        if (moved.isEmpty() && slotIndex >= 0 && slotIndex < host.slots.size()) {
            QuickMove.offerResultToModule(host, player, slotIndex);
        }
        if (moved.isEmpty() || slotIndex < 0 || slotIndex >= host.slots.size() || !ItemStack.isSameItem(host.slots.get(slotIndex).getItem(), moved)) {
            QuickMove.offerPlayerInventoryRemainder(host, player, slotIndex);
        }
        return moved;
    }

    /**
     * 委托模式下的落点闸门：{@link QuickMove#delegateToHost} 把影子槽顶到
     * 宿主玩家区起点 P 后调用 quickMoveStack，此处拒绝任何「目标区间落在
     * 玩家区」的移动，使物品只能进宿主加工槽；进不去就留在影子槽（由
     * 调用方收回），绝不落 inventory。
     */
    @Inject(method = "moveItemStackTo", at = @At("HEAD"), cancellable = true)
    private void backpack$blockPlayerRegion(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection, CallbackInfoReturnable<Boolean> cir) {
        if (QuickMove.guardActive() && startIndex >= QuickMove.guardStart()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"), cancellable = true)
    private void backpack$stashCarriedOnRemoved(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!player.isAlive() || serverPlayer.hasDisconnected()) return;   
        IBackpackHost host = (IBackpackHost) player;
        if (host.getBackpackMenus().isEmpty()) return;                    
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        ItemStack carried = self.getCarried();
        if (carried.isEmpty()) return;
        host.backpack$setCarriedStash(carried.copy());
        self.setCarried(ItemStack.EMPTY);
        ci.cancel();                                                       
    }
}
