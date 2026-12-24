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

/** Supplied headwear geometry follows the native animated head. */
public final class CowboyHatFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private final Identifier texture;
    private final WardrobeAccessory accessory;
    private final HatModel hat;
    public CowboyHatFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){this(context,WardrobeAccessory.COWBOY_HAT);}
    public static CowboyHatFeatureRenderer blueSnorkle(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.BLUE_SNORKLE);}
    public static CowboyHatFeatureRenderer redSnorkle(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.RED_SNORKLE);}
    public static CowboyHatFeatureRenderer glasses3d(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.GLASSES_3D);}
    public static CowboyHatFeatureRenderer santaHat(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.SANTA_HAT);}
    public static CowboyHatFeatureRenderer blackHalo(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){return new CowboyHatFeatureRenderer(context,WardrobeAccessory.BLACK_HALO);}
    private CowboyHatFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context,WardrobeAccessory accessory){
        super(context);this.accessory=accessory;
        texture=Identifier.of("axial_cosmetics","textures/entity/accessories/"+accessory.id+".png");
        hat=new HatModel(accessory.id);
    }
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
        if(hat.animation!=null)ShoulderPetFeatureRenderer.animate(hat.bones,hat.animation,state.age/20f);
        hat.head.setTransform(getContextModel().head.getTransform());
        FeatureRenderer.render(hat,texture,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return model("cowboy_hat");}
    static ModelPart model(String id){return BedrockCosmeticModel.bake(id,Map.of("bipedHead",
            new BedrockCosmeticModel.Anchor("head",new BedrockCosmeticGeometry.Vec(0,0,0))),id.equals("black_halo")?16:(id.equals("3d_glasses")||id.endsWith("_snorkle"))?32:64,id.equals("black_halo")?16:(id.equals("3d_glasses")||id.endsWith("_snorkle"))?32:64);}
    private static final class HatModel extends Model<PlayerEntityRenderState> {
        final ModelPart head;
        final ShoulderPetAnimation animation;
        final Map<String,ModelPart> bones;
        HatModel(String id){super(model(id),RenderLayers::entityCutoutNoCull);head=root.getChild("head");animation=id.equals("black_halo")?new ShoulderPetAnimation(id):null;bones=animation==null?Map.of():Map.of("bone",head.getChild("bipedHead").getChild("armorHead").getChild("bone"));}
        @Override public void setAngles(PlayerEntityRenderState state){}
    }
}
