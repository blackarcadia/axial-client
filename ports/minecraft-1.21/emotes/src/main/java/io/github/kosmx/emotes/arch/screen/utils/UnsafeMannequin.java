package io.github.kosmx.emotes.arch.screen.utils;

import com.mojang.authlib.GameProfile;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.util.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.*;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.tag.TagKey;
import org.jetbrains.annotations.Nullable;

/** Detached 1.21 preview player; no live player, inventory or server state is changed. */
public class UnsafeMannequin extends OtherClientPlayerEntity {
    private final Supplier<SkinTextures> previewSkin;
    public UnsafeMannequin(@Nullable ClientWorld world,GameProfile profile) {
        super(Objects.requireNonNullElse(world,UnsafeClientLevel.INSTANCE),profile);
        previewSkin=MinecraftClient.getInstance().getSkinProvider().getSkinTexturesSupplier(profile);
    }
    @Override public SkinTextures getSkinTextures(){return previewSkin==null?DefaultSkinHelper.getSkinTextures(getGameProfile()):previewSkin.get();}
    @Override public boolean isInvisibleTo(PlayerEntity player){return true;}
    @Override public boolean isPartVisible(PlayerModelPart part){return true;}
    public void initEmotePerspective() {}
    @Override public boolean updateMovementInFluid(TagKey<Fluid> tag,double scale){return false;}
    @Override protected boolean updateWaterState(){return false;}
    @Override public void baseTick(){age++;}
    @Override public void tickMovement() {}
    @Override public boolean isCustomNameVisible(){return false;}
    @Override public BlockState getBlockStateAtPos(){return Blocks.VOID_AIR.getDefaultState();}
}
