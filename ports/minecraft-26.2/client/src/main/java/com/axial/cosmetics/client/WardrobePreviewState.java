package com.axial.cosmetics.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** A detached mannequin. The queued GUI render carries its own cosmetic selection. */
final class WardrobePreviewState extends AvatarRenderState {
    static final PlayerSkin CARD_SKIN=new PlayerSkin(new ClientAsset.ResourceTexture(
            Identifier.fromNamespaceAndPath("axial_cosmetics","wardrobe_mannequin"),
            Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/wardrobe_mannequin.png")),
            null,null,PlayerModelType.WIDE,false);
    final WardrobeAura aura;
    final java.util.List<WardrobeAccessory> accessories;

    WardrobePreviewState(WardrobeItem item,PlayerSkin skin,float age,float yaw) {
        this(item.cape(),item.aura(),item.accessory()==null?java.util.List.of():java.util.List.of(item.accessory()),skin,age,yaw);
    }

    static WardrobePreviewState mannequin(float age,float yaw) {
        return new WardrobePreviewState(null,null,java.util.List.of(),CARD_SKIN,age,yaw);
    }
    static WardrobePreviewState equipped(PlayerSkin skin,float age,float yaw) {
        return new WardrobePreviewState(WardrobePreferences.current(),WardrobePreferences.currentAura(),
                WardrobePreferences.currentAccessories(),skin,age,yaw);
    }

    private WardrobePreviewState(WardrobeCape cape,WardrobeAura aura,java.util.List<WardrobeAccessory> accessories,
                                 PlayerSkin skin,float age,float yaw) {
        this.aura=aura;
        this.accessories=java.util.List.copyOf(accessories);
        entityType=net.minecraft.world.entity.EntityTypes.PLAYER;
        boundingBoxWidth=.6f;boundingBoxHeight=1.8f;eyeHeight=1.62f;
        lightCoords=0xF000F0;
        this.ageInTicks=age;
        bodyRot=yaw;
        this.skin=new PlayerSkin(skin.body(),cape==null?null:cape.asset(age),
                null,skin.model(),skin.secure());
        showCape=cape!=null&&!CapeObstruction.wardrobeBlocks(this.accessories);
        // A little lift keeps the cape face clear of the mannequin's legs.
        capeFlap=8;
    }
}
