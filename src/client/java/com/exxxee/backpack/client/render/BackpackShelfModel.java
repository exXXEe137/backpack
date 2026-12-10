package com.exxxee.backpack.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class BackpackShelfModel extends EntityModel<AvatarRenderState> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("exxxeebackpack", "backpack_shelf"), "main");
   public final ModelPart bone;
   public final ModelPart module0;
   public final ModelPart module1;
   public final ModelPart module2;
   public final ModelPart module3;

   public BackpackShelfModel(ModelPart root) {
      super(root);
      this.bone = root.getChild("bone");
      this.module0 = this.bone.getChild("module0");
      this.module1 = this.bone.getChild("module1");
      this.module2 = this.bone.getChild("module2");
      this.module3 = this.bone.getChild("module3");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, 0.0F, 8.0F, 11.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(2.0F, -11.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(2.0F, -2.0F, 4.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-4.0F, -2.0F, 4.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-4.0F, -11.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 12).addBox(-4.0F, 0.0F, 1.0F, 8.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 17).addBox(-4.0F, -3.0F, 4.0F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 17).addBox(-4.0F, -1.0F, 4.0F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
      bone.addOrReplaceChild("module0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 1.0F));
      bone.addOrReplaceChild("module1", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, 1.0F));
      bone.addOrReplaceChild("module2", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 1.0F));
      bone.addOrReplaceChild("module3", CubeListBuilder.create(), PartPose.offset(0.0F, -9.0F, 1.0F));
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void setupAnim(AvatarRenderState state) {
   }
}
