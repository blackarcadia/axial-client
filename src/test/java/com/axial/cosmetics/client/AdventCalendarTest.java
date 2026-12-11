package com.axial.cosmetics.client;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.jar.JarFile;
import com.google.gson.JsonParser;
import static org.junit.jupiter.api.Assertions.*;
class AdventCalendarTest {
    @Test void publicVisibilityComesFromVpsAndDoesNotRequireDeveloperRole() {
        try {
            DeveloperAccess.update("{\"developers\":[]}");
            AdventAccess.update("{\"adventVisible\":true}");assertTrue(AdventAccess.allowed());
            AdventAccess.update("{\"adventVisible\":false}");assertFalse(AdventAccess.allowed());
            AdventAccess.update("{}");assertFalse(AdventAccess.allowed());
            AdventAccess.update("invalid");assertFalse(AdventAccess.allowed());
        }finally{AdventAccess.update("{}");}
    }

    @Test void openingCompletesBeforeTheUnlockStampAndNeverOvershoots() {
        assertEquals(0,AdventMotion.lid(0));assertEquals(0,AdventMotion.lid(.55));
        for(int i=0;i<=420;i++){double time=i/100.0;assertTrue(AdventMotion.lid(time)>=0&&AdventMotion.lid(time)<=1);assertTrue(Float.isFinite(AdventMotion.shake(time)));}
        assertEquals(1,AdventMotion.lid(AdventMotion.REVEAL));assertFalse(AdventMotion.finished(AdventMotion.REVEAL));assertTrue(AdventMotion.finished(AdventMotion.REVEAL+2.86));
    }
    @Test void lidFliesOffIndependentlyAndTheLayerSheetHasRealTransparency() throws Exception {
        assertEquals(0,AdventMotion.lidRise(0),.00001f);assertEquals(0,AdventMotion.lidRotation(0),.00001f);assertEquals(1,AdventMotion.lidOpacity(0));
        assertTrue(AdventMotion.lidRise(1)<-1.8f);assertTrue(AdventMotion.lidDrift(1)>.8f);assertTrue(Math.abs(AdventMotion.lidRotation(1))>1.4f);assertEquals(0,AdventMotion.lidOpacity(1));
        for(var variant:AdventPresent.Variant.values())try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/"+variant.texture.getPath())) {
            assertNotNull(stream);var image=javax.imageio.ImageIO.read(stream);assertEquals(AdventPresent.TEXTURE_WIDTH,image.getWidth());assertEquals(AdventPresent.TEXTURE_HEIGHT,image.getHeight());assertTrue(image.getColorModel().hasAlpha());
            assertTrue((image.getRGB(0,0)>>>24)<16);assertTrue((image.getRGB(AdventPresent.SPLIT,0)>>>24)<16);
            for(int part=0;part<2;part++){int pixels=0;for(int y=0;y<image.getHeight();y+=8)for(int x=part*AdventPresent.SPLIT;x<Math.min((part+1)*AdventPresent.SPLIT,image.getWidth());x+=8)if((image.getRGB(x,y)>>>24)>128)pixels++;assertTrue(pixels>300,"Each animation layer needs artwork");}
        }
    }
    @Test void everyThirdDoorIsPurpleAndTheFinalDoorIsYellow() {
        for(int day=1;day<=12;day++)assertEquals(day==12?AdventPresent.Variant.YELLOW:java.util.Set.of(3,6,9).contains(day)?AdventPresent.Variant.PURPLE:AdventPresent.Variant.RED,AdventPresent.forDay(day));
    }
    @Test void openingClipFinishesBeforeTheLidPopAndShimmerCue() {
        assertTrue(AdventMotion.LID_POP>=1.332);
        assertEquals(0,AdventMotion.lid(AdventMotion.LID_POP));
        assertTrue(AdventMotion.lid(AdventMotion.LID_POP+.05)>0);
        assertEquals(0,AdventMotion.shake(AdventMotion.LID_POP));
        assertTrue(AdventMotion.LID_POP<AdventMotion.REVEAL);
    }
    @Test void shippedEntrypointsAndLiveScreenRecheckCalendarVisibility() throws Exception {
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            for(String type:new String[]{"AdventButton","AdventCalendarScreen"}) {
                var node=new org.objectweb.asm.tree.ClassNode();
                new org.objectweb.asm.ClassReader(jar.getInputStream(jar.getJarEntry("com/axial/cosmetics/client/"+type+".class"))).accept(node,0);
                for(String method:type.equals("AdventButton")?new String[]{"open"}:new String[]{"claim","tick","render"}) {
                    var code=node.methods.stream().filter(m->m.name.equals(method)||(method.equals("tick")&&m.name.equals("method_25393"))||(method.equals("render")&&m.name.equals("method_25394"))).findFirst().orElseThrow();boolean guarded=false;
                    for(var instruction:code.instructions)if(instruction instanceof org.objectweb.asm.tree.MethodInsnNode call&&call.owner.endsWith("/AdventAccess")&&call.name.equals("allowed"))guarded=true;
                    assertTrue(guarded,type+"."+method+" must require calendar visibility");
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
