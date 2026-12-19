package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.RenderLayerAccessor;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import com.geckolib.constant.dataticket.DataTicket;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ShadowArmorGlint {
    public static final float STRENGTH = 1.8f;
    public static final DataTicket<GlintType> GEO_TYPE = DataTicket.create("axial_special_set_glint", GlintType.class);
    private static final String SET_KEY = "prisonscore:special-set";
    private static final String LOOTBOX_KEY = "prisonscore:lootbox_data";
    // Separate layer identities keep deferred/batched draws isolated from ordinary glint.
    private static final Map<RenderType, Map<GlintType, RenderType>> VARIANTS = new IdentityHashMap<>();
    private static final Map<RenderType, RenderType> ORIGINALS = new IdentityHashMap<>();
    private static final Map<RenderType, GlintType> TYPES = new IdentityHashMap<>();

    private ShadowArmorGlint() {}

    public enum GlintType {
        SHADOW,
        PROSPECTOR,
        MADDY;

        public Vector4fc modulator() {
            // Negative alpha selects recolouring in glint.fsh, not transparency.
            return switch (this) {
                case SHADOW -> new Vector4f(STRENGTH, STRENGTH, STRENGTH, -1.0f);
                case PROSPECTOR -> new Vector4f(0.5f * STRENGTH, STRENGTH, 0.0f, -1.0f);
                case MADDY -> new Vector4f(1.5f, 0.0f, 0.0f, -1.0f);
            };
        }
    }

    public static boolean matches(ItemStack stack) {
        return type(stack) != null;
    }

    public static GlintType type(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        GlintType type = data == null ? null : typeData(data.copyTag());
        // Lootbox glint applies to any base item, including unenchanted items.
        if (type == null || type == GlintType.MADDY) return type;
        if (!(stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR))) return null;
        return type;
    }

    public static boolean matchesData(CompoundTag data) {
        return typeData(data) != null;
    }

    public static GlintType typeData(CompoundTag data) {
        String lootbox = data.getStringOr(LOOTBOX_KEY, "");
        if (lootbox.isEmpty()) {
            lootbox = data.getCompoundOrEmpty("PublicBukkitValues").getStringOr(LOOTBOX_KEY, "");
        }
        if ("maddy".equals(lootbox)) return GlintType.MADDY;
        String set = data.getStringOr(SET_KEY, "");
        if (set.isEmpty()) {
            set = data.getCompoundOrEmpty("PublicBukkitValues").getStringOr(SET_KEY, "");
        }
        return switch (set) {
            case "shadow" -> GlintType.SHADOW;
            case "prospector" -> GlintType.PROSPECTOR;
            default -> null;
        };
    }

    public static RenderType variant(RenderType original) {
        return variant(original, GlintType.SHADOW);
    }

    public static RenderType variant(RenderType original, GlintType type) {
        if (isSpecial(original)) return original;
        return VARIANTS.computeIfAbsent(original, ignored -> new java.util.EnumMap<>(GlintType.class))
                .computeIfAbsent(type, glintType -> {
                    RenderType variant = RenderLayerAccessor.axial$create("axial_" + glintType.name().toLowerCase()
                                    + "_" + TYPES.size(),
                            ((RenderLayerAccessor) original).axial$getRenderSetup());
                    ORIGINALS.put(variant, original);
                    TYPES.put(variant, glintType);
                    return variant;
                });
    }

    public static boolean isShadow(RenderType layer) {
        return type(layer) == GlintType.SHADOW;
    }

    public static boolean isSpecial(RenderType layer) {
        return TYPES.containsKey(layer);
    }

    public static GlintType type(RenderType layer) {
        return TYPES.get(layer);
    }

    public static RenderType original(RenderType layer) {
        return ORIGINALS.getOrDefault(layer, layer);
    }

    public static RenderType armorLayer() {
        return variant(RenderTypes.armorEntityGlint());
    }

    public static RenderType armorLayer(GlintType type) {
        return variant(RenderTypes.armorEntityGlint(), type);
    }
}
