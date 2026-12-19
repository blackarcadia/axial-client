package com.axial.cosmetics.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelManagerCustomItemMixin {
    @Unique
    private static final Identifier CUSTOM_MODEL_DATA_6003_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "custom_model_data_6003");
    @Unique
    private static final Identifier CUSTOM_MODEL_DATA_6002_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "custom_model_data_6002");
    @Unique
    private static final Identifier CUSTOM_MODEL_DATA_6001_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "custom_model_data_6001");
    @Unique
    private static final Identifier CUSTOM_MODEL_DATA_316_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "custom_model_data_316");
    @Unique
    private static final Identifier KROKS_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "kroks");
    @Unique
    private static final Identifier SACKOFGOODIES_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "sackofgoodies");
    @Unique
    private static final Identifier COWBOYBOOTS_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "cowboyboots");
    @Unique
    private static final Identifier PUMPKINBOMB_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "pumpkinbomb");
    @Unique
    private static final Identifier TEDDYBEAR_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "teddybear");
    @Unique
    private static final Identifier LABOTOMY_TABLE_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "labotomytable");
    @Unique
    private static final Identifier BOOM_BLOCK_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "boomblock");
    @Unique
    private static final Identifier BROODMOTHER_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "broodmother");
    @Unique
    private static final Identifier REINDEERANTLERS_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "reindeerantlers");
    @Unique
    private static final Identifier KNIGHTSHELMET_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "knightshelmet");
    @Unique
    private static final Identifier BONECRUSHER_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "bonecrusher");
    @Unique
    private static final Identifier SOULCOLLECTOR_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "soulcollector");
    @Unique
    private static final Identifier JOLLYCANE_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "jollycane");
    @Unique
    private static final Identifier TURKEYBONE_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "turkeybone");
    @Unique
    private static final Identifier KNIGHTSBOOTS_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "knightsboots");
    @Unique
    private static final Identifier SCAVENGERTICKET_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "scavengerticket");
    @Unique
    private static final Identifier DIAMONDNECKLACE_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "diamondnecklace");
    @Unique
    private static final Identifier FIRECRACKER_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "firecracker");
    @Unique
    private static final Identifier CHAINBELT_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "chainbelt");
    @Unique
    private static final Identifier PIEBELT_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "piebelt");
    @Unique
    private static final Identifier MACE_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "mace");
    @Unique
    private static final Identifier LAMPSHADE_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "lampshade");
    @Unique
    private static final Identifier WITCHHAT_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "witchhat");
    @Unique
    private static final Identifier POWERBOX_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "powerbox");
    @Unique
    private static final Identifier SHOCK_THERAPY_MODEL = Identifier.fromNamespaceAndPath("axial_cosmetics", "shock_therapy");
    @Unique
    private static final String MONEY_NOTE_PACK_KEY = "PrisonsCore:money-note-pack";
    @Unique
    private static final String MONEY_NOTE_PACK_VALUE = "MONEY_NOTE_PACK";
    @Unique
    private static final Identifier MONEY_NOTE_PACK_MODEL = Identifier.fromNamespaceAndPath("minecraft", "money_note_pack");
    @Unique
    private static final Identifier BOX_OF_CHOCOLATES_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "boxofchocolates");
    private static final Identifier LOCKBOXNEW_MODEL =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "lockboxnew");

    @Redirect(
            method = {
                    "appendItemLayers",
                    "shouldPlaySwapAnimation",
                    "swapAnimationScale"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
            )
    )
    @SuppressWarnings("unchecked")
    private Object axial_cosmetics$redirectItemModelLookup(ItemStack stack, DataComponentType<?> type) {
        if (type == DataComponents.ITEM_MODEL && axial_cosmetics$isMoneyNotePack(stack)) {
            return MONEY_NOTE_PACK_MODEL;
        }
        if (type == DataComponents.ITEM_MODEL) {
            CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
            if (modelData != null && Float.valueOf(6003.0F).equals(modelData.getFloat(0))) {
                return CUSTOM_MODEL_DATA_6003_MODEL;
            }
            if (modelData != null && Float.valueOf(6002.0F).equals(modelData.getFloat(0))) {
                return CUSTOM_MODEL_DATA_6002_MODEL;
            }
            if (modelData != null && Float.valueOf(6001.0F).equals(modelData.getFloat(0))) {
                return CUSTOM_MODEL_DATA_6001_MODEL;
            }
            if (modelData != null && Float.valueOf(316.0F).equals(modelData.getFloat(0))) {
                return CUSTOM_MODEL_DATA_316_MODEL;
            }
            if (modelData != null && Float.valueOf(247.0F).equals(modelData.getFloat(0))) {
                return KROKS_MODEL;
            }
            if (modelData != null && Float.valueOf(314.0F).equals(modelData.getFloat(0))) {
                return SACKOFGOODIES_MODEL;
            }
            if (modelData != null && Float.valueOf(278.0F).equals(modelData.getFloat(0))) {
                return SOULCOLLECTOR_MODEL;
            }
            if (modelData != null && Float.valueOf(315.0F).equals(modelData.getFloat(0))) {
                return JOLLYCANE_MODEL;
            }
            if (modelData != null && Float.valueOf(313.0F).equals(modelData.getFloat(0))) {
                return TURKEYBONE_MODEL;
            }
            if (modelData != null && Float.valueOf(311.0F).equals(modelData.getFloat(0))) {
                return COWBOYBOOTS_MODEL;
            }
            if (modelData != null && Float.valueOf(31.0F).equals(modelData.getFloat(0))) {
                return COWBOYBOOTS_MODEL;
            }
            if (modelData != null && Float.valueOf(310.0F).equals(modelData.getFloat(0))) {
                return PIEBELT_MODEL;
            }
            if (modelData != null && Float.valueOf(298.0F).equals(modelData.getFloat(0))) {
                return FIRECRACKER_MODEL;
            }
            if (modelData != null && Float.valueOf(294.0F).equals(modelData.getFloat(0))) {
                return CHAINBELT_MODEL;
            }
            if (modelData != null && Float.valueOf(300.0F).equals(modelData.getFloat(0))) {
                return SCAVENGERTICKET_MODEL;
            }
            if (modelData != null && Float.valueOf(280.0F).equals(modelData.getFloat(0))) {
                return BONECRUSHER_MODEL;
            }
            if (modelData != null && Float.valueOf(295.0F).equals(modelData.getFloat(0))) {
                return KNIGHTSBOOTS_MODEL;
            }
            if (modelData != null && Float.valueOf(281.0F).equals(modelData.getFloat(0))) {
                return BROODMOTHER_MODEL;
            }
            if (modelData != null && Float.valueOf(297.0F).equals(modelData.getFloat(0))) {
                return REINDEERANTLERS_MODEL;
            }
            if (modelData != null && Float.valueOf(288.0F).equals(modelData.getFloat(0))) {
                return PUMPKINBOMB_MODEL;
            }
            if (modelData != null && Float.valueOf(290.0F).equals(modelData.getFloat(0))) {
                return LABOTOMY_TABLE_MODEL;
            }
            if (modelData != null && Float.valueOf(299.0F).equals(modelData.getFloat(0))) {
                return BOOM_BLOCK_MODEL;
            }
            if (modelData != null && Float.valueOf(291.0F).equals(modelData.getFloat(0))) {
                return TEDDYBEAR_MODEL;
            }
            if (modelData != null && Float.valueOf(289.0F).equals(modelData.getFloat(0))) {
                return BOX_OF_CHOCOLATES_MODEL;
            }
            if (modelData != null && Float.valueOf(95.0F).equals(modelData.getFloat(0))) {
                return LOCKBOXNEW_MODEL;
            }

            if (modelData != null && Float.valueOf(248.0F).equals(modelData.getFloat(0))) {
                return LAMPSHADE_MODEL;
            }
            if (modelData != null && Float.valueOf(312.0F).equals(modelData.getFloat(0))) {
                return WITCHHAT_MODEL;
            }
            if (modelData != null && Float.valueOf(249.0F).equals(modelData.getFloat(0))) {
                return POWERBOX_MODEL;
            }
            if (modelData != null && Float.valueOf(277.0F).equals(modelData.getFloat(0))) {
                return SHOCK_THERAPY_MODEL;
            }
            if (modelData != null && Float.valueOf(292.0F).equals(modelData.getFloat(0))) {
                return KNIGHTSHELMET_MODEL;
            }
            if (modelData != null && Float.valueOf(293.0F).equals(modelData.getFloat(0))) {
                return DIAMONDNECKLACE_MODEL;
            }
            if (modelData != null && Float.valueOf(296.0F).equals(modelData.getFloat(0))) {
                return MACE_MODEL;
            }
        }

        return stack.get((DataComponentType<Object>) type);
    }

    @Unique
    private static boolean axial_cosmetics$isMoneyNotePack(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return false;
        }

        CompoundTag nbt = customData.copyTag();
        return MONEY_NOTE_PACK_VALUE.equals(nbt.getString(MONEY_NOTE_PACK_KEY));
    }
}
