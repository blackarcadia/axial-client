package com.axial.cosmetics.client;

import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** The imported backpack follows the torso and occupies its independent Backpack slot. */
public final class BackpackFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    private static final Identifier TEXTURE=Identifier.of("axial_cosmetics","textures/entity/accessories/sack_of_presents.png");
    private final BackpackModel pack=new BackpackModel();
    public BackpackFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState,PlayerEntityModel> context){super(context);}
    @Override public void render(MatrixStack matrices,OrderedRenderCommandQueue commands,int light,PlayerEntityRenderState state,float yaw,float pitch) {
        if(state instanceof WardrobePreviewState preview) {
            if(!preview.accessories.contains(WardrobeAccessory.SACK_OF_PRESENTS))return;
        } else {
            var world=MinecraftClient.getInstance().world;
            if(world==null||state.invisible||state.spectator||ItemSkinConflict.hidesCosmetics(state,WardrobeAccessory.SACK_OF_PRESENTS.slots))return;
            var player=world.getEntityById(state.id);
            if(player==null||!WardrobePreferences.accessoriesFor(player.getUuid()).contains(WardrobeAccessory.SACK_OF_PRESENTS))return;
        }
        pack.body.setTransform(getContextModel().body.getTransform());
        FeatureRenderer.render(pack,TEXTURE,matrices,commands,light,state,0xFFFFFFFF,0);
    }
    static ModelPart model(){return BedrockCosmeticModel.bake("sack_of_presents",Map.of("bipedBody",
            new BedrockCosmeticModel.Anchor("body",new BedrockCosmeticGeometry.Vec(0,0,0))),64,64);}
    private static final class BackpackModel extends Model<PlayerEntityRenderState> {
        final ModelPart body;
        BackpackModel(){super(model(),RenderLayers::entityCutoutNoCull);body=root.getChild("body");}
        @Override public void setAngles(PlayerEntityRenderState state){}
    }
}
