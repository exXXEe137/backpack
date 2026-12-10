package com.exxxee.backpack.client;

import com.exxxee.backpack.client.network.ClientNetWorking;
import com.exxxee.backpack.client.render.BackpackModuleModel;
import com.exxxee.backpack.client.render.BackpackShelfLayer;
import com.exxxee.backpack.client.render.BackpackShelfModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityType;

public class ExxxeeBackpackClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientNetWorking.register();
		ModelLayerRegistry.registerModelLayer(BackpackShelfModel.LAYER_LOCATION, BackpackShelfModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(BackpackModuleModel.LAYER_LOCATION, BackpackModuleModel::createBodyLayer);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (type == EntityType.PLAYER) {
				helper.register(new BackpackShelfLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) renderer, context));
			}
		});
	}
}
