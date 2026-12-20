package com.axial.validation.mixin;
import com.axial.validation.PortValidation;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GameRenderer.class)
public class PortValidationFrameMixin {
    @Inject(method="render",at=@At("RETURN"))
    private void axial$validateFrame(CallbackInfo ci){PortValidation.validateFrame();}
}
