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

/** The imported backpack follows the torso and occupies its independent Backpack slot. */
public final class BackpackFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final BackpackModel pack;
    public BackpackFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){this(context,WardrobeAccessory.SACK_OF_PRESENTS);}
    private BackpackFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context,WardrobeAccessory accessory){super(context);this.accessory=accessory;pack=new BackpackModel(accessory.id);texture=Identifier.of("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");}
    public static BackpackFeatureRenderer snowFeathers(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new BackpackFeatureRenderer(context,WardrobeAccessory.SNOW_FEATHERS);}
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
        pack.body.setTransform(getContextModel().body.getTransform());
        FeatureRenderer.render(pack,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("sack_of_presents");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedBody",
            new BedrockCosmeticModel.Anchor("body",new BedrockCosmeticGeometry.Vec(0,0,0))),id.equals("snow_feathers")?32:64,id.equals("snow_feathers")?32:64);}
    private static final class BackpackModel extends Model<PlayerEntityRenderState> {
        final ModelPart body;
        final Map<String,ModelPart> bones=new java.util.HashMap<>();
        final ShoulderPetAnimation animation;
        BackpackModel(String id){super(model(id),RenderLayers::entityCutoutNoCull);body=root.getChild("body");
            bones.put("body",body);
            for(var bone:BedrockCosmeticGeometry.load(id))bones.put(bone.name(),bones.get(bone.parent()==null?"body":bone.parent()).getChild(bone.name()));
            animation=id.equals("snow_feathers")?new ShoulderPetAnimation(id):null;
        }
        @Override public void setAngles(PlayerEntityRenderState state){if(animation!=null)ShoulderPetFeatureRenderer.animate(bones,animation,state.age/20f);}
    }
}
