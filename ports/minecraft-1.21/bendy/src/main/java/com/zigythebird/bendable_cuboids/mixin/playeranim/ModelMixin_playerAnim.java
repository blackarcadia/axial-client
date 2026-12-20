package com.zigythebird.bendable_cuboids.mixin.playeranim;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zigythebird.bendable_cuboids.api.*;
import com.zigythebird.playeranim.compat.RenderContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(net.minecraft.client.render.entity.model.AnimalModel.class)
public abstract class ModelMixin_playerAnim {
 @WrapMethod(method="render")
 private void bc$render(MatrixStack matrices, VertexConsumer vertices,int light,int overlay,int color,Operation<Void> original) {
  var state=RenderContext.current();
  boolean active=state!=null&&state.playerAnimLib$getAnimManager()!=null&&state.playerAnimLib$getAnimManager().isActive();
  if(!((Object)this instanceof PlayerEntityModel<?> model)){original.call(matrices,vertices,light,overlay,color);return;}
  if(active) java.util.stream.Stream.of(model.head,model.hat,model.body,model.leftArm,model.rightArm,model.leftLeg,model.rightLeg,model.jacket,model.leftSleeve,model.rightSleeve,model.leftPants,model.rightPants).forEach(p->((SodiumHelper)p).bc$useSodiumRendering(false));
  try {original.call(matrices,vertices,light,overlay,color);}
  finally {if(active)java.util.stream.Stream.of(model.head,model.hat,model.body,model.leftArm,model.rightArm,model.leftLeg,model.rightLeg,model.jacket,model.leftSleeve,model.rightSleeve,model.leftPants,model.rightPants).forEach(p->((SodiumHelper)p).bc$useSodiumRendering(true));}
 }
}
