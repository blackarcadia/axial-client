package com.axial.validation;

import com.google.gson.*;
import net.fabricmc.api.ClientModInitializer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;

/** Optional development check: force transformation of every configured mixin target. */
public final class PortValidation implements ClientModInitializer {
    public void onInitializeClient() {
        var loader=getClass().getClassLoader();
        Set<String> targets=new TreeSet<>();
        List<Throwable> failures=new ArrayList<>();
        for(String config:List.of("axial-cosmetics.mixins.json","axialutils.client.mixins.json","player_animation_library.mixins.json","emotecraft-arch.mixins.json","bendable_cuboids.mixins.json")) {
            try(var input=loader.getResourceAsStream(config)) {
                var json=JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(input))).getAsJsonObject();
                String pkg=json.get("package").getAsString();
                for(String section:List.of("client","mixins")) {
                    if(!json.has(section))continue;
                    for(var name:json.getAsJsonArray(section)) {
                        var path=(pkg+"."+name.getAsString()).replace('.','/')+".class";
                        try(var bytes=loader.getResourceAsStream(path)) {
                            var node=new ClassNode();new ClassReader(Objects.requireNonNull(bytes,path)).accept(node,ClassReader.SKIP_CODE);
                            if(node.invisibleAnnotations==null)continue;
                            for(var annotation:node.invisibleAnnotations) {
                                if(!annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;"))continue;
                                for(int i=0;i<annotation.values.size();i+=2) {
                                    String key=annotation.values.get(i).toString();
                                    if(!key.equals("value")&&!key.equals("targets"))continue;
                                    for(Object target:(List<?>)annotation.values.get(i+1))targets.add(target instanceof Type type?type.getClassName():target.toString().replace('/','.'));
                                }
                            }
                        }
                    }
                }
            }catch(Throwable error){failures.add(error);}
        }
        for(String target:targets)try{Class.forName(target,false,loader);System.out.println("PORT TARGET OK "+target);}catch(Throwable error){System.err.println("PORT TARGET FAILED "+target);error.printStackTrace();failures.add(error);}
        System.out.println("PORT TARGET AUDIT: "+targets.size()+" targets, "+failures.size()+" failures");
        if(!failures.isEmpty()){var error=new IllegalStateException("Port target validation failed");failures.forEach(error::addSuppressed);throw error;}
    }
    private static final java.util.concurrent.atomic.AtomicBoolean rendered=new java.util.concurrent.atomic.AtomicBoolean();
    public static void validateFrame(){
        if(net.minecraft.client.render.GameRenderer.getRenderTypeEntityTranslucentProgram()==null||!rendered.compareAndSet(false,true))return;
        try{com.axial.cosmetics.client.RenderSmokeCheck.run(net.minecraft.client.MinecraftClient.getInstance());}
        catch(Throwable failure){System.err.println("PORT RENDER CHECK FAILED");failure.printStackTrace();}
    }

}
