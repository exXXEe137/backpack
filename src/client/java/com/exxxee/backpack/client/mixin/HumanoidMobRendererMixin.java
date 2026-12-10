package com.exxxee.backpack.client.mixin;

import com.exxxee.backpack.api.IBackpackRenderState;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {

    /**
     * 原版在本方法里用 getEquipmentIfRenderable 过滤装备，背架无 Equippable.assetId 会被换成 EMPTY。
     * 尾部把胸甲槽里的背架真值写回，BackpackShelfLayer 才拿得到。
     * 原版 HumanoidArmorLayer.renderArmorPiece 自己会再判一次 shouldRender，无 assetId 直接返回，不会重复渲染。
     */
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void backpack$restoreShelf(LivingEntity entity, HumanoidRenderState state, float partialTick, ItemModelResolver itemModelResolver, CallbackInfo ci) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(BackpackItems.BACKPACK_SHELF) && state instanceof IBackpackRenderState inject) {
            inject.setChestItem(chest.copy());
        }
    }
}
