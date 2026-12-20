package com.axial.compat;

import java.util.function.Function;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Immediate ModelPart rendering for Axial's authored cosmetic models. */
public abstract class Model<S> extends net.minecraft.client.model.Model {
    protected final ModelPart root;
    protected Model(ModelPart root,Function<Identifier,RenderLayer> layer) {super(layer);this.root=root;}
    public void setAngles(S state) {}
    @Override public void render(MatrixStack matrices,VertexConsumer vertices,int light,int overlay,int color) {
        root.render(matrices,vertices,light,overlay,color);
    }
}
