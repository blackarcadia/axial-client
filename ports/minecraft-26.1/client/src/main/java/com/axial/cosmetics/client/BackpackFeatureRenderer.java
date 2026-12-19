package com.axial.cosmetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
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

/** The imported backpack follows the torso and occupies its independent Backpack slot. */
public final class BackpackFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final BackpackModel pack;
    public BackpackFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){this(context,WardrobeAccessory.SACK_OF_PRESENTS);}
    private BackpackFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context,WardrobeAccessory accessory){super(context);this.accessory=accessory;pack=new BackpackModel(accessory.id);texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");}
    public static BackpackFeatureRenderer snowFeathers(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new BackpackFeatureRenderer(context,WardrobeAccessory.SNOW_FEATHERS);}
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(accessory))return;
        } else {
            var world=Minecraft.getInstance().level;
            if(world==null||state.isInvisible||state.isSpectator||ItemSkinConflict.hidesCosmetics(state,accessory.slots))return;
            var player=world.getEntity(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUUID()).contains(accessory))return;
        }
        pack.body.loadPose(getParentModel().body.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(pack,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("sack_of_presents");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedBody",
            new BedrockCosmeticModel.Anchor("body",new BedrockCosmeticGeometry.Vec(0,0,0))),id.equals("snow_feathers")?32:64,id.equals("snow_feathers")?32:64);}
    private static final class BackpackModel extends Model<AvatarRenderState> {
        final ModelPart body;
        final Map<String,ModelPart> bones=new java.util.HashMap<>();
        final ShoulderPetAnimation animation;
        BackpackModel(String id){super(model(id),RenderTypes::entityCutout);body=root.getChild("body");
            bones.put("body",body);
            for(var bone:BedrockCosmeticGeometry.load(id))bones.put(bone.name(),bones.get(bone.parent()==null?"body":bone.parent()).getChild(bone.name()));
            animation=id.equals("snow_feathers")?new ShoulderPetAnimation(id):null;
        }
        @Override public void setupAnim(AvatarRenderState state){if(animation!=null)ShoulderPetFeatureRenderer.animate(bones,animation,state.ageInTicks/20f);}
    }
}
