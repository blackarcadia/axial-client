package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import static org.junit.jupiter.api.Assertions.*;

/** Check the real renderer bytecode: compilation alone cannot validate a mixin invocation target. */
class DualWieldRenderTargetTest {
    @Test void wrapperTargetsTheActualRenderCallsForBothHands()throws Exception {
        String[] method={null},target={null};
        try(var input=getClass().getResourceAsStream("/com/axial/cosmetics/mixin/ItemInHandRendererDualWieldMixin.class")){
            assertNotNull(input);
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9){
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions){
                    return new MethodVisitor(Opcodes.ASM9){
                        @Override public AnnotationVisitor visitAnnotation(String desc,boolean visible){
                            if(!desc.endsWith("/WrapOperation;"))return null;
                            return new AnnotationVisitor(Opcodes.ASM9){
                                @Override public AnnotationVisitor visitArray(String name){
                                    if(name.equals("method"))return new AnnotationVisitor(Opcodes.ASM9){@Override public void visit(String n,Object value){method[0]=(String)value;}};
                                    if(name.equals("at"))return new AnnotationVisitor(Opcodes.ASM9){
                                        @Override public AnnotationVisitor visitAnnotation(String n,String d){return at();}
                                    };
                                    return null;
                                }
                                @Override public AnnotationVisitor visitAnnotation(String name,String desc){return name.equals("at")?at():null;}
                                private AnnotationVisitor at(){return new AnnotationVisitor(Opcodes.ASM9){@Override public void visit(String n,Object value){if(n.equals("target"))target[0]=(String)value;}};}
                            };
                        }
                    };
                }
            },0);
        }
        assertNotNull(method[0]);assertNotNull(target[0]);
        int ownerEnd=target[0].indexOf(';');String owner=target[0].substring(1,ownerEnd),invocation=target[0].substring(ownerEnd+1);
        int[] calls={0};
        try(var input=getClass().getResourceAsStream("/"+owner+".class")){
            assertNotNull(input);
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9){
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions){
                    if(!(name+descriptor).equals(method[0]))return null;
                    return new MethodVisitor(Opcodes.ASM9){
                        @Override public void visitMethodInsn(int opcode,String actualOwner,String name,String descriptor,boolean itf){
                            if(actualOwner.equals(owner)&&(name+descriptor).equals(invocation))calls[0]++;
                        }
                    };
                }
            },0);
        }
        assertTrue(calls[0]>=2,"The mixin must intercept both hand-render calls in this Minecraft version; found "+calls[0]);
    }
}
