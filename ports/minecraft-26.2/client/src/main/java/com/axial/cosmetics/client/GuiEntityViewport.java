package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/** Native queued entities do not inherit DrawContext's 2D matrix. */
record GuiEntityViewport(Rect bounds,float scale) {
    static void draw(GuiGraphicsExtractor context,EntityRenderState state,Rect local,float modelScale,float centerY) {
        var viewport=transformed(context.pose(),local,modelScale);
        var screen=viewport.bounds();
        context.enableScissor(local.x(),local.y(),local.right(),local.bottom());
        try {
            context.entity(state,viewport.scale(),new Vector3f(0,centerY,0),
                    new Quaternionf().rotateZ((float)Math.PI),new Quaternionf(),
                    screen.x(),screen.y(),screen.right(),screen.bottom());
        } finally {context.disableScissor();}
    }
    static GuiEntityViewport transformed(Matrix3x2fc matrix,Rect local,float modelScale) {
        float left=Float.POSITIVE_INFINITY,top=left,right=Float.NEGATIVE_INFINITY,bottom=right;
        var point=new Vector2f();
        for(int x:new int[]{local.x(),local.right()})for(int y:new int[]{local.y(),local.bottom()}) {
            matrix.transformPosition(x,y,point);
            left=Math.min(left,point.x);top=Math.min(top,point.y);
            right=Math.max(right,point.x);bottom=Math.max(bottom,point.y);
        }
        int x=(int)Math.floor(left),y=(int)Math.floor(top);
        var bounds=new Rect(x,y,Math.max(1,(int)Math.ceil(right)-x),Math.max(1,(int)Math.ceil(bottom)-y));
        float sx=(float)Math.hypot(matrix.m00(),matrix.m01()),sy=(float)Math.hypot(matrix.m10(),matrix.m11());
        return new GuiEntityViewport(bounds,modelScale*Math.min(sx,sy));
    }
}
