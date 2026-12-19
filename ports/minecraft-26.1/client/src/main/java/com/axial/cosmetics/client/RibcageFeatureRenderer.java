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

/** Supplied rib geometry follows the native animated torso independently of shoes. */
public final class RibcageFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final RibModel ribs;
    public RibcageFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){this(context,WardrobeAccessory.RIBCAGE);}
    private RibcageFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context,WardrobeAccessory accessory){super(context);this.accessory=accessory;ribs=new RibModel(accessory.id);texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");}
    public static RibcageFeatureRenderer steggy(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new RibcageFeatureRenderer(context,WardrobeAccessory.STEGGY);}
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
        ribs.body.loadPose(getParentModel().body.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(ribs,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("ribcage");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedBody",
            new BedrockCosmeticModel.Anchor("body",new BedrockCosmeticGeometry.Vec(0,0,0))));}
    static Map<String,ModelPart> bones(ModelPart root,String id){
        var result=new java.util.HashMap<String,ModelPart>();result.put("body",root.getChild("body"));
        for(var bone:BedrockCosmeticGeometry.load(id))result.put(bone.name(),result.get(bone.parent()==null?"body":bone.parent()).getChild(bone.name()));
        return result;
    }
    private static final class RibModel extends Model<AvatarRenderState> {
        final ModelPart body;
        final ShoulderPetAnimation animation;
        final Map<String,ModelPart> bones;
        RibModel(String id){super(model(id),RenderTypes::entityCutout);body=root.getChild("body");
            animation=id.equals("steggy")?new ShoulderPetAnimation(id):null;bones=animation==null?Map.of():bones(root,id);
        }
        @Override public void setupAnim(AvatarRenderState state){if(animation!=null)ShoulderPetFeatureRenderer.animate(bones,animation,state.ageInTicks/20f);}
    }
}
