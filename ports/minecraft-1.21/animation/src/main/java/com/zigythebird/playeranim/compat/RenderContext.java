package com.zigythebird.playeranim.compat;

import com.zigythebird.playeranim.accessors.IAvatarAnimationState;
import net.minecraft.client.network.AbstractClientPlayerEntity;

/** Scoped render actor, also available to held-item/model callbacks without an actor argument. */
public final class RenderContext {
    private static final ThreadLocal<IAvatarAnimationState> CURRENT=new ThreadLocal<>();
    private RenderContext() {}
    public static IAvatarAnimationState current(){return CURRENT.get();}
    public static void render(IAvatarAnimationState state,Runnable draw) {
        var previous=CURRENT.get();CURRENT.set(state);
        try {draw.run();}finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
    }
}
