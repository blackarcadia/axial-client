package com.axial.compat;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Shares Axial cosmetic geometry between world players and the detached wardrobe. */
public abstract class FeatureRenderer<S extends PlayerEntityRenderState,M> extends
        net.minecraft.client.render.entity.feature.FeatureRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
    protected FeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> context) {super(context);}
    @Override public final void render(MatrixStack matrices,VertexConsumerProvider vertices,int light,AbstractClientPlayerEntity player,
            float limbAngle,float limbDistance,float tickDelta,float age,float yaw,float pitch) {
        render(matrices,vertices,light,(S)PlayerEntityRenderState.capture(player,tickDelta),yaw,pitch);
    }
    public abstract void render(MatrixStack matrices,VertexConsumerProvider vertices,int light,S state,float yaw,float pitch);
    public static void render(net.minecraft.client.model.Model model,Identifier texture,MatrixStack matrices,VertexConsumerProvider vertices,int light,PlayerEntityRenderState state,int color,int overlay) {
        if(model instanceof Model<?> cosmetic) ((Model<PlayerEntityRenderState>)cosmetic).setAngles(state);
        model.render(matrices,vertices.getBuffer(model.getLayer(texture)),light,overlay,color);
    }
}
