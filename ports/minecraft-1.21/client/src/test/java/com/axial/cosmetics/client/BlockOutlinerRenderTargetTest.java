package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

/** Validate the hooks against each version's actual renderer, without initializing graphics. */
class BlockOutlinerRenderTargetTest {
    @Test void outlineHookTargetsTheNativeBlockOutline() throws Exception {
        ClassNode renderer=new ClassNode();
        try(var in=getClass().getResourceAsStream("/net/minecraft/client/render/WorldRenderer.class")){
            assertNotNull(in);new ClassReader(in).accept(renderer,0);
        }
        var methods=renderer.methods.stream().filter(m->m.name.equals("drawBlockOutline")).toList();
        assertEquals(1,methods.size());var target=methods.getFirst();

        assertTrue(java.util.stream.StreamSupport.stream(target.instructions.spliterator(),false).anyMatch(i->i instanceof MethodInsnNode call && call.name.equals("drawCuboidShapeOutline") && call.desc.equals("(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V")));

    }
}
