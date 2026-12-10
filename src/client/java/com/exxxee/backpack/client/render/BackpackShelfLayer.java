package com.exxxee.backpack.client.render;

import com.exxxee.backpack.Datacomponent.BackpackDataComponents;
import com.exxxee.backpack.Datacomponent.ShelfModulesData;
import com.exxxee.backpack.item.BackpackItems;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class BackpackShelfLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
   private static final Identifier SHELF_TEXTURE = Identifier.fromNamespaceAndPath("exxxeebackpack", "textures/entity/backpack_shelf.png");
   private static final Identifier MODULE_TEXTURE = Identifier.fromNamespaceAndPath("exxxeebackpack", "textures/entity/backpack_module.png");
   private final BackpackShelfModel shelf;
   private final BackpackModuleModel module;

   public BackpackShelfLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
      super(parent);
      this.shelf = new BackpackShelfModel(context.bakeLayer(BackpackShelfModel.LAYER_LOCATION));
      this.module = new BackpackModuleModel(context.bakeLayer(BackpackModuleModel.LAYER_LOCATION));
   }

   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
      ItemStack chest = state.chestEquipment;
      if (chest.is(BackpackItems.BACKPACK_SHELF)) {
         ModelPart body = ((PlayerModel)this.getParentModel()).body;
         this.shelf.setupAnim(state);
         poseStack.pushPose();
         body.translateAndRotate(poseStack);
         poseStack.translate(0.0F, -0.875F, 0.125F);
         collector.submitModel(this.shelf, state, poseStack, SHELF_TEXTURE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, (ModelFeatureRenderer.CrumblingOverlay)null);
         List<ItemStack> modules = chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY).list();
         ModelPart[] mounts = new ModelPart[]{this.shelf.module0, this.shelf.module1, this.shelf.module2, this.shelf.module3};

         for(int i = 0; i < mounts.length; ++i) {
            if (i < modules.size() && !((ItemStack)modules.get(i)).isEmpty()) {
               poseStack.pushPose();
               this.shelf.bone.translateAndRotate(poseStack);
               mounts[i].translateAndRotate(poseStack);
               this.module.setupAnim(state);
               collector.submitModel(this.module, state, poseStack, MODULE_TEXTURE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, (ModelFeatureRenderer.CrumblingOverlay)null);
               poseStack.popPose();
            }
         }

         poseStack.popPose();
      }
   }
}
