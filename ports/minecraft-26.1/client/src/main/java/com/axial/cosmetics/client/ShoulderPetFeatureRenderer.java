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

/** A torso anchored companion that floats above the shoulder rather than swinging with the arm. */
public final class ShoulderPetFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final PetModel pet;
    public ShoulderPetFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){this(context,WardrobeAccessory.PINK_SLIME);}
    private ShoulderPetFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;pet=new PetModel(accessory.id);
        texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
    }
    public static ShoulderPetFeatureRenderer greenSlime(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.GREEN_SLIME);}
    public static ShoulderPetFeatureRenderer redSlime(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.RED_SLIME);}
    public static ShoulderPetFeatureRenderer blueSlime(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.BLUE_SLIME);}
    public static ShoulderPetFeatureRenderer ghostlyGhost(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.GHOSTLY_GHOST);}
    public static ShoulderPetFeatureRenderer pookles(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.POOKLES);}
    public static ShoulderPetFeatureRenderer ufo(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.UFO);}
    public static ShoulderPetFeatureRenderer whiteGhost(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.WHITE_GHOST);}
    public static ShoulderPetFeatureRenderer snowmansGoldenPot(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.SNOWMANS_GOLDEN_POT);}
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=Minecraft.getInstance().level;
            if(world==null||state.isInvisible||state.isSpectator)return;
            var player=world.getEntity(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUUID()).contains(accessory))return;
        }
        pet.body.loadPose(getParentModel().body.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(pet,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("pink_slime");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of(id.endsWith("_slime")?"body2":id.equals("ufo")?"spinnybottom2":id.equals("white_ghost")?"root":id.equals("snowmans_golden_pot")?"bone2":"body",
            new BedrockCosmeticModel.Anchor("torso",new BedrockCosmeticGeometry.Vec(0,0,0))),switch(id){case "ghostly_ghost","pink_slime","green_slime","red_slime","blue_slime"->64;case "pookles"->96;default->32;},id.endsWith("_slime")?64:(id.equals("ufo")||id.equals("white_ghost")||id.equals("snowmans_golden_pot"))?32:8);}
    static Map<String,ModelPart> bones(ModelPart root,String id) {
        var result=new HashMap<String,ModelPart>();result.put("torso",root.getChild("torso"));
        for(var bone:BedrockCosmeticGeometry.load(id))result.put(bone.name(),result.get(bone.parent()==null?"torso":bone.parent()).getChild(bone.name()));
        return result;
    }
    static void animate(Map<String,ModelPart> bones,ShoulderPetAnimation animation,float seconds) {
        for(var name:animation.boneNames()) {
            var part=bones.get(name);part.resetPose();var pose=animation.sample(name,seconds);
            part.x+=pose.position().x();part.y-=pose.position().y();part.z+=pose.position().z();
            var r=BedrockCosmeticGeometry.rotation(pose.rotation());part.xRot+=r.x();part.yRot+=r.y();part.zRot+=r.z();
            // Keep collapsed blink planes invertible for the renderer’s normal matrix.
            part.xScale=renderScale(pose.scale().x());part.yScale=renderScale(pose.scale().y());part.zScale=renderScale(pose.scale().z());
        }
    }
    private static float renderScale(float value){return value==0?0.00001f:value;}
    private static final class PetModel extends Model<AvatarRenderState> {
        private final ShoulderPetAnimation animation;
        private final Map<String,ModelPart> bones;
        final ModelPart body;
        PetModel(String id){super(model(id),RenderTypes::entityCutout);body=root.getChild("torso");bones=bones(root,id);animation=new ShoulderPetAnimation(id);}
        @Override public void setupAnim(AvatarRenderState state){animate(bones,animation,state.ageInTicks/20f);}
    }
}
