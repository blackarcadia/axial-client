package com.axial.cosmetics.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;

/** Match the same worn-item registry as Prisonscore's Geo armour renderer. */
public final class ItemSkinConflict {
    private ItemSkinConflict(){}
    public static boolean hasSkin(ItemStack stack,EquipmentSlot slot){return ArmorCosmeticRegistry.find(stack,slot).isPresent();}
    public static boolean hidesCosmetics(AvatarRenderState state,java.util.Set<com.axial.cosmetics.data.CosmeticSlot> slots){
        return slots.stream().anyMatch(slot->switch(slot){
            case HEAD -> hasSkin(state.headEquipment,EquipmentSlot.HEAD);
            case CHEST,LEFT_ARM,RIGHT_ARM,BACKPACK -> hasSkin(state.chestEquipment,EquipmentSlot.CHEST);
            case LEGS -> hasSkin(state.legsEquipment,EquipmentSlot.LEGS);
            case PET,NAMETAG -> false;
            case BOOTS -> hasSkin(state.feetEquipment,EquipmentSlot.FEET);
        });
    }
    public static boolean hidesCosmetics(AvatarRenderState state){
        return hasSkin(state.headEquipment,EquipmentSlot.HEAD)||hasSkin(state.chestEquipment,EquipmentSlot.CHEST)
            ||hasSkin(state.legsEquipment,EquipmentSlot.LEGS)||hasSkin(state.feetEquipment,EquipmentSlot.FEET);
    }
}
