package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.resources.Identifier;
import com.axial.cosmetics.data.CosmeticSlot;

/** Independently equipped, server-granted model cosmetics. */
enum WardrobeAccessory {
    SNOWBALL("snowball","Snowball","NAMETAG",CosmeticSlot.NAMETAG),
    ARCADE("arcade","Arcade","NAMETAG",CosmeticSlot.NAMETAG),
    HEART("heart","<3","NAMETAG",CosmeticSlot.NAMETAG),
    SHERIF("sherif","Sherif","NAMETAG",CosmeticSlot.NAMETAG),
    CHRISTMAS_TREE("christmas_tree","Christmas Tree","NAMETAG",CosmeticSlot.NAMETAG),
    BLUE_SNORKLE("blue_snorkle","Blue Snorkle","HEADWEAR",CosmeticSlot.HEAD),
    RED_SNORKLE("red_snorkle","Red Snorkle","HEADWEAR",CosmeticSlot.HEAD),
    GLASSES_3D("3d_glasses","3D Glasses","GLASSES",CosmeticSlot.HEAD),
    BUNNY_SLIPPER("bunny_slipper","Bunny Slipper","SLIPPERS",CosmeticSlot.BOOTS),
    YULETIDE_BOOTS("yuletide_boots","Yuletide Boots","BOOTS",CosmeticSlot.BOOTS),
    WINTER_BOOTS("winter_boots","Winter Boots","BOOTS",CosmeticSlot.BOOTS),
    FLIPPERS("flippers","Flippers","FLIPPERS",CosmeticSlot.BOOTS),
    KORGIE("korgie","Korgie","SLIPPERS",CosmeticSlot.BOOTS),
    SNOW_FEATHERS("snow_feathers","Snow Feathers","WINGS",CosmeticSlot.BACKPACK),
    SACK_OF_PRESENTS("sack_of_presents","Sack Of Presents","BACKPACK",CosmeticSlot.BACKPACK),
    SANTA_HAT("santa_hat","Santa Hat","HAT",CosmeticSlot.HEAD),
    SANTA_BOOTS("santa_boots","Santa Boots","BOOTS",CosmeticSlot.BOOTS),
    BLACK_HALO("black_halo","Black Halo","HEADWEAR",CosmeticSlot.HEAD),
    COWBOY_HAT("cowboy_hat","Cowboy Hat","HAT",CosmeticSlot.HEAD),
    BUNNY_HANDS("bunny_hands","Bunny Hands","GLOVES",CosmeticSlot.LEFT_ARM,CosmeticSlot.RIGHT_ARM),
    DUCK_HANDS("duck_hands","Duck Hands","GLOVES",CosmeticSlot.LEFT_ARM,CosmeticSlot.RIGHT_ARM),
    SWIM_BANDS("swim_bands","Swim Bands","ARM BANDS",CosmeticSlot.LEFT_ARM,CosmeticSlot.RIGHT_ARM),
    WHITE_KICKS("white_kicks","White Kicks","SNEAKERS",500,CosmeticSlot.BOOTS),
    WHITE_SNEAKERS("white_sneakers","White Sneakers","SNEAKERS",CosmeticSlot.BOOTS),
    BLACK_SNEAKERS("black_sneakers","Black Sneakers","SNEAKERS",CosmeticSlot.BOOTS),
    STEGGY("steggy","Steggy","BACKPACK",CosmeticSlot.BACKPACK),
    RIBCAGE("ribcage","Ribcage","CHEST",CosmeticSlot.CHEST),
    GREEN_SLIME("green_slime","Green Slime","SHOULDER PET",CosmeticSlot.PET),
    RED_SLIME("red_slime","Red Slime","SHOULDER PET",CosmeticSlot.PET),
    BLUE_SLIME("blue_slime","Blue Slime","SHOULDER PET",CosmeticSlot.PET),
    PINK_SLIME("pink_slime","Pink Slime","SHOULDER PET",CosmeticSlot.PET),
    GHOSTLY_GHOST("ghostly_ghost","Ghostly Ghost","SHOULDER PET",CosmeticSlot.PET),
    WHITE_GHOST("white_ghost","White Ghost","SHOULDER PET",CosmeticSlot.PET),
    UFO("ufo","UFO","SHOULDER PET",CosmeticSlot.PET),
    SNOWMANS_GOLDEN_POT("snowmans_golden_pot","Snowmans Golden Pot","SHOULDER PET",CosmeticSlot.PET),
    POOKLES("pookles","Pookles","SHOULDER PET",CosmeticSlot.PET);
    final String id,label,badge;
    final Set<CosmeticSlot> slots;
    final int previewSize;
    WardrobeAccessory(String id,String label,String badge,CosmeticSlot... slots){this(id,label,badge,128,slots);}
    WardrobeAccessory(String id,String label,String badge,int previewSize,CosmeticSlot... slots){this.id=id;this.label=label;this.badge=badge;this.previewSize=previewSize;this.slots=Set.copyOf(Arrays.asList(slots));}
    // Display categories are independent of the slot used to equip and render an item.
    WardrobeCategory category(){
        if(this==SNOW_FEATHERS)return WardrobeCategory.WINGS;
        if(slots.contains(CosmeticSlot.NAMETAG))return WardrobeCategory.NAMETAGS;
        if(slots.contains(CosmeticSlot.HEAD))return WardrobeCategory.HEADWEAR;
        if(slots.contains(CosmeticSlot.PET))return WardrobeCategory.PETS;
        return WardrobeCategory.OUTFITS;
    }
    boolean ownedBy(UUID uuid){return uuid!=null&&CosmeticAssignments.owns(uuid,id,false);}
    Identifier preview(){return Identifier.fromNamespaceAndPath("axial_cosmetics","textures/gui/"+id+"_preview.png");}
    static WardrobeAccessory fromId(String id){return Arrays.stream(values()).filter(a->a.id.equals(id)).findFirst().orElse(null);}
    static List<WardrobeAccessory> owned(UUID uuid){return Arrays.stream(values()).filter(a->a.ownedBy(uuid)).toList();}
}
