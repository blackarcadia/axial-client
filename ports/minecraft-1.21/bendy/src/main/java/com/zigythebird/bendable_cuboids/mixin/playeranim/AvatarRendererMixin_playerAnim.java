package com.zigythebird.bendable_cuboids.mixin.playeranim;
import com.zigythebird.bendable_cuboids.api.IMutableModel;
import com.zigythebird.bendable_cuboids.impl.compatibility.PlayerBendHelper;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PlayerEntityRenderer.class,priority=2000)
public abstract class AvatarRendererMixin_playerAnim extends LivingEntityRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
 public AvatarRendererMixin_playerAnim(EntityRendererFactory.Context c,PlayerEntityModel<AbstractClientPlayerEntity> m,float f){super(c,m,f);}
 @Inject(method="renderArm",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V",ordinal=0))
 private void bc$hand(MatrixStack matrices,VertexConsumerProvider vertices,int light,AbstractClientPlayerEntity player,ModelPart arm,ModelPart sleeve,CallbackInfo ci) {
  var manager=((IMutableModel)getModel()).bc$getAnimation();
  if(manager==null||!manager.getFirstPersonMode().isEnabled()){PlayerBendHelper.resetBend(arm);PlayerBendHelper.resetBend(sleeve);}
 }
}
