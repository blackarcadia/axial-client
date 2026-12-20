package com.axial.compat;

import com.axial.cosmetics.client.EmoteCosmeticVisibility;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Axial's per-draw cosmetic data, populated from the immediate 1.21 player. */
public class PlayerEntityRenderState implements EmoteCosmeticVisibility,com.zigythebird.playeranim.accessors.IAvatarAnimationState {
    public int id,light=0xF000F0;
    public float age,bodyYaw,width=.6f,height=1.8f,standingEyeHeight=1.62f,field_53536;
    public boolean invisible,spectator,capeVisible=true;
    public EntityType<?> entityType=EntityType.PLAYER;
    public double x,y,z;
    public Text displayName;
    public SkinTextures skinTextures;
    public ItemStack equippedHeadStack=ItemStack.EMPTY,equippedChestStack=ItemStack.EMPTY,
            equippedLegsStack=ItemStack.EMPTY,equippedFeetStack=ItemStack.EMPTY;
    private float partialTick;
    private boolean emoting,firstPerson;
    private com.zigythebird.playeranim.animation.AvatarAnimManager animations;
    @Override public boolean playerAnimLib$isFirstPersonPass(){return firstPerson;}
    @Override public void playerAnimLib$setFirstPersonPass(boolean value){firstPerson=value;}
    @Override public void playerAnimLib$setAnimManager(com.zigythebird.playeranim.animation.AvatarAnimManager value){animations=value;}
    @Override public com.zigythebird.playeranim.animation.AvatarAnimManager playerAnimLib$getAnimManager(){return animations;}
    public float getPartialTick(){return partialTick;}
    @Override public boolean axial$emoting(){return emoting;}
    @Override public void axial$setEmoting(boolean value){emoting=value;}
    public static PlayerEntityRenderState capture(AbstractClientPlayerEntity player,float tickDelta) {
        var state=new PlayerEntityRenderState();
        state.id=player.getId();state.age=player.age+tickDelta;state.partialTick=tickDelta;
        state.bodyYaw=player.bodyYaw;state.invisible=player.isInvisible();state.spectator=player.isSpectator();
        state.x=player.getX();state.y=player.getY();state.z=player.getZ();state.displayName=player.getDisplayName();
        state.skinTextures=player.getSkinTextures();
        state.animations=((com.zigythebird.playeranim.accessors.IAnimatedAvatar)player).playerAnimLib$getAnimManager();
        state.emoting=((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)player).isPlayingEmote();
        state.equippedHeadStack=player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD);
        state.equippedChestStack=player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
        state.equippedLegsStack=player.getEquippedStack(net.minecraft.entity.EquipmentSlot.LEGS);
        state.equippedFeetStack=player.getEquippedStack(net.minecraft.entity.EquipmentSlot.FEET);
        return state;
    }
}
