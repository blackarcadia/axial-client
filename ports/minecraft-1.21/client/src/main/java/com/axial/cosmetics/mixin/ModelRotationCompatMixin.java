package com.axial.cosmetics.mixin;
import com.axial.compat.ExtendedModelRotation;
import net.minecraft.client.render.model.json.ModelRotation;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.*;
@Mixin(ModelRotation.class)
public class ModelRotationCompatMixin implements ExtendedModelRotation {
    @Unique private Matrix4f axial$extendedRotation;
    public Matrix4f axial$rotation(){return axial$extendedRotation;}
    public void axial$rotation(Matrix4f matrix){axial$extendedRotation=matrix;}
}
