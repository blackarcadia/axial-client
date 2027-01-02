package com.axial.cosmetics.mixin;

import java.nio.file.Path;
import java.util.jar.JarFile;
import java.util.zip.ZipInputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class TitleBackgroundResourceTest {
    @Test void packagedSpaceshipBackgroundCannotBeOverriddenByBundledLegacyPack() throws Exception {
        String texture="textures/gui/title/spaceship_background.png";
        String asset="assets/axial_cosmetics/"+texture;
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            var image=ImageIO.read(jar.getInputStream(jar.getJarEntry(asset)));
            assertEquals(1672,image.getWidth());assertEquals(941,image.getHeight());
            var node=new ClassNode();
            new ClassReader(jar.getInputStream(jar.getJarEntry("com/axial/cosmetics/mixin/TitleScreenBackgroundMixin.class"))).accept(node,0);
            assertTrue(node.methods.stream().flatMap(m->java.util.stream.StreamSupport.stream(m.instructions.spliterator(),false))
                    .anyMatch(n->n instanceof LdcInsnNode ldc&&texture.equals(ldc.cst)));
            boolean checkedLegacyPack=false;
            for(var entry:jar.stream().filter(e->e.getName().endsWith(".jar")).toList()) {
                try(var zip=new ZipInputStream(jar.getInputStream(entry))) {
                    for(var file=zip.getNextEntry();file!=null;file=zip.getNextEntry()) {
                        if(file.getName().endsWith("resourcepacks/nexo_required/assets/axial_cosmetics/textures/gui/title/main_menu_background.png"))checkedLegacyPack=true;
                        assertFalse(file.getName().endsWith("/"+asset),"Bundled resource pack overrides spaceship background: "+file.getName());
                    }
                }
            }
            assertTrue(checkedLegacyPack,"Check must include the legacy required pack");
        }
    }
}
