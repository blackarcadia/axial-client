package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HuskRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.scores.PlayerTeam;

public final class AlienHuskEntityRenderer extends HuskRenderer {
    private static final String ALIEN_TAG = "prisonscore_alien";
    private static final Identifier ALIEN_TEXTURE = AxialCosmetics.id("textures/entity/zombie/prisonscore_alien.png");

    public AlienHuskEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ZombieRenderState createRenderState() {
        return new AlienHuskRenderState();
    }

    @Override
    public void extractRenderState(Zombie entity, ZombieRenderState state, float tickProgress) {
        super.extractRenderState(entity, state, tickProgress);
        PlayerTeam team = entity.getTeam();
        // Vanilla does not sync command tags; servers can mirror the tag to this team.
        ((AlienHuskRenderState) state).alien = entity.entityTags().contains(ALIEN_TAG)
                || (team != null && ALIEN_TAG.equals(team.getName()));
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return ((AlienHuskRenderState) state).alien ? ALIEN_TEXTURE : super.getTextureLocation(state);
    }

    private static final class AlienHuskRenderState extends ZombieRenderState {
        private boolean alien;
    }
}
