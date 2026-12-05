package com.exxxee.backpack.mixin;

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;

    // 创造服务端不变量：inventoryMenu.carried 恒空（光标是纯客户端概念）。
    // backpack 的 windowCreativeSlot 会往它写值（侧窗光标防丢）；当玩家随后把物品
    // 放进原版格子（走 SetCreativeModeSlot）时，客户端光标已清，服务端这份就是残留。
    // 在格子写入后、broadcastChanges 前清掉，残留既不会被广播推回客户端，
    // 也不会被 stash/restore 搬进下一个菜单。侧窗移动防丢的写 carried 不走这条路，不受影响。
    @Inject(
            method = "handleSetCreativeModeSlot",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/InventoryMenu;broadcastChanges()V")
    )
    private void backpack$clearResidualCarried(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        this.player.inventoryMenu.setCarried(ItemStack.EMPTY);
    }
}
