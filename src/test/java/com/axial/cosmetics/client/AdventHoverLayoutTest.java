package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarFile;
import static org.junit.jupiter.api.Assertions.*;
class AdventHoverLayoutTest {
    @Test void captionExtendsOnlyDownwardAndFitsAtEitherScreenEdge(){
        for(int width:new int[]{176,320,640,1280})for(int x:new int[]{4,width/2,width-30}){
            var closed=AdventHoverLayout.caption(x,24,width,100,0);var open=AdventHoverLayout.caption(x,24,width,100,1);
            assertEquals(0,closed.height());assertEquals(34,open.height());assertEquals(52,open.y());
            assertEquals(closed.x(),open.x());assertTrue(open.x()>=4&&open.right()<=width-4);
            assertFalse(AdventHoverLayout.inside(closed,open.x()+5,open.y()+5));assertTrue(AdventHoverLayout.inside(open,open.x()+5,open.y()+5));
            for(int i=0;i<=20;i++){var partial=AdventHoverLayout.caption(x,24,width,100,i/20f);assertTrue(partial.height()>=0&&partial.height()<=34);assertEquals(open.y(),partial.y());}
        }
    }
    @Test void menuInjectionTargetsOnlyTheMainMenu()throws Exception{
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())){
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getJarEntry("com/axial/cosmetics/mixin/AdventMenuButtonMixin.class"))).accept(node,0);
            var annotation=node.invisibleAnnotations.stream().filter(a->a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
            int index=annotation.values.indexOf("value");var targets=(List<?>)annotation.values.get(index+1);assertEquals(1,targets.size());
            String name=((Type)targets.getFirst()).getInternalName();assertTrue(name.equals("net/minecraft/class_442")||name.equals("net/minecraft/client/gui/screen/TitleScreen"));
        }
    }
}
