package com.axial.cosmetics.client;

import com.axial.cosmetics.data.CosmeticManager;
import com.axial.compat.FeatureRenderer;
import com.axial.compat.PlayerEntityRenderState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import java.util.*;

/** One feature catalogue for both real players and detached wardrobe previews. */
public final class CosmeticFeatureSet {
    private CosmeticFeatureSet() {}
    public static List<FeatureRenderer<PlayerEntityRenderState,?>> create(FeatureRendererContext<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> playerRenderer,CosmeticManager manager) {
        var result=new ArrayList<FeatureRenderer<PlayerEntityRenderState,?>>();
        result.add(new CosmeticFeatureRenderer(playerRenderer, manager));
        result.add(new com.axial.cosmetics.client.AuraFeatureRenderer(playerRenderer));
        result.add(new com.axial.cosmetics.client.SwimBandsFeatureRenderer(playerRenderer));
        result.add(new com.axial.cosmetics.client.DuckHandsFeatureRenderer(playerRenderer));
        result.add(new com.axial.cosmetics.client.BunnyHandsFeatureRenderer(playerRenderer));
        result.add(new com.axial.cosmetics.client.WhiteKicksFeatureRenderer(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.whiteSneakers(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.blackSneakers(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.korgie(playerRenderer));
        result.add(new com.axial.cosmetics.client.CowboyHatFeatureRenderer(playerRenderer));
        result.add(com.axial.cosmetics.client.CowboyHatFeatureRenderer.glasses3d(playerRenderer));
        result.add(com.axial.cosmetics.client.CowboyHatFeatureRenderer.redSnorkle(playerRenderer));
        result.add(com.axial.cosmetics.client.CowboyHatFeatureRenderer.blueSnorkle(playerRenderer));
        result.add(com.axial.cosmetics.client.CowboyHatFeatureRenderer.santaHat(playerRenderer));
        result.add(com.axial.cosmetics.client.CowboyHatFeatureRenderer.blackHalo(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.santaBoots(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.flippers(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.winterBoots(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.yuletideBoots(playerRenderer));
        result.add(com.axial.cosmetics.client.WhiteKicksFeatureRenderer.bunnySlipper(playerRenderer));
        result.add(new com.axial.cosmetics.client.RibcageFeatureRenderer(playerRenderer));
        result.add(com.axial.cosmetics.client.RibcageFeatureRenderer.steggy(playerRenderer));
        result.add(new com.axial.cosmetics.client.BackpackFeatureRenderer(playerRenderer));
        result.add(com.axial.cosmetics.client.BackpackFeatureRenderer.snowFeathers(playerRenderer));
        result.add(new com.axial.cosmetics.client.ShoulderPetFeatureRenderer(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.ghostlyGhost(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.pookles(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.ufo(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.whiteGhost(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.snowmansGoldenPot(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.greenSlime(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.redSlime(playerRenderer));
        result.add(com.axial.cosmetics.client.ShoulderPetFeatureRenderer.blueSlime(playerRenderer));
        return List.copyOf(result);
    }
}
