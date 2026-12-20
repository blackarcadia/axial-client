package com.axial.cosmetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** The supplied Bedrock cubes, attached to the native animated player arms. */
public final class SwimBandsFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final Identifier TEXTURE=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/swim_bands.png");
    private final BandsModel bands=new BandsModel();
    public SwimBandsFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){super(context);}
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch){
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(WardrobeAccessory.SWIM_BANDS))return;
        } else {
            var world=Minecraft.getInstance().level;
            if(world==null||state.isInvisible||state.isSpectator||ItemSkinConflict.hidesCosmetics(state,WardrobeAccessory.SWIM_BANDS.slots))return;
            var player=world.getEntity(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUUID()).contains(WardrobeAccessory.SWIM_BANDS))return;
        }
        bands.left.loadPose(getParentModel().leftArm.storePose());bands.right.loadPose(getParentModel().rightArm.storePose());
        // This argument is the ARGB tint; white preserves the supplied texture colours.
        RenderLayer.coloredCutoutModelCopyLayerRender(bands,TEXTURE,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    private static final class BandsModel extends Model<AvatarRenderState> {
        final ModelPart left,right;
        BandsModel(){super(model(),RenderTypes::entityCutout);left=root.getChild("left");right=root.getChild("right");}
        @Override public void setupAnim(AvatarRenderState state){}
        private static ModelPart model(){
            var data=new MeshDefinition();
            // Original geometry: left [3,18,-3], right [-9,18,-3], each 6x3x6.
            data.getRoot().addOrReplaceChild("left",CubeListBuilder.create().texOffs(0,0).addBox(-2,1,-3,6,3,6),PartPose.offset(5,2,0));
            data.getRoot().addOrReplaceChild("right",CubeListBuilder.create().texOffs(0,0).addBox(-4,1,-3,6,3,6),PartPose.offset(-5,2,0));
            return LayerDefinition.create(data,32,32).bakeRoot();
        }
    }
}
