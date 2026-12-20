package com.axial.cosmetics.mixin;
import com.axial.compat.ExtendedModelRotation;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.client.render.model.json.ModelRotation;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BakedQuadFactory.class)
public class BakedQuadRotationCompatMixin {
    @Inject(method="rotateVertex",at=@At("HEAD"),cancellable=true)
    private void axial$rotate(Vector3f vertex,ModelRotation rotation,CallbackInfo ci){
        if(rotation==null)return;
        var matrix=((ExtendedModelRotation)(Object)rotation).axial$rotation();
        if(matrix==null)return;
        vertex.sub(rotation.origin());matrix.transformPosition(vertex);vertex.add(rotation.origin());ci.cancel();
    }
}
