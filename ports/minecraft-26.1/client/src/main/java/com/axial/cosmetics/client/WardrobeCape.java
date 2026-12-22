package com.axial.cosmetics.client;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Bundled cape catalogue and UUID entitlements. */
enum WardrobeCape {
    GOLD_OWNER("gold_owner", "Gold Owner", "OWNER EXCLUSIVE", "creator_cape",
            "6a9cccc8-8e00-4a73-bd37-1121f81b0674"),
    ADMIN("admin", "Admin", "ADMIN EXCLUSIVE", "admin_cape",
            "6a9cccc8-8e00-4a73-bd37-1121f81b0674",
            "8ef7a848-7c77-4449-92a9-b2fb30b4cfad",
            "a0e00d14-fce1-4ed2-9577-d83a3feedfee"),
    STAFF("staff", "STAFF", "STAFF EXCLUSIVE", "staff_cape",
            "6a9cccc8-8e00-4a73-bd37-1121f81b0674",
            "8ef7a848-7c77-4449-92a9-b2fb30b4cfad",
            "a0e00d14-fce1-4ed2-9577-d83a3feedfee",
            "8d79d555-75e5-4456-bbc4-0268e1d21659"),
    LUNAR_RAVEN("lunar_raven", "Lunar Raven", "EXCLUSIVE CAPE", "lunar_raven_cape",
            "499b254f-45e3-4ad9-b1ed-6a388b56410c"),
    PURRR("purrr", "Purrr", "CAPE", "purrr_cape", 1),
    DUCKING_AROUND("ducking_around", "Ducking Around", "CAPE", "ducking_around_cape", 1),
    MAGENTA_CITY("magenta_city", "Magenta City", "CAPE", "magenta_city_cape", 1),
    CHEETAH_SUNSET("cheetah_sunset", "Cheetah Sunset", "CAPE", "cheetah_sunset_cape", 1),
    TOXIC_CIRCUIT("toxic_circuit", "Toxic Circuit", "CAPE", "toxic_circuit_cape", 1),
    SUNFORGE_SCARAB("sunforge_scarab", "Sunforge Scarab", "CAPE", "sunforge_scarab_cape", 1),
    SPECTRAL_DRAGON("spectral_dragon", "Spectral Dragon", "CAPE", "spectral_dragon_cape", 1),
    OCEAN_LEAP("ocean_leap", "Ocean Leap", "CAPE", "ocean_leap_cape", 1),
    CORAL_TURTLE("coral_turtle", "Coral Turtle", "CAPE", "coral_turtle_cape", 1),
    SUNSET_BREACH("sunset_breach", "Sunset Breach", "CAPE", "sunset_breach_cape", 1),
    MIDNIGHT_JELLY("midnight_jelly", "Midnight Jelly", "CAPE", "midnight_jelly_cape", 1),
    MIDNIGHT_MOGGY("midnight_moggy", "Midnight Moggy", "CAPE", "midnight_moggy_cape", 1),
    GINGER_SNOOZE("ginger_snooze", "Ginger Snooze", "CAPE", "ginger_snooze_cape", 1),
    BLOSSOM_PAWS("blossom_paws", "Blossom Paws", "CAPE", "blossom_paws_cape", 1),
    COSMIC_TUXEDO("cosmic_tuxedo", "Cosmic Tuxedo", "CAPE", "cosmic_tuxedo_cape", 1),
    FROST_WHISKERS("frost_whiskers", "Frost Whiskers", "CAPE", "frost_whiskers_cape", 1);

    final String id, label, badge;
    private final Set<UUID> owners;
    private final List<ClientAsset.Texture> frames;
    WardrobeCape(String id,String label,String badge,String texture,String... uuids) {
        this(id,label,badge,texture,16,uuids);
    }
    WardrobeCape(String id,String label,String badge,String texture,int frameCount,String... uuids) {
        this.id=id;this.label=label;this.badge=badge;
        owners=java.util.Arrays.stream(uuids).map(UUID::fromString).collect(java.util.stream.Collectors.toUnmodifiableSet());
        frames=IntStream.range(0,frameCount).mapToObj(i->(ClientAsset.Texture)new ClientAsset.ResourceTexture(
                Identifier.fromNamespaceAndPath("axial_cosmetics",texture+"_"+i),Identifier.fromNamespaceAndPath("axial_cosmetics","textures/entity/"+texture+(i==0?"":"_"+i)+".png"))).toList();
    }
    record Preview(Identifier texture,int width,int height) {}
    Preview preview(){return this==PURRR?new Preview(Identifier.fromNamespaceAndPath("axial_cosmetics","textures/gui/purrr_preview.png"),601,1209):null;}
    boolean ownedBy(UUID uuid) {return uuid!=null&&CosmeticAssignments.owns(uuid,id,owners.contains(uuid));}
    static List<WardrobeCape> owned(UUID uuid) {return java.util.Arrays.stream(values()).filter(cape->cape.ownedBy(uuid)).toList();}
    static WardrobeCape defaultFor(UUID uuid) {return owned(uuid).stream().findFirst().orElse(null);}
    static WardrobeCape fromId(String id) {return java.util.Arrays.stream(values()).filter(cape->cape.id.equals(id)).findFirst().orElse(null);}
    ClientAsset.Texture asset(float age) {return frames.get(CreatorCosmetics.frameIndex(age)%frames.size());}
    Identifier texture(float age) {return asset(age).texturePath();}
    boolean hasTexture(PlayerSkin textures) {return textures!=null&&textures.cape()!=null&&frames.contains(textures.cape());}
    PlayerSkin apply(UUID uuid,PlayerSkin original,float age) {
        if(!ownedBy(uuid)||original==null)return original;
        return new PlayerSkin(original.body(),asset(age),original.elytra(),original.model(),original.secure());
    }
}
