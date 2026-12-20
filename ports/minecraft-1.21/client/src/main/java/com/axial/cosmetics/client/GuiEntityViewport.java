package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import com.axial.cosmetics.data.CosmeticManager;
import com.axial.compat.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.zigythebird.playeranim.accessors.IBoneUpdater;
import com.zigythebird.playeranim.compat.RenderContext;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import java.util.*;
import net.fabricmc.fabric.api.resource.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.resource.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Immediate detached mannequin; it never borrows or changes a world player. */
record GuiEntityViewport(Rect bounds,float scale) {
    private record Rig(ModelPart root,PlayerEntityModel<AbstractClientPlayerEntity> model,List<com.axial.compat.FeatureRenderer<PlayerEntityRenderState,?>> features) {}
    private static final Map<SkinTextures.Model,Rig> RIGS=new EnumMap<>(SkinTextures.Model.class);
    static {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener(){
            @Override public Identifier getFabricId(){return Identifier.of("axial_cosmetics","wardrobe_models");}
            @Override public void reload(ResourceManager manager){RIGS.clear();}
        });
    }
    private static Rig rig(SkinTextures.Model type) {
        return RIGS.computeIfAbsent(type,key->{
            var client=MinecraftClient.getInstance();
            var root=client.getEntityModelLoader().getModelPart(key==SkinTextures.Model.SLIM?EntityModelLayers.PLAYER_SLIM:EntityModelLayers.PLAYER);
            var model=new PlayerEntityModel<AbstractClientPlayerEntity>(root,key==SkinTextures.Model.SLIM);
            var context=new FeatureRendererContext<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>>(){
                @Override public PlayerEntityModel<AbstractClientPlayerEntity> getModel(){return model;}
                @Override public Identifier getTexture(AbstractClientPlayerEntity player){return player.getSkinTextures().texture();}
            };
            return new Rig(root,model,CosmeticFeatureSet.create(context,new CosmeticManager()));
        });
    }
    static void draw(DrawContext context,PlayerEntityRenderState state,Rect local,float modelScale,float centerY) {
        if(state.skinTextures==null)return;
        var rig=rig(state.skinTextures.model());
        rig.root.traverse().forEach(part->{part.resetTransform();part.xScale=part.yScale=part.zScale=1;});
        rig.model.setVisible(true);
        var animation=state.playerAnimLib$getAnimManager();
        if(animation!=null&&animation.isActive()) {
            var updater=(IBoneUpdater)rig.model;
            updater.pal$updatePart(animation,rig.model.head,new PlayerAnimBone("head"));
            updater.pal$updatePart(animation,rig.model.body,new PlayerAnimBone("torso"));
            updater.pal$updatePart(animation,rig.model.leftArm,new PlayerAnimBone("left_arm"));
            updater.pal$updatePart(animation,rig.model.rightArm,new PlayerAnimBone("right_arm"));
            updater.pal$updatePart(animation,rig.model.leftLeg,new PlayerAnimBone("left_leg"));
            updater.pal$updatePart(animation,rig.model.rightLeg,new PlayerAnimBone("right_leg"));
        }
        var client=MinecraftClient.getInstance();var matrices=context.getMatrices();
        var vertices=client.getBufferBuilders().getEntityVertexConsumers();
        context.draw();context.enableScissor(local.x(),local.y(),local.right(),local.bottom());matrices.push();
        RenderSystem.enableDepthTest();DiffuseLighting.disableGuiDepthLighting();
        try {
            matrices.translate(local.x()+local.width()/2f,local.y()+local.height()/2f+(centerY-1.5f)*modelScale,200);
            matrices.scale(modelScale,modelScale,-modelScale);matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.bodyYaw));
            if(animation!=null&&animation.isActive()) {
                var body=animation.get3DTransform(new PlayerAnimBone("body"));
                matrices.translate(body.getPosX()/16f,-body.getPosY()/16f,body.getPosZ()/16f);
                matrices.multiply(new org.joml.Quaternionf().rotationZYX(body.getRotZ(),body.getRotY(),body.getRotX()));
                matrices.scale(body.getScaleX(),body.getScaleY(),body.getScaleZ());
            }
            RenderContext.render(state,()->{
                rig.model.render(matrices,vertices.getBuffer(RenderLayer.getEntityTranslucent(state.skinTextures.texture())),state.light,OverlayTexture.DEFAULT_UV,0xFFFFFFFF);
                if(state.capeVisible&&state.skinTextures.capeTexture()!=null) {
                    matrices.push();
                    try {
                        rig.model.body.rotate(matrices);matrices.translate(0,0,.125);
                        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8));matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
                        rig.model.renderCape(matrices,vertices.getBuffer(RenderLayer.getEntitySolid(state.skinTextures.capeTexture())),state.light,OverlayTexture.DEFAULT_UV);
                    }finally{matrices.pop();}
                }
                for(var feature:rig.features) feature.render(matrices,vertices,state.light,state,0,0);
                vertices.draw();
            });
        }finally{matrices.pop();context.disableScissor();DiffuseLighting.enableGuiDepthLighting();}
    }
}
