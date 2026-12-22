package com.axial.cosmetics.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.BufferAllocator;

/** A dedicated buffer/layer keeps legacy line width scoped to block selection only. */
public final class BlockOutlineLines {
    private static VertexConsumerProvider.Immediate buffer;
    private static RenderLayer layer;
    private static float width;
    private BlockOutlineLines(){}
    public static VertexConsumer consumer(VertexConsumer vanilla){
        if(!BlockOutlinerConfig.enabled())return vanilla;
        if(buffer==null)buffer=VertexConsumerProvider.immediate(new BufferAllocator(1536));
        float requested=BlockOutlinerConfig.thickness();
        if(layer==null||requested!=width){
            width=requested;var nativeLines=RenderLayer.getLines();
            layer=new RenderLayer("axial_block_outline",VertexFormats.LINES,VertexFormat.DrawMode.LINES,1536,false,false,
                    ()->{nativeLines.startDrawing();RenderSystem.lineWidth(requested);},()->{nativeLines.endDrawing();RenderSystem.lineWidth(1f);}){};
        }
        return buffer.getBuffer(layer);
    }
    public static void flush(){if(buffer!=null)buffer.draw();}
}
