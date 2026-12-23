package com.axial.cosmetics.mixin;

import java.nio.file.Path;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class SkinMenuBackdropTest {
    @Test void skinScreensReuseOnlyTheMenusBackdropAndKeepItsButtonTheme() throws Exception {
        try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            String owner="com/axial/cosmetics/client/";
            for(String name:new String[]{"AccountsScreen","AccountSkinScreen","SkinEditScreen"}) {
                var node=read(jar,owner+name);
                assertTrue(node.interfaces.contains(owner+"TitleScreenBackdrop"));
            }
            var library=read(jar,owner+"AccountSkinScreen");
            var backdrop=library.methods.stream().filter(m->m.name.equals("drawMenuBackdrop")).findFirst().orElseThrow();
            assertTrue(calls(backdrop,owner+"AccountsScreen","renderBackground"));
            assertFalse(calls(backdrop,owner+"AccountsScreen","render"),"The account-management panel must not render beneath the skin editor");
            var editor=read(jar,owner+"SkinEditScreen");
            var background=editor.methods.stream().filter(m->m.name.equals("renderBackground")).findFirst().orElseThrow();
            assertTrue(calls(background,owner+"AccountSkinScreen","drawMenuBackdrop"));
            for(var node:new ClassNode[]{library,editor})for(var method:node.methods)
                assertFalse(calls(method,owner+"MenuBackgroundRenderer","draw"));
            var skin=read(jar,"com/axial/cosmetics/mixin/TitleScreenButtonSkinMixin");
            assertTrue(skin.methods.stream().anyMatch(m->calls(m,owner+"TitleScreenBackdrop","renderedTitleScreen")));
        }
    }
    private static boolean calls(MethodNode method,String owner,String name) {
        return java.util.stream.StreamSupport.stream(method.instructions.spliterator(),false)
                .anyMatch(i->i instanceof MethodInsnNode call&&call.owner.equals(owner)&&call.name.equals(name));
    }
    private static ClassNode read(JarFile jar,String name) throws Exception {
        var entry=jar.getJarEntry(name+".class");assertNotNull(entry,name);
        // Inspect the named development classes; Minecraft override names are remapped in the shipped jar.
        try(var in=SkinMenuBackdropTest.class.getResourceAsStream("/"+name+".class")){
            assertNotNull(in);var node=new ClassNode();new ClassReader(in).accept(node,0);return node;
        }
    }
}
