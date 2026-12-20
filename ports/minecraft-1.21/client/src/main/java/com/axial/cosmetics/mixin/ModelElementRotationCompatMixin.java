package com.axial.cosmetics.mixin;
import com.axial.compat.ExtendedModelRotation;
import com.google.gson.*;
import net.minecraft.client.render.model.json.ModelRotation;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="net.minecraft.client.render.model.json.ModelElement$Deserializer")
public class ModelElementRotationCompatMixin {
    @Inject(method="deserializeRotation",at=@At("HEAD"),cancellable=true)
    private void axial$multiAxis(JsonObject element,CallbackInfoReturnable<ModelRotation> cir){
        if(!element.has("rotation"))return;
        JsonObject rotation=element.getAsJsonObject("rotation");
        if(rotation.has("axis")) {
            float angle=rotation.get("angle").getAsFloat();
            if(angle==0||angle==22.5f||angle==-22.5f||angle==45||angle==-45)return;
        }
        JsonArray xyz=rotation.getAsJsonArray("origin");
        if(xyz==null||xyz.size()!=3)throw new JsonParseException("Model rotation needs a three-coordinate origin");
        Vector3f origin=new Vector3f(xyz.get(0).getAsFloat(),xyz.get(1).getAsFloat(),xyz.get(2).getAsFloat()).div(16f);
        float x=rotation.has("x")?rotation.get("x").getAsFloat():0;
        float y=rotation.has("y")?rotation.get("y").getAsFloat():0;
        float z=rotation.has("z")?rotation.get("z").getAsFloat():0;
        if(rotation.has("axis")) {
            float angle=rotation.get("angle").getAsFloat();
            switch(rotation.get("axis").getAsString()) {
                case "x" -> x=angle;case "y" -> y=angle;case "z" -> z=angle;
                default -> throw new JsonParseException("Invalid model rotation axis");
            }
        }
        Matrix4f matrix=new Matrix4f().rotationZYX(z*0.017453292f,y*0.017453292f,x*0.017453292f);
        if(rotation.has("rescale")&&rotation.get("rescale").getAsBoolean()){
            // Same projection-based scale as the newer model loader.
            Vector3f scale=new Vector3f();
            for(int axis=0;axis<3;axis++){
                Vector3f direction=new Vector3f().setComponent(axis,1);
                matrix.transformDirection(direction);
                float maximum=Math.max(Math.abs(direction.x),Math.max(Math.abs(direction.y),Math.abs(direction.z)));
                scale.setComponent(axis,1/maximum);
            }
            matrix.scale(scale);
        }
        ModelRotation legacy=new ModelRotation(origin,Direction.Axis.X,0,false);
        ((ExtendedModelRotation)(Object)legacy).axial$rotation(matrix);
        cir.setReturnValue(legacy);
    }
}
