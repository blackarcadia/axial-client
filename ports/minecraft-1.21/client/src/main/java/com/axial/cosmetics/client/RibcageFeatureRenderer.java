package com.axial.cosmetics.client;

import java.util.Map;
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

/** Supplied rib geometry follows the native animated torso independently of shoes. */
public final class RibcageFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final RibModel ribs;
    public RibcageFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){this(context,WardrobeAccessory.RIBCAGE);}
    private RibcageFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context,WardrobeAccessory accessory){super(context);this.accessory=accessory;ribs=new RibModel(accessory.id);texture=Identifier.of("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");}
    public static RibcageFeatureRenderer steggy(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new RibcageFeatureRenderer(context,WardrobeAccessory.STEGGY);}
    @Override public void render(MatrixStack matrices,VertexConsumerProvider commands,int light,PlayerEntityRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=MinecraftClient.getInstance().world;
            if(world==null||state.invisible||state.spectator||ItemSkinConflict.hidesCosmetics(state,accessory.slots))return;
            var player=world.getEntityById(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUuid()).contains(accessory))return;
        }
        ribs.body.setTransform(getContextModel().body.getTransform());
        FeatureRenderer.render(ribs,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("ribcage");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedBody",
            new BedrockCosmeticModel.Anchor("body",new BedrockCosmeticGeometry.Vec(0,0,0))));}
    static Map<String,ModelPart> bones(ModelPart root,String id){
        var result=new java.util.HashMap<String,ModelPart>();result.put("body",root.getChild("body"));
        for(var bone:BedrockCosmeticGeometry.load(id))result.put(bone.name(),result.get(bone.parent()==null?"body":bone.parent()).getChild(bone.name()));
        return result;
    }
    private static final class RibModel extends Model<PlayerEntityRenderState> {
        final ModelPart body;
        final ShoulderPetAnimation animation;
        final Map<String,ModelPart> bones;
        RibModel(String id){super(model(id),RenderLayers::entityCutoutNoCull);body=root.getChild("body");
            animation=id.equals("steggy")?new ShoulderPetAnimation(id):null;bones=animation==null?Map.of():bones(root,id);
        }
        @Override public void setAngles(PlayerEntityRenderState state){if(animation!=null)ShoulderPetFeatureRenderer.animate(bones,animation,state.age/20f);}
    }
}
