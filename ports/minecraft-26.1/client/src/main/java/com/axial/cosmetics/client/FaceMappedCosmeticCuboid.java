package com.axial.cosmetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** Render authored face UVs directly. Sodium's base-cuboid fast path snapshots box UVs
 * during construction and cannot represent our subsequently imported face mapping. */
final class FaceMappedCosmeticCuboid extends ModelPart.Cube {
    FaceMappedCosmeticCuboid(ModelPart.Cube source) {
        super(0,0,source.minX,source.minY,source.minZ,
                source.maxX-source.minX,source.maxY-source.minY,source.maxZ-source.minZ,
                0,0,0,false,1,1,EnumSet.allOf(Direction.class));
        System.arraycopy(source.polygons,0,polygons,0,source.polygons.length);
    }
    @Override public void compile(PoseStack.Pose entry,VertexConsumer consumer,int light,int overlay,int color) {
        var point=new Vector3f();var normal=new Vector3f();
        for(var face:polygons) {
            entry.transformNormal(face.normal(),normal);
            for(var vertex:face.vertices()) {
                entry.pose().transformPosition(vertex.worldX(),vertex.worldY(),vertex.worldZ(),point);
                consumer.addVertex(point.x,point.y,point.z,color,vertex.u(),vertex.v(),overlay,light,normal.x,normal.y,normal.z);
            }
        }
    }
}
