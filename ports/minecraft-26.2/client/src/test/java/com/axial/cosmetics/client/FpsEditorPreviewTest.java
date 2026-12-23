package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class FpsEditorPreviewTest {
    @Test void editorDrawsFpsInItsForegroundUsingTheNormalHudBounds() throws Exception {
        var editor=read("com/axial/cosmetics/mixin/AxialConfigScreenHudEditorMixin");
        var preview=editor.methods.stream().filter(m->m.name.equals("axial$previewXp")).findFirst().orElseThrow();
        assertTrue(calls(preview,"com/axial/cosmetics/client/FpsHud","preview"),"The editor must redraw FPS after its blurred backdrop");
        var fps=read("com/axial/cosmetics/client/FpsHud");
        var normal=fps.methods.stream().filter(m->m.name.equals("render")).findFirst().orElseThrow();
        assertTrue(java.util.stream.StreamSupport.stream(normal.instructions.spliterator(),false)
                .anyMatch(i->i instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF&&type.desc.equals("com/axial/cosmetics/client/HudEditorAccess")),"Do not leave a duplicate blurred FPS behind the editor");
        for(String name:new String[]{"render","preview"}) {
            var method=fps.methods.stream().filter(m->m.name.equals(name)).findFirst().orElseThrow();
            assertTrue(calls(method,"com/axial/cosmetics/client/FpsHud","draw"));
        }
        var draw=fps.methods.stream().filter(m->m.name.equals("draw")).findFirst().orElseThrow();
        assertTrue(calls(draw,"com/axial/cosmetics/client/FpsHud","bounds"));
        var foreground=fps.methods.stream().filter(m->m.name.equals("preview")).findFirst().orElseThrow();
        assertTrue(calls(foreground,"com/axial/cosmetics/client/PerformanceConfig","displayFps"),"Respect Show FPS in the editor");
    }
    private static boolean calls(MethodNode method,String owner,String name) {
        return java.util.stream.StreamSupport.stream(method.instructions.spliterator(),false)
                .anyMatch(i->i instanceof MethodInsnNode call&&call.owner.equals(owner)&&call.name.equals(name));
    }
    private static ClassNode read(String name) throws Exception {
        try(var in=FpsEditorPreviewTest.class.getResourceAsStream("/"+name+".class")) {
            assertNotNull(in);var node=new ClassNode();new ClassReader(in).accept(node,0);return node;
        }
    }
}
