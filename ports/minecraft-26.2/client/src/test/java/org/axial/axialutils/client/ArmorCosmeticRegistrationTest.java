package org.axial.axialutils.client;

import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EquipmentSlot;
import org.axial.axialutils.client.cosmetics.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import static org.junit.jupiter.api.Assertions.*;

class ArmorCosmeticRegistrationTest {
    @BeforeAll static void initialize() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        AxialClientBootstrap.registerArmorCosmetics();
    }

    @Test void commonStartupRegistersTheAnimationItemBeforeClientRendering() throws Exception {
        boolean[] registered={false};
        try(var input=org.axial.axialutils.AxialUtils.class.getResourceAsStream("AxialUtils.class")) {
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions) {
                    if(!name.equals("onInitialize"))return null;
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public void visitMethodInsn(int opcode,String owner,String name,String descriptor,boolean itf) {
                            if(owner.equals("org/axial/axialutils/client/AxialClientBootstrap")&&name.equals("registerArmorCosmeticItem"))registered[0]=true;
                        }
                    };
                }
            },0);
        }
        assertTrue(registered[0]);
    }

    @Test void wornModelsAndEquipmentSlotsMatchTheWorkingClient() throws Exception {
        var expected=Map.ofEntries(Map.entry(203,EquipmentSlot.CHEST),Map.entry(206,EquipmentSlot.CHEST),
                Map.entry(225,EquipmentSlot.CHEST),Map.entry(209,EquipmentSlot.CHEST),Map.entry(222,EquipmentSlot.CHEST),
                Map.entry(208,EquipmentSlot.LEGS),Map.entry(207,EquipmentSlot.FEET),Map.entry(210,EquipmentSlot.HEAD),
                Map.entry(220,EquipmentSlot.HEAD),Map.entry(221,EquipmentSlot.LEGS),Map.entry(212,EquipmentSlot.LEGS));
        assertEquals(expected.size(),ArmorCosmeticRegistry.all().size());
        for(var entry:expected.entrySet()) {
            var definition=ArmorCosmeticRegistry.all().stream().filter(d->d.customModelData()==entry.getKey()).findFirst().orElseThrow();
            assertEquals(entry.getValue(),definition.slot());
            assertEquals(entry.getKey().intValue(),definition.customModelData());
            for(var resource:List.of(definition.modelResource(),definition.textureResource(),definition.animationResource())) {
                try(var input=AxialUtilsClient.class.getResourceAsStream("/assets/"+resource.getNamespace()+"/"+resource.getPath())) {
                    assertNotNull(input,resource.toString());
                }
            }
        }
        assertEquals(ArmorCosmeticRenderMode.FULL_MODEL,ArmorCosmeticRegistry.all().stream().filter(d->d.customModelData()==225).findFirst().orElseThrow().renderMode());
        assertEquals(ArmorCosmeticRenderMode.FULL_MODEL,ArmorCosmeticRegistry.all().stream().filter(d->d.customModelData()==212).findFirst().orElseThrow().renderMode());
    }

    @Test void startupConnectsDefinitionsAnimatableAndPlayerRenderLayer() throws Exception {
        var calls=new HashSet<String>();
        try(var input=AxialUtilsClient.class.getResourceAsStream("AxialUtilsClient.class")) {
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions) {
                    if(!name.equals("onInitializeClient"))return null;
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public void visitMethodInsn(int opcode,String owner,String name,String descriptor,boolean itf) {calls.add(owner+"."+name);}
                        @Override public void visitInvokeDynamicInsn(String name,String descriptor,Handle bootstrap,Object... args) {
                            for(var arg:args)if(arg instanceof Handle h)calls.add(h.getOwner()+"."+h.getName());
                        }
                    };
                }
            },0);
        }
        assertTrue(calls.contains("org/axial/axialutils/client/AxialClientBootstrap.registerArmorCosmetics"));
        assertTrue(calls.contains("org/axial/axialutils/client/cosmetics/ArmorCosmeticItem.registerSyncedAnimatable"));
        assertTrue(calls.contains("org/axial/axialutils/client/cosmetics/ArmorCosmeticFeatureRenderer.register"));
        assertTrue(calls.contains("net/fabricmc/fabric/api/event/Event.register"));
    }
}
