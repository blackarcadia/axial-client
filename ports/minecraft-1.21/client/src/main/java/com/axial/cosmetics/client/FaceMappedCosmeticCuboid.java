package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import org.joml.Vector3f;

/** Keeps authored per-face UVs out of Sodium's cached vanilla box fast path. */
final class FaceMappedCosmeticCuboid extends ModelPart.Cuboid {
    private record Face(ModelPart.Vertex[] vertices,Vector3f normal) {}
    private final List<Face> faces=new ArrayList<>();
    FaceMappedCosmeticCuboid(ModelPart.Cuboid source,Map<String,BedrockCosmeticGeometry.FaceUv> mappings,int textureWidth,int textureHeight) {
        super(0,0,source.minX,source.minY,source.minZ,source.maxX-source.minX,source.maxY-source.minY,source.maxZ-source.minZ,
                0,0,0,false,1,1,EnumSet.allOf(Direction.class));
        for(var quad:source.sides) {
            var n=quad.direction;
            String name=n.x()<-.5f?"east":n.x()>.5f?"west":n.y()<-.5f?"up":n.y()>.5f?"down":n.z()<0?"north":"south";
            var vertices=quad.vertices.clone();var uv=mappings.get(name);
            if(uv!=null) {
                float u0=uv.u()/textureWidth,v0=uv.v()/textureHeight,u1=(uv.u()+uv.width())/textureWidth,v1=(uv.v()+uv.height())/textureHeight;
                vertices=new ModelPart.Vertex[]{vertices[0].remap(u1,v0),vertices[1].remap(u0,v0),vertices[2].remap(u0,v1),vertices[3].remap(u1,v1)};
            }
            faces.add(new Face(vertices,new Vector3f(n)));
        }
    }
    List<ModelPart.Vertex[]> pickingFaces(){return faces.stream().map(Face::vertices).toList();}
    @Override public void renderCuboid(MatrixStack.Entry entry,VertexConsumer consumer,int light,int overlay,int color) {
        var point=new Vector3f();var normal=new Vector3f();
        for(var face:faces) {
            entry.transformNormal(face.normal(),normal);
            for(var vertex:face.vertices()) {
                entry.getPositionMatrix().transformPosition(vertex.pos.x/16f,vertex.pos.y/16f,vertex.pos.z/16f,point);
                consumer.vertex(point.x,point.y,point.z,color,vertex.u,vertex.v,overlay,light,normal.x,normal.y,normal.z);
            }
        }
    }
}
