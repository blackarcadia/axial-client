/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.List;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRenderMode;
import com.geckolib.renderer.GeoArmorRenderer;

public final class AxialClientBootstrap {
    private static final String MOD_ID = "axialutils";
    private static final String LOCKED_PACK_NAMESPACE = "axialutils";
    private static final String LOCKED_PACK_PATH = "nexo_required";

    private AxialClientBootstrap() {
    }

    public static void registerArmorCosmeticItem() {
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
                org.axial.axialutils.client.cosmetics.ArmorCosmeticItem.ID,
                org.axial.axialutils.client.cosmetics.ArmorCosmeticItem.INSTANCE);
    }

    public static void registerArmorCosmetics() {
        ArmorCosmeticRegistry.register(203, EquipmentSlot.CHEST, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/cursed_wings.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/cursed_wings.png"));
        ArmorCosmeticRegistry.register(206, EquipmentSlot.CHEST, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/dayout_pack.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/dayout_pack.png"));
        ArmorCosmeticRegistry.register(209, EquipmentSlot.CHEST, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/kryochestplate.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/kryochestplate.png"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/animations/blank.animation.json"), ArmorCosmeticRenderMode.ARMOR_SEGMENTS, List.of(GeoArmorRenderer.ArmorSegment.CHEST));
        ArmorCosmeticRegistry.register(208, EquipmentSlot.LEGS, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/utilitybelt.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/utilitybelt.png"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/animations/blank.animation.json"), ArmorCosmeticRenderMode.ARMOR_SEGMENTS, List.of(GeoArmorRenderer.ArmorSegment.CHEST));
        ArmorCosmeticRegistry.register(207, EquipmentSlot.FEET, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/kryoboots.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/kryoboots_worn.png"));
        ArmorCosmeticRegistry.register(210, EquipmentSlot.HEAD, Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"geckolib/models/kryohelmet.geo.json"), Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"textures/entity/kryohelmet.png"));
        ArmorCosmeticRegistry.registerFullModel(225, EquipmentSlot.CHEST, Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/models/luaulieworn.geo.json"), Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/luaulieworn.png"));
        ArmorCosmeticRegistry.register(222, EquipmentSlot.CHEST, Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/models/surfboardworn.geo.json"), Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/surfboardworn.png"));
        ArmorCosmeticRegistry.register(220, EquipmentSlot.HEAD, Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/models/tikimaskworn.geo.json"), Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/tikimaskworn.png"));
        ArmorCosmeticRegistry.register(221, EquipmentSlot.LEGS, Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/models/hulaskirtworn.geo.json"), Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/hulaskirtworn.png"), Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/animations/blank.animation.json"), ArmorCosmeticRenderMode.ARMOR_SEGMENTS, List.of(GeoArmorRenderer.ArmorSegment.CHEST));
        ArmorCosmeticRegistry.registerFullModel(212, EquipmentSlot.LEGS, Identifier.fromNamespaceAndPath(MOD_ID, "geckolib/models/flamingofloaty.geo.json"), Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/flamingofloaty.png"));
    }

    public static void registerLockedResourcePack() {
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> ResourceManagerHelper.registerBuiltinResourcePack(Identifier.fromNamespaceAndPath((String)LOCKED_PACK_NAMESPACE, (String)LOCKED_PACK_PATH), (ModContainer)container, (Component)AxialUiTheme.uiText("AXIALUTILS REQUIRED PACK"), (ResourcePackActivationType)ResourcePackActivationType.ALWAYS_ENABLED));
    }
}
