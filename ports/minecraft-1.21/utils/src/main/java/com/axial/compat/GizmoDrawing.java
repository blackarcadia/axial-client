package com.axial.compat;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.util.math.*;

/** Draws the same world-space overlay faces using 1.21's immediate buffers. */
public final class GizmoDrawing {
    private static WorldRenderContext context;
    private GizmoDrawing() {}
    public static void withContext(WorldRenderContext current,Runnable draw) {
        if(context!=null) throw new IllegalStateException("Nested overlay render scope");
        context=current;
        try { draw.run(); } finally { context=null; }
    }
    public static void text(String text,Vec3d position,TextGizmo.Style style) {
        if(context==null)throw new IllegalStateException("World text outside render callback");
        var matrices=context.matrixStack();var vertices=context.consumers();if(matrices==null||vertices==null)return;
        var font=net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        var camera=context.camera();var offset=position.subtract(camera.getPos());
        matrices.push();
        try {
            matrices.translate(offset.x,offset.y,offset.z);matrices.multiply(camera.getRotation());
            float size=style.scale()/font.fontHeight;matrices.scale(-size,-size,size);
            font.draw(text,-font.getWidth(text)/2f,0,style.color(),false,matrices.peek().getPositionMatrix(),vertices,net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL,0,0xF000F0);
        }finally{matrices.pop();}
    }
    public static void face(Vec3d min,Vec3d max,Direction direction,DrawStyle style) {
        if(context==null) throw new IllegalStateException("World overlay outside render callback");
        var matrices=context.matrixStack();
        var consumers=context.consumers();
        if(matrices==null||consumers==null) return;
        Vec3d camera=context.camera().getPos();
        float x0=(float)(min.x-camera.x),y0=(float)(min.y-camera.y),z0=(float)(min.z-camera.z);
        float x1=(float)(max.x-camera.x),y1=(float)(max.y-camera.y),z1=(float)(max.z-camera.z);
        float[][] points=switch(direction) {
            case DOWN -> new float[][]{{x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1}};
            case UP -> new float[][]{{x0,y1,z1},{x1,y1,z1},{x1,y1,z0},{x0,y1,z0}};
            case NORTH -> new float[][]{{x1,y0,z0},{x0,y0,z0},{x0,y1,z0},{x1,y1,z0}};
            case SOUTH -> new float[][]{{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}};
            case WEST -> new float[][]{{x0,y0,z0},{x0,y0,z1},{x0,y1,z1},{x0,y1,z0}};
            case EAST -> new float[][]{{x1,y0,z1},{x1,y0,z0},{x1,y1,z0},{x1,y1,z1}};
        };
        if((style.fill()>>>24)!=0) {
            var vertices=consumers.getBuffer(RenderLayer.getDebugFilledBox());
            for(var point:points) vertices.vertex(matrices.peek().getPositionMatrix(),point[0],point[1],point[2]).color(style.fill());
        }
        if((style.outline()>>>24)!=0) {
            var vertices=consumers.getBuffer(RenderLayer.getLines());
            for(int i=0;i<4;i++) {
                var from=points[i];var to=points[(i+1)%4];
                var normal=new org.joml.Vector3f(to[0]-from[0],to[1]-from[1],to[2]-from[2]);
                if(normal.lengthSquared()==0)continue;
                normal.normalize();
                for(var point:new float[][]{from,to}) vertices.vertex(matrices.peek().getPositionMatrix(),point[0],point[1],point[2]).color(style.outline()).normal(matrices.peek(),normal.x,normal.y,normal.z);
            }
        }
    }
}
