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

/** Supplied headwear geometry follows the native animated head. */
public final class CowboyHatFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final HatModel hat;
    public CowboyHatFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){this(context,WardrobeAccessory.COWBOY_HAT);}
    public static CowboyHatFeatureRenderer blueSnorkle(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.BLUE_SNORKLE);}
    public static CowboyHatFeatureRenderer redSnorkle(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.RED_SNORKLE);}
    public static CowboyHatFeatureRenderer glasses3d(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.GLASSES_3D);}
    public static CowboyHatFeatureRenderer santaHat(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.SANTA_HAT);}
    public static CowboyHatFeatureRenderer blackHalo(RenderLayerParent<AvatarRenderState,PlayerModel> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.BLACK_HALO);}
    private CowboyHatFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;
        texture=Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
        hat=new HatModel(accessory.id);
    }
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
        if(hat.animation!=null)ShoulderPetFeatureRenderer.animate(hat.bones,hat.animation,state.ageInTicks/20f);
        hat.head.loadPose(getParentModel().head.storePose());
        RenderLayer.coloredCutoutModelCopyLayerRender(hat,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("cowboy_hat");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedHead",
            new BedrockCosmeticModel.Anchor("head",new BedrockCosmeticGeometry.Vec(0,0,0))),id.equals("black_halo")?16:(id.equals("3d_glasses")||id.endsWith("_snorkle"))?32:64,id.equals("black_halo")?16:(id.equals("3d_glasses")||id.endsWith("_snorkle"))?32:64);}
    private static final class HatModel extends Model<AvatarRenderState> {
        final ModelPart head;
        final ShoulderPetAnimation animation;
        final Map<String,ModelPart> bones;
        HatModel(String id){super(model(id),RenderTypes::entityCutout);head=root.getChild("head");animation=id.equals("black_halo")?new ShoulderPetAnimation(id):null;bones=animation==null?Map.of():Map.of("bone",head.getChild("bipedHead").getChild("armorHead").getChild("bone"));}
        @Override public void setupAnim(AvatarRenderState state){}
    }
}
