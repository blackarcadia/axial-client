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

/** A torso anchored companion that floats above the shoulder rather than swinging with the arm. */
public final class ShoulderPetFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final PetModel pet;
    public ShoulderPetFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){this(context,WardrobeAccessory.PINK_SLIME);}
    private ShoulderPetFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;pet=new PetModel(accessory.id);
        texture=Identifier.of("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
    }
    public static ShoulderPetFeatureRenderer greenSlime(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.GREEN_SLIME);}
    public static ShoulderPetFeatureRenderer redSlime(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.RED_SLIME);}
    public static ShoulderPetFeatureRenderer blueSlime(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.BLUE_SLIME);}
    public static ShoulderPetFeatureRenderer ghostlyGhost(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.GHOSTLY_GHOST);}
    public static ShoulderPetFeatureRenderer pookles(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.POOKLES);}
    public static ShoulderPetFeatureRenderer ufo(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.UFO);}
    public static ShoulderPetFeatureRenderer whiteGhost(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.WHITE_GHOST);}
    public static ShoulderPetFeatureRenderer snowmansGoldenPot(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new ShoulderPetFeatureRenderer(context,WardrobeAccessory.SNOWMANS_GOLDEN_POT);}
    @Override public void render(MatrixStack matrices,VertexConsumerProvider commands,int light,PlayerEntityRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=MinecraftClient.getInstance().world;
            if(world==null||state.invisible||state.spectator)return;
            var player=world.getEntityById(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUuid()).contains(accessory))return;
        }
        pet.body.setTransform(getContextModel().body.getTransform());
        FeatureRenderer.render(pet,texture,matrices,commands,light,state,0xFFFFFFFF,0);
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
            var part=bones.get(name);part.resetTransform();var pose=animation.sample(name,seconds);
            part.pivotX+=pose.position().x();part.pivotY-=pose.position().y();part.pivotZ+=pose.position().z();
            var r=BedrockCosmeticGeometry.rotation(pose.rotation());part.pitch+=r.x();part.yaw+=r.y();part.roll+=r.z();
            // Keep collapsed blink planes invertible for the renderer’s normal matrix.
            part.xScale=renderScale(pose.scale().x());part.yScale=renderScale(pose.scale().y());part.zScale=renderScale(pose.scale().z());
        }
    }
    private static float renderScale(float value){return value==0?0.00001f:value;}
    private static final class PetModel extends Model<PlayerEntityRenderState> {
        private final ShoulderPetAnimation animation;
        private final Map<String,ModelPart> bones;
        final ModelPart body;
        PetModel(String id){super(model(id),RenderLayers::entityCutoutNoCull);body=root.getChild("torso");bones=bones(root,id);animation=new ShoulderPetAnimation(id);}
        @Override public void setAngles(PlayerEntityRenderState state){animate(bones,animation,state.age/20f);}
    }
}
