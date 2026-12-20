package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.*;
import com.axial.compat.FeatureRenderer;
import com.axial.compat.Model;
import com.axial.compat.RenderLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import com.axial.compat.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Imported sneaker bones retain their authored rotations under each animated player leg. */
public final class WhiteKicksFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final KicksModel kicks;
    public WhiteKicksFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){this(context,WardrobeAccessory.WHITE_KICKS);}
    public static WhiteKicksFeatureRenderer whiteSneakers(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.WHITE_SNEAKERS);
    }
    public static WhiteKicksFeatureRenderer korgie(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.KORGIE);
    }
    public static WhiteKicksFeatureRenderer blackSneakers(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){
        return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.BLACK_SNEAKERS);
    }
    public static WhiteKicksFeatureRenderer bunnySlipper(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.BUNNY_SLIPPER);}
    public static WhiteKicksFeatureRenderer yuletideBoots(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.YULETIDE_BOOTS);}
    public static WhiteKicksFeatureRenderer winterBoots(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.WINTER_BOOTS);}
    public static WhiteKicksFeatureRenderer flippers(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.FLIPPERS);}
    public static WhiteKicksFeatureRenderer santaBoots(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new WhiteKicksFeatureRenderer(context,WardrobeAccessory.SANTA_BOOTS);}
    private WhiteKicksFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;
        texture=Identifier.of("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
        kicks=new KicksModel(accessory.id);
    }
    @Override public void render(MatrixStack matrices,VertexConsumerProvider commands,int light,PlayerEntityRenderState state,float yaw,float pitch){
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=MinecraftClient.getInstance().world;
            if(world==null||state.invisible||state.spectator||ItemSkinConflict.hidesCosmetics(state,accessory.slots))return;
            var player=world.getEntityById(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUuid()).contains(accessory))return;
        }
        kicks.left.setTransform(getContextModel().leftLeg.getTransform());kicks.right.setTransform(getContextModel().rightLeg.getTransform());
        FeatureRenderer.render(kicks,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    private static final class KicksModel extends Model<PlayerEntityRenderState> {
        final ModelPart left,right;
        KicksModel(String id){super(model(id),RenderLayers::entityCutoutNoCull);left=root.getChild("left");right=root.getChild("right");}
        @Override public void setAngles(PlayerEntityRenderState state){}
    }
    static ModelPart model(){return model("white_kicks");}
    static ModelPart model(String id){
        return BedrockCosmeticModel.bake(id,Map.of(
                "bipedLeftLeg",new BedrockCosmeticModel.Anchor("left",new BedrockCosmeticGeometry.Vec(2,12,0)),
                "bipedRightLeg",new BedrockCosmeticModel.Anchor("right",new BedrockCosmeticGeometry.Vec(-2,12,0))),(id.equals("korgie")||id.equals("bunny_slipper"))?16:32,(id.equals("korgie")||id.equals("bunny_slipper"))?16:32);
    }
}
