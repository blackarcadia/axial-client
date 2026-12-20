package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.HuskEntityRenderer;

import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Identifier;

public final class AlienHuskEntityRenderer extends HuskEntityRenderer {
    private static final String ALIEN_TAG = "prisonscore_alien";
    private static final Identifier ALIEN_TEXTURE = AxialCosmetics.id("textures/entity/zombie/prisonscore_alien.png");

    public AlienHuskEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override public Identifier getTexture(ZombieEntity entity) {
        Team team=entity.getScoreboardTeam();
        return entity.getCommandTags().contains(ALIEN_TAG)||(team!=null&&ALIEN_TAG.equals(team.getName()))?ALIEN_TEXTURE:super.getTexture(entity);
    }
}
