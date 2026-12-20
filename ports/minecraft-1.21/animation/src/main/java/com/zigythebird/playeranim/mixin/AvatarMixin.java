package com.zigythebird.playeranim.mixin;

import com.zigythebird.playeranim.accessors.*;
import com.zigythebird.playeranim.animation.AvatarAnimManager;
import com.zigythebird.playeranim.api.*;
import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import java.util.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AvatarMixin implements IAnimatedAvatar,IAvatarAnimationState {
    @Unique private final Map<Identifier,IAnimation> playerAnimLib$animationData=new HashMap<>();
    @Unique private AvatarAnimManager playerAnimLib$manager=playerAnimLib$createManager();
    @Unique private boolean playerAnimLib$firstPerson;
    @Unique private AvatarAnimManager playerAnimLib$createManager() {
        var player=(AbstractClientPlayerEntity)(Object)this;var manager=new AvatarAnimManager(player);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.prepareAnimations(player,manager,playerAnimLib$animationData);
        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.invoker().registerAnimation(player,manager);
        return manager;
    }
    @Override public AvatarAnimManager playerAnimLib$getAnimManager(){return playerAnimLib$manager;}
    @Override public IAnimation playerAnimLib$getAnimation(Identifier id){return playerAnimLib$animationData.get(id);}
    @Override public void playerAnimLib$setAnimManager(AvatarAnimManager value){playerAnimLib$manager=value;}
    @Override public boolean playerAnimLib$isFirstPersonPass(){return playerAnimLib$firstPerson;}
    @Override public void playerAnimLib$setFirstPersonPass(boolean value){playerAnimLib$firstPerson=value;}
    @Inject(method="tick",at=@At("TAIL"))
    private void playerAnimLib$tick(CallbackInfo ci){playerAnimLib$manager.handleAnimations(0,true,ClientUtil.shouldBeFirstPersonPass());}
}
