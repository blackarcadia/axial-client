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
import net.minecraft.util.Arm;
import net.minecraft.entity.EquipmentSlot;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;

/** Both imported bunny gloves follow their player arm while playing the authored loop. */
public final class BunnyHandsFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private static final Identifier TEXTURE=Identifier.of("axial_cosmetics","textures/entity/accessories/bunny_hands.png");
    private final GlovesModel gloves=new GlovesModel();
    private static GlovesModel firstPersonGloves;
    public BunnyHandsFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){super(context);}
    @Override public void render(MatrixStack matrices,VertexConsumerProvider commands,int light,PlayerEntityRenderState state,float yaw,float pitch){
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview){if(!preview.accessories.contains(WardrobeAccessory.BUNNY_HANDS))return;}
        else {
            var world=MinecraftClient.getInstance().world;
            if(world==null||state.invisible||state.spectator||ItemSkinConflict.hidesCosmetics(state,WardrobeAccessory.BUNNY_HANDS.slots))return;
            var player=world.getEntityById(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUuid()).contains(WardrobeAccessory.BUNNY_HANDS))return;
        }
        gloves.left.setTransform(getContextModel().leftArm.getTransform());gloves.right.setTransform(getContextModel().rightArm.getTransform());
        FeatureRenderer.render(gloves,TEXTURE,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    /** Called with the vanilla hand matrices after its arm pose has been prepared. */
    public static void renderFirstPerson(MatrixStack matrices,VertexConsumerProvider commands,int light,Arm side,ModelPart arm){
        var client=MinecraftClient.getInstance();
        var player=client.player;
        if(player==null||client.getCameraEntity()!=player||!client.options.getPerspective().isFirstPerson()
                ||player.isInvisible()||player.isSpectator())return;
        if(player instanceof IPlayerEntity emotePlayer&&emotePlayer.isPlayingEmote())return;
        if(!WardrobePreferences.accessoriesFor(player.getUuid()).contains(WardrobeAccessory.BUNNY_HANDS)
                ||ItemSkinConflict.hasSkin(player.getEquippedStack(EquipmentSlot.CHEST),EquipmentSlot.CHEST))return;
        if(firstPersonGloves==null)firstPersonGloves=new GlovesModel();
        float age=player.age+client.getRenderTickCounter().getTickDelta(false);
        var glove=firstPersonGloves.firstPersonArm(side,arm,age);
        glove.render(matrices,commands.getBuffer(RenderLayers.entityCutoutNoCull(TEXTURE)),light,OverlayTexture.DEFAULT_UV);
    }

    static ModelPart model(){return BedrockCosmeticModel.bake("bunny_hands",Map.of(
            "bipedLeftArm",new BedrockCosmeticModel.Anchor("left",new BedrockCosmeticGeometry.Vec(5,2,0)),
            "bipedRightArm",new BedrockCosmeticModel.Anchor("right",new BedrockCosmeticGeometry.Vec(-5,2,0))),16,16);}
    static Map<String,ModelPart> bones(ModelPart root){
        var result=new HashMap<String,ModelPart>();result.put("left",root.getChild("left"));result.put("right",root.getChild("right"));
        for(var bone:BedrockCosmeticGeometry.load("bunny_hands"))result.put(bone.name(),result.get(bone.parent()==null?(bone.name().equals("bipedLeftArm")?"left":"right"):bone.parent()).getChild(bone.name()));
        return result;
    }
    static final class GlovesModel extends Model<PlayerEntityRenderState> {
        final ModelPart left,right;final Map<String,ModelPart> bones;
        final ShoulderPetAnimation animation=new ShoulderPetAnimation("bunny_hands");
        GlovesModel(){super(model(),RenderLayers::entityCutoutNoCull);left=root.getChild("left");right=root.getChild("right");bones=bones(root);}
        ModelPart firstPersonArm(Arm side,ModelPart arm,float age){
            ShoulderPetFeatureRenderer.animate(bones,animation,age/20f);
            var glove=side==Arm.LEFT?left:right;
            glove.setTransform(arm.getTransform());
            return glove;
        }
        @Override public void setAngles(PlayerEntityRenderState state){ShoulderPetFeatureRenderer.animate(bones,animation,state.age/20f);}
    }
}
