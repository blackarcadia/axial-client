package com.axial.cosmetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Imported sneaker bones retain their authored rotations under each animated player leg. */
public final class WhiteKicksFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final KicksModel kicks;
    public WhiteKicksFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){this(context,WardrobeAccessory.WHITE_KICKS);}
    public static WhiteKicksFeatureRenderer whiteSneakers(RenderLayerParent<AvatarRenderState,PlayerModel> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.WHITE_SNEAKERS);
    }
    public static WhiteKicksFeatureRenderer korgie(RenderLayerParent<AvatarRenderState,PlayerModel> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.KORGIE);
    }
    public static WhiteKicksFeatureRenderer blackSneakers(RenderLayerParent<AvatarRenderState,PlayerModel> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.BLACK_SNEAKERS);
    }
    public static WhiteKicksFeatureRenderer bunnySlipper(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.BUNNY_SLIPPER);}
    public static WhiteKicksFeatureRenderer yuletideBoots(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.YULETIDE_BOOTS);}
    public static WhiteKicksFeatureRenderer winterBoots(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.WINTER_BOOTS);}
    public static WhiteKicksFeatureRenderer flippers(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.FLIPPERS);}
    public static WhiteKicksFeatureRenderer santaBoots(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.SANTA_BOOTS);}
    private WhiteKicksFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;
        texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
        kicks=new KicksModel(accessory.id);
    }
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch){
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=Minecraft.getInstance().level;
            if(world==null||state.isInvisible||state.isSpectator||ItemSkinConflict.hidesCosmetics(state,accessory.slots))return;
            var player=world.getEntity(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUUID()).contains(accessory))return;
        }
        kicks.left.loadPose(getParentModel().leftLeg.storePose());kicks.right.loadPose(getParentModel().rightLeg.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(kicks,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    private static final class KicksModel extends Model<AvatarRenderState> {
        final ModelPart left,right;
        KicksModel(String id){super(model(id),RenderTypes::entityCutout);left=root.getChild("left");right=root.getChild("right");}
        @Override public void setupAnim(AvatarRenderState state){}
    }
    static ModelPart model(){return model("white_kicks");}
    static ModelPart model(String id){
        return BedrockCosmeticModel.bake(id,Map.of(
                "bipedLeftLeg",new BedrockCosmeticModel.Anchor("left",new BedrockCosmeticGeometry.Vec(2,12,0)),
                "bipedRightLeg",new BedrockCosmeticModel.Anchor("right",new BedrockCosmeticGeometry.Vec(-2,12,0))),(id.equals("korgie")||id.equals("bunny_slipper"))?16:32,(id.equals("korgie")||id.equals("bunny_slipper"))?16:32);
    }
}
