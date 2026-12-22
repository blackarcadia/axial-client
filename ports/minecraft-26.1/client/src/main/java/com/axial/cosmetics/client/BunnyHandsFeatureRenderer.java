package com.axial.cosmetics.client;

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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;

/** Both imported bunny gloves follow their player arm while playing the authored loop. */
public final class BunnyHandsFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final Identifier TEXTURE=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/bunny_hands.png");
    private final GlovesModel gloves=new GlovesModel();
    private static GlovesModel firstPersonGloves;
    public BunnyHandsFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){super(context);}
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch){
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview){if(!preview.accessories.contains(WardrobeAccessory.BUNNY_HANDS))return;}
        else {
            var world=Minecraft.getInstance().level;
            if(world==null||state.isInvisible||state.isSpectator||ItemSkinConflict.hidesCosmetics(state,WardrobeAccessory.BUNNY_HANDS.slots))return;
            var player=world.getEntity(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUUID()).contains(WardrobeAccessory.BUNNY_HANDS))return;
        }
        gloves.left.loadPose(getParentModel().leftArm.storePose());gloves.right.loadPose(getParentModel().rightArm.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(gloves,TEXTURE,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    /** Called with the vanilla hand matrices after its arm pose has been prepared. */
    public static void renderFirstPerson(PoseStack matrices,SubmitNodeCollector commands,int light,HumanoidArm side,ModelPart arm){
        var client=Minecraft.getInstance();
        var player=client.player;
        if(player==null||client.getCameraEntity()!=player||!client.options.getCameraType().isFirstPerson()
                ||player.isInvisible()||player.isSpectator())return;
        if(player instanceof IPlayerEntity emotePlayer&&emotePlayer.isPlayingEmote())return;
        if(!WardrobePreferences.accessoriesFor(player.getUUID()).contains(WardrobeAccessory.BUNNY_HANDS)
                ||ItemSkinConflict.hasSkin(player.getItemBySlot(EquipmentSlot.CHEST),EquipmentSlot.CHEST))return;
        if(firstPersonGloves==null)firstPersonGloves=new GlovesModel();
        float age=player.tickCount+client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var glove=firstPersonGloves.firstPersonArm(side,arm,age);
        commands.submitModelPart(glove,matrices,RenderTypes.entityCutout(TEXTURE),light,OverlayTexture.NO_OVERLAY,null);
    }

    static ModelPart model(){return BedrockCosmeticModel.bake("bunny_hands",Map.of(
            "bipedLeftArm",new BedrockCosmeticModel.Anchor("left",new BedrockCosmeticGeometry.Vec(5,2,0)),
            "bipedRightArm",new BedrockCosmeticModel.Anchor("right",new BedrockCosmeticGeometry.Vec(-5,2,0))),16,16);}
    static Map<String,ModelPart> bones(ModelPart root){
        var result=new HashMap<String,ModelPart>();result.put("left",root.getChild("left"));result.put("right",root.getChild("right"));
        for(var bone:BedrockCosmeticGeometry.load("bunny_hands"))result.put(bone.name(),result.get(bone.parent()==null?(bone.name().equals("bipedLeftArm")?"left":"right"):bone.parent()).getChild(bone.name()));
        return result;
    }
    static final class GlovesModel extends Model<AvatarRenderState> {
        final ModelPart left,right;final Map<String,ModelPart> bones;
        final ShoulderPetAnimation animation=new ShoulderPetAnimation("bunny_hands");
        GlovesModel(){super(model(),RenderTypes::entityCutout);left=root.getChild("left");right=root.getChild("right");bones=bones(root);}
        ModelPart firstPersonArm(HumanoidArm side,ModelPart arm,float age){
            ShoulderPetFeatureRenderer.animate(bones,animation,age/20f);
            var glove=side==HumanoidArm.LEFT?left:right;
            glove.loadPose(arm.storePose());
            return glove;
        }
        @Override public void setupAnim(AvatarRenderState state){ShoulderPetFeatureRenderer.animate(bones,animation,state.ageInTicks/20f);}
    }
}
