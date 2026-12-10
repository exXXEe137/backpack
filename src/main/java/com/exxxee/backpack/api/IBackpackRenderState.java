package com.exxxee.backpack.api;

import net.minecraft.world.item.ItemStack;

/**
 * 渲染状态 duck 接口。
 *
 * 原版 HumanoidMobRenderer.getEquipmentIfRenderable 只放行 Equippable.assetId 存在的装备，
 * 背架没有盔甲材质 asset，chestEquipment 会被填成 ItemStack.EMPTY，BackpackShelfLayer 因此读不到背架。
 * 由 HumanoidRenderStateMixin 实现，HumanoidMobRendererMixin 在 extractHumanoidRenderState 尾部写回真值。
 */
public interface IBackpackRenderState {

    void setChestItem(ItemStack stack);
}
