package com.zigythebird.bendable_cuboids.mixin.playeranim;
import com.zigythebird.bendable_cuboids.impl.compatibility.PlayerBendHelper;
import com.zigythebird.playeranim.accessors.ICapeLayer;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.*;
@Mixin(PlayerEntityModel.class)
public class PlayerCapeModelMixin_playerAnim implements ICapeLayer {
 @Shadow @Final private ModelPart cloak;
 @Override public void applyBend(AvatarAnimManager manager,float bend) {
  if(Math.abs(bend)>1.0e-4f){float torso=manager.get3DTransform(new PlayerAnimBone("torso")).getBend();if(torso<0)bend+=torso;}
  PlayerBendHelper.bend(cloak,bend);
 }
 @Override public void resetBend(){PlayerBendHelper.resetBend(cloak);}
}
