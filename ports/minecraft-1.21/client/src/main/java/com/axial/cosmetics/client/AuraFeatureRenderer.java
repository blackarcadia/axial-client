package com.axial.cosmetics.client;
import com.axial.compat.RenderLayers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import com.axial.compat.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import com.axial.compat.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/** Animated cosmetic geometry; no particles, entities or server mutations. */
public final class AuraFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
    public AuraFeatureRenderer(FeatureRendererContext<net.minecraft.client.network.AbstractClientPlayerEntity,PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>> context){super(context);}
    @Override public void render(MatrixStack matrices,VertexConsumerProvider commands,int light,PlayerEntityRenderState state,float yaw,float pitch) {
        if (EmoteCosmeticVisibility.hidden(state)) return;
        WardrobeAura aura;
        java.util.UUID trailAccount=null;float partial=0;
        double distance=0;
        float time=state.age;
        if(state instanceof WardrobePreviewState preview) {
            aura=preview.aura;
        } else {
            var client=MinecraftClient.getInstance();
            if(client.world==null||state.invisible||state.spectator||ItemSkinConflict.hidesCosmetics(state))return;
            var entity=client.world.getEntityById(state.id);
            if(entity==null||!PlayerProfiles.isActualPlayer(entity.getUuid()))return;
            aura=WardrobePreferences.auraFor(entity.getUuid());
            trailAccount=entity.getUuid();partial=state.age-entity.age;
            distance=client.player==null?0:entity.squaredDistanceTo(client.player);
            if(distance>64*64)return;
            time+=entity.getUuid().hashCode()&127;
        }
        if(aura==null)return;
        var mesh=switch(aura) {
            case HEXWIND -> HexwindGeometry.frame(time,distance<24*24);
            case PIXEL_SNOWFLAKES -> PixelSnowflakesGeometry.frame(time,distance<24*24);
            case GOLD_SPARK -> GoldSparkGeometry.frame(time,distance<24*24);
            case PIXEL_STARS -> trailAccount==null?PixelStarsGeometry.frame(time,true):PixelStarsTrail.frame(trailAccount,state,partial,distance<24*24);
        };
        {
            var entry=matrices.peek();var vertices=commands.getBuffer(AuraRenderLayers.layer());
            for(var quad:mesh) {
                vertex(vertices,entry,quad.a(),quad.color());vertex(vertices,entry,quad.b(),quad.color());
                vertex(vertices,entry,quad.c(),quad.color());vertex(vertices,entry,quad.d(),quad.color());
            }
        }
    }
    private static void vertex(VertexConsumer vertices,MatrixStack.Entry entry,HexwindGeometry.Point p,int color) {
        // LivingEntityRenderer's model origin is 1.501 blocks above the feet, with inverted Y.
        vertices.vertex(entry,p.x(),1.501f-p.y(),p.z()).color(color).texture(.5f,.5f)
                .overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(entry,0,1,0);
    }
}
