package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.jar.JarFile;
import com.google.gson.JsonParser;
import static org.junit.jupiter.api.Assertions.*;
class AdventCalendarTest {
    @Test void openingCompletesBeforeTheUnlockStampAndNeverOvershoots() {
        assertEquals(0,AdventMotion.lid(0));assertEquals(0,AdventMotion.lid(.55));
        for(int i=0;i<=420;i++){double time=i/100.0;assertTrue(AdventMotion.lid(time)>=0&&AdventMotion.lid(time)<=1);assertTrue(Float.isFinite(AdventMotion.shake(time)));}
        assertEquals(1,AdventMotion.lid(AdventMotion.REVEAL));assertFalse(AdventMotion.finished(AdventMotion.REVEAL));assertTrue(AdventMotion.finished(4.21));
    }
    @Test void shippedEntrypointsAndLiveScreenRecheckDeveloperAccess() throws Exception {
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            for(String type:new String[]{"AdventButton","AdventCalendarScreen"}) {
                var node=new org.objectweb.asm.tree.ClassNode();
                new org.objectweb.asm.ClassReader(jar.getInputStream(jar.getJarEntry("com/axial/cosmetics/client/"+type+".class"))).accept(node,0);
                for(String method:type.equals("AdventButton")?new String[]{"open"}:new String[]{"claim","tick","render"}) {
                    var code=node.methods.stream().filter(m->m.name.equals(method)||(method.equals("tick")&&m.name.equals("method_25393"))||(method.equals("render")&&m.name.equals("method_25394"))).findFirst().orElseThrow();boolean guarded=false;
                    for(var instruction:code.instructions)if(instruction instanceof org.objectweb.asm.tree.MethodInsnNode call&&call.owner.endsWith("/DeveloperAccess")&&call.name.equals("allowed"))guarded=true;
                    assertTrue(guarded,type+"."+method+" must require developer access");
                }
            }
        }
    }
    @Test void shippedCalendarIncludesPlayableOpeningAndRevealSoundsAndMenuMixin() throws Exception {
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            var sounds=JsonParser.parseString(new String(jar.getInputStream(jar.getJarEntry("assets/axial_cosmetics/sounds.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            for(String cue:new String[]{"opening","reveal","select"}) {
                assertTrue(sounds.has("advent."+cue));
                byte[] bytes=jar.getInputStream(jar.getJarEntry("assets/axial_cosmetics/sounds/advent/"+cue+".ogg")).readAllBytes();
                assertTrue(bytes.length>500);assertEquals("OggS",new String(bytes,0,4,java.nio.charset.StandardCharsets.US_ASCII));
            }
            var mixins=JsonParser.parseString(new String(jar.getInputStream(jar.getJarEntry("axial-cosmetics.mixins.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            assertTrue(mixins.getAsJsonArray("client").toString().contains("AdventMenuButtonMixin"));
        }
    }
}
