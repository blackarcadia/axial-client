package com.zigythebird.playeranim.mixin.firstPerson;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zigythebird.playeranim.util.ClientUtil;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldRenderer.class)
public class LevelRendererMixin {
    @ModifyExpressionValue(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Camera;isThirdPerson()Z"))
    private boolean playerAnimLib$renderAnimatedBody(boolean original,@Local(argsOnly=true) Camera camera) {
        return original||ClientUtil.shouldBeFirstPersonPass(camera);
    }
}
