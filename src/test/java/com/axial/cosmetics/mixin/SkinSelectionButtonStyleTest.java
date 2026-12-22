package com.axial.cosmetics.mixin;

import java.nio.file.Path;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class SkinSelectionButtonStyleTest {
    @Test void packagedLibraryAndEditorOwnTheirButtonsAndGenericSkinCannotReplaceThem()throws Exception{
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())){
            for(String screen:new String[]{"AccountSkinScreen","SkinEditScreen"}){
                var node=read(jar,"com/axial/cosmetics/client/"+screen);
                var factory=node.methods.stream().filter(m->m.name.equals("button")).findFirst().orElseThrow();
                assertTrue(java.util.stream.StreamSupport.stream(factory.instructions.spliterator(),false)
                        .anyMatch(n->n instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&t.desc.equals("com/axial/cosmetics/client/SkinMenuButton")),screen+" must use the dedicated account-style control");
            }
            var button=read(jar,"com/axial/cosmetics/client/SkinMenuButton");
            assertEquals("com/axial/cosmetics/client/AnimatedMenuButton",button.superName);
            assertTrue(button.methods.stream().anyMatch(m->m.name.equals("drawContents")));
            var mixin=read(jar,"com/axial/cosmetics/mixin/InGameButtonSkinMixin");
            var method=mixin.methods.stream().filter(m->m.name.equals("axial_cosmetics$renderInGameButton")).findFirst().orElseThrow();
            TypeInsnNode exemption=null;
            for(var instruction:method.instructions)if(instruction instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&t.desc.equals("com/axial/cosmetics/client/SkinMenuButton"))exemption=t;
            assertNotNull(exemption,"The generic black/purple renderer must leave skin-library controls alone");
            var next=exemption.getNext();while(next.getOpcode()<0)next=next.getNext();
            assertEquals(Opcodes.IFEQ,assertInstanceOf(JumpInsnNode.class,next).getOpcode());
            next=next.getNext();while(next.getOpcode()<0)next=next.getNext();assertEquals(Opcodes.RETURN,next.getOpcode());
        }
    }
    private static ClassNode read(JarFile jar,String name)throws Exception{
        var entry=jar.getJarEntry(name+".class");assertNotNull(entry,name);
        try(var in=jar.getInputStream(entry)){var node=new ClassNode();new ClassReader(in).accept(node,0);return node;}
    }
}
