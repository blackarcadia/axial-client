package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;
class AdventBackdropTest {
    @Test void patternWrapsByExactlyOneTileAndMovesUpwardDiagonally(){
        assertEquals(0,AdventBackdrop.phase(0));assertEquals(64,AdventBackdrop.phase(15));assertEquals(0,AdventBackdrop.phase(30));
        for(int i=0;i<300;i++){double t=i/10.0;assertEquals(AdventBackdrop.phase(t),AdventBackdrop.phase(t+30),.0001f);assertTrue(AdventBackdrop.phase(t)>=0&&AdventBackdrop.phase(t)<128);}
        // At the boundary, the offset jumps one identical tile in both axes.
        assertEquals(128,AdventBackdrop.phase(29.9999)-AdventBackdrop.phase(30),.001f);
        assertEquals(255,AdventBackdrop.BACKGROUND>>>24);
    }
    @Test void firTileIsTransparentWithDarkerTreesAndShipsWithTheClient() throws Exception {
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            var entry=jar.getJarEntry("assets/axial_cosmetics/textures/gui/advent/trees.png");assertNotNull(entry);
            var image=javax.imageio.ImageIO.read(jar.getInputStream(entry));assertEquals(128,image.getWidth());assertEquals(128,image.getHeight());assertEquals(0,image.getRGB(0,0)>>>24);
            assertEquals(255,image.getRGB(32,32)>>>24);assertTrue((image.getRGB(32,32)&0xFFFFFF)<(AdventBackdrop.BACKGROUND&0xFFFFFF));
            var node=new ClassNode();new ClassReader(jar.getInputStream(jar.getJarEntry("com/axial/cosmetics/client/AdventCalendarScreen.class"))).accept(node,0);
            var method=node.methods.stream().filter(m->m.name.equals("renderBackground")||m.name.equals("method_25420")).findFirst().orElseThrow();
            boolean replacement=false;
            for(var instruction:method.instructions)if(instruction instanceof MethodInsnNode call){
                if(call.owner.endsWith("/AdventBackdrop")&&call.name.equals("render"))replacement=true;
                assertFalse(call.getOpcode()==org.objectweb.asm.Opcodes.INVOKESPECIAL,"Must not render the inherited panorama or blur");
            }
            assertTrue(replacement);
        }
    }
}
