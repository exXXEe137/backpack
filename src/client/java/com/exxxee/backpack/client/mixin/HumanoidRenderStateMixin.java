package com.exxxee.backpack.client.mixin;

import com.exxxee.backpack.api.IBackpackRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HumanoidRenderState.class)
public abstract class HumanoidRenderStateMixin implements IBackpackRenderState {

    @Shadow public ItemStack chestEquipment;

    @Override public void setChestItem(ItemStack stack) {
        this.chestEquipment = stack;
    }
}
