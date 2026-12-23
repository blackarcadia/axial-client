package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.TitleScreenMenuLayoutMixin;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static org.junit.jupiter.api.Assertions.*;

class TitleScreenRealmsNewsTest {
    @Test void customTitleMenuDisablesTheNativeNotificationGate() throws Exception {
        var hook = TitleScreenMenuLayoutMixin.class.getDeclaredMethod("axial$hideRealmsNotifications", CallbackInfoReturnable.class);
        hook.setAccessible(true);
        var result = new CallbackInfoReturnable<Boolean>("realmsNotificationsEnabled", true, true);
        hook.invoke(new TitleScreenMenuLayoutMixin() {}, result);
        assertTrue(result.isCancelled()); assertFalse(result.getReturnValue());
    }
    @Test void nativeRenderingAndInputBothUseThatGate() throws Exception {
        var renderer = new ClassNode();
        try (var in = getClass().getResourceAsStream("/net/minecraft/client/gui/screens/TitleScreen.class")) {
            assertNotNull(in); new ClassReader(in).accept(renderer,0);
        }
        assertTrue(renderer.methods.stream().anyMatch(m -> m.name.equals("realmsNotificationsEnabled") && m.desc.equals("()Z")));
        for (String name : new String[]{"extractRenderState", "mouseClicked", "tick"}) {
            var method = renderer.methods.stream().filter(m -> m.name.equals(name)).findFirst().orElseThrow();
            assertTrue(java.util.stream.StreamSupport.stream(method.instructions.spliterator(),false)
                    .anyMatch(i -> i instanceof MethodInsnNode call && call.name.equals("realmsNotificationsEnabled") && call.desc.equals("()Z")), name);
        }
    }
}
