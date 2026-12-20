package com.axial.cosmetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Animated cosmetic geometry; no particles, entities or server mutations. */
public final class AuraFeatureRenderer extends RenderLayer<AvatarRenderState,PlayerModel> {
    public AuraFeatureRenderer(RenderLayerParent<AvatarRenderState,PlayerModel> context){super(context);}
    @Override public void submit(PoseStack matrices,SubmitNodeCollector commands,int light,AvatarRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        WardrobeAura aura;
        java.util.UUID trailAccount=null;float partial=0;
        double distance=0;
        float time=state.ageInTicks;
        if(state instanceof WardrobePreviewState preview) {
            aura=preview.aura;
        } else {
            var client=Minecraft.getInstance();
            if(client.level==null||state.isInvisible||state.isSpectator||ItemSkinConflict.hidesCosmetics(state))return;
            var entity=client.level.getEntity(state.id);
            if(entity==null||!PlayerProfiles.isActualPlayer(entity.getUUID()))return;
            aura=WardrobePreferences.auraFor(entity.getUUID());
            trailAccount=entity.getUUID();partial=state.ageInTicks-entity.tickCount;
            distance=client.player==null?0:entity.distanceToSqr(client.player);
            if(distance>64*64)return;
            time+=entity.getUUID().hashCode()&127;
        }
        if(aura==null)return;
        var mesh=switch(aura) {
            case HEXWIND -> HexwindGeometry.frame(time,distance<24*24);
            case PIXEL_SNOWFLAKES -> PixelSnowflakesGeometry.frame(time,distance<24*24);
            case GOLD_SPARK -> GoldSparkGeometry.frame(time,distance<24*24);
            case PIXEL_STARS -> trailAccount==null?PixelStarsGeometry.frame(time,true):PixelStarsTrail.frame(trailAccount,state,partial,distance<24*24);
        };
        commands.submitCustomGeometry(matrices,AuraRenderLayers.layer(),(entry,vertices)->{
            for(var quad:mesh) {
                vertex(vertices,entry,quad.a(),quad.color());vertex(vertices,entry,quad.b(),quad.color());
                vertex(vertices,entry,quad.c(),quad.color());vertex(vertices,entry,quad.d(),quad.color());
            }
        });
    }
    private static void vertex(VertexConsumer vertices,PoseStack.Pose entry,HexwindGeometry.Point p,int color) {
        // LivingEntityRenderer's model origin is 1.501 blocks above the feet, with inverted Y.
        vertices.addVertex(entry,p.x(),1.501f-p.y(),p.z()).setColor(color).setUv(.5f,.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(entry,0,1,0);
    }
}
