package com.exxxee.backpack.mixin;

import com.exxxee.backpack.api.IBackpackHost;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.OptionalInt;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "doCloseContainer", at = @At("TAIL"))
    private void backpack$restoreCarriedOnClose(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        IBackpackHost host = (IBackpackHost) self;
        if (host.getBackpackMenus().isEmpty()) return;
        ItemStack stash = host.backpack$getCarriedStash();
        if (!stash.isEmpty()) {
            self.containerMenu.setCarried(stash.copy());
            host.backpack$setCarriedStash(ItemStack.EMPTY);
        }
    }

    @Inject(method = "openMenu", at = @At("TAIL"))
    private void backpack$restoreCarriedOnOpen(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        IBackpackHost host = (IBackpackHost) self;
        if (host.getBackpackMenus().isEmpty()) return;
        ItemStack stash = host.backpack$getCarriedStash();
        if (!stash.isEmpty()) {
            self.containerMenu.setCarried(stash.copy());
            host.backpack$setCarriedStash(ItemStack.EMPTY);
        } else if (self.containerMenu != self.inventoryMenu && self.containerMenu.getCarried().isEmpty()) {
            ItemStack invCarried = self.inventoryMenu.getCarried();
            if (!invCarried.isEmpty()) {
                self.containerMenu.setCarried(invCarried.copy());
                self.inventoryMenu.setCarried(ItemStack.EMPTY);
            }
        }
    }
}
