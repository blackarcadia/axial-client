package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

/** Validate the hooks against each version's actual renderer, without initializing graphics. */
class BlockOutlinerRenderTargetTest {
    @Test void outlineHookTargetsTheNativeBlockOutline() throws Exception {
        ClassNode renderer=new ClassNode();
        try(var in=getClass().getResourceAsStream("/net/minecraft/client/renderer/LevelRenderer.class")){
            assertNotNull(in);new ClassReader(in).accept(renderer,0);
        }
        var methods=renderer.methods.stream().filter(m->m.name.equals("submitHitOutline")).toList();
        assertEquals(1,methods.size());var target=methods.getFirst();

        assertEquals(1,java.util.Arrays.stream(Type.getArgumentTypes(target.desc)).filter(t->t.getDescriptor().equals("I")).count());
        assertEquals(1,java.util.Arrays.stream(Type.getArgumentTypes(target.desc)).filter(t->t.getDescriptor().equals("F")).count());

    }
}
