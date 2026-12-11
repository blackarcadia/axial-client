package com.axial.cosmetics.mixin;

import com.google.gson.JsonParser;
import java.nio.file.Path;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class BossBarHudMixinTest {
 @Test void nativeBossBarTargetsExistAndBothHooksShipInTheMod()throws Exception {
  try(var in=getClass().getResourceAsStream("/net/minecraft/client/gui/hud/BossBarHud.class")){
   assertNotNull(in);var type=new ClassNode();new ClassReader(in).accept(type,0);
   assertTrue(type.fields.stream().anyMatch(f->f.name.equals("bossBars")&&f.desc.equals("Ljava/util/Map;")));
   assertTrue(type.methods.stream().anyMatch(m->m.name.equals("render")&&m.desc.equals("(Lnet/minecraft/client/gui/DrawContext;)V")));
   assertTrue(type.methods.stream().anyMatch(m->m.name.equals("renderBossBar")&&m.desc.equals("(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/entity/boss/BossBar;)V")));
  }
  try(var jar=new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())){
   var mixins=JsonParser.parseString(new String(jar.getInputStream(jar.getJarEntry("axial-cosmetics.mixins.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("client").toString();
   for(String name:new String[]{"BossBarHudAccessor","BossBarHudPositionMixin"}){assertTrue(mixins.contains(name));assertNotNull(jar.getJarEntry("com/axial/cosmetics/mixin/"+name+".class"));}
  }
 }
}
