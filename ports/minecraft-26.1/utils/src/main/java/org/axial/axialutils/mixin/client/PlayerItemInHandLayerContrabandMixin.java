/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.axial.axialutils.client.ContrabandHighlightState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={PlayerItemInHandLayer.class})
abstract class PlayerItemInHandLayerContrabandMixin {
    @Unique
    private Object[] axialutils$heldItemLayerSnapshots;
    @Unique
    private Object[] axialutils$heldItemLayers;
    @Unique
    private ItemStackRenderState axialutils$heldItemState;

    PlayerItemInHandLayerContrabandMixin() {
    }

    @Inject(method={"submitArmWithItem"}, at={@At(value="HEAD")})
    private void axialutils$applyContrabandGlint(AvatarRenderState state, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm, PoseStack matrices, SubmitNodeCollector queue, int light, CallbackInfo ci) {
        if (!ContrabandHighlightState.isContraband(stack) || itemState == null) {
            return;
        }
        try {
            Field layersField = PlayerItemInHandLayerContrabandMixin.axialutils$findLayerArrayField(itemState.getClass());
            if (layersField == null) {
                return;
            }
            layersField.setAccessible(true);
            Object[] layers = (Object[])layersField.get(itemState);
            if (layers == null || layers.length == 0) {
                return;
            }
            this.axialutils$heldItemLayers = layers;
            this.axialutils$heldItemLayerSnapshots = new Object[layers.length];
            this.axialutils$heldItemState = itemState;
            int overlayColor = ContrabandHighlightState.getContrabandOverlayColor(stack);
            int strongColor = PlayerItemInHandLayerContrabandMixin.axialutils$withAlpha(overlayColor, 244);
            for (int index = 0; index < layers.length; ++index) {
                Object layer = layers[index];
                if (layer == null) continue;
                this.axialutils$heldItemLayerSnapshots[index] = PlayerItemInHandLayerContrabandMixin.axialutils$snapshotLayer(layer);
                PlayerItemInHandLayerContrabandMixin.axialutils$setLayerState(layer, strongColor);
            }
        }
        catch (ReflectiveOperationException ignored) {
            this.axialutils$heldItemLayers = null;
            this.axialutils$heldItemLayerSnapshots = null;
            this.axialutils$heldItemState = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"submitArmWithItem"}, at={@At(value="TAIL")})
    private void axialutils$restoreContrabandGlint(AvatarRenderState state, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm, PoseStack matrices, SubmitNodeCollector queue, int light, CallbackInfo ci) {
        if (this.axialutils$heldItemLayers == null || this.axialutils$heldItemLayerSnapshots == null) {
            return;
        }
        try {
            matrices.pushPose();
            matrices.scale(1.07f, 1.07f, 1.07f);
            this.axialutils$heldItemState.submit(matrices, queue, light, 0, 0);
            matrices.popPose();
            matrices.pushPose();
            matrices.scale(1.03f, 1.03f, 1.03f);
            this.axialutils$heldItemState.submit(matrices, queue, light, 0, 0);
            matrices.popPose();
            for (int index = 0; index < this.axialutils$heldItemLayers.length; ++index) {
                Object layer = this.axialutils$heldItemLayers[index];
                Object snapshot = this.axialutils$heldItemLayerSnapshots[index];
                if (layer == null || snapshot == null) continue;
                PlayerItemInHandLayerContrabandMixin.axialutils$restoreLayer(layer, snapshot);
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
        }
        finally {
            this.axialutils$heldItemLayers = null;
            this.axialutils$heldItemLayerSnapshots = null;
            this.axialutils$heldItemState = null;
        }
    }

    private static Field axialutils$findLayerArrayField(Class<?> itemStateClass) {
        for (Field field : itemStateClass.getDeclaredFields()) {
            Class<?> componentType;
            if (!field.getType().isArray() || (componentType = field.getType().getComponentType()) == null || !componentType.getSimpleName().contains("LayerRenderState")) continue;
            return field;
        }
        return null;
    }

    private static Object axialutils$snapshotLayer(Object layer) throws ReflectiveOperationException {
        Field renderLayerField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "RenderLayer");
        Field glintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "Glint");
        Field tintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "[I");
        if (renderLayerField == null || glintField == null || tintField == null) {
            return null;
        }
        renderLayerField.setAccessible(true);
        glintField.setAccessible(true);
        tintField.setAccessible(true);
        return new Object[]{renderLayerField.get(layer), glintField.get(layer), tintField.get(layer)};
    }

    private static void axialutils$setLayerState(Object layer, int tintColor) throws ReflectiveOperationException {
        Field renderLayerField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "RenderLayer");
        Field glintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "Glint");
        Field tintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "[I");
        Field spriteField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "Sprite");
        if (renderLayerField == null || glintField == null || tintField == null || spriteField == null) {
            return;
        }
        renderLayerField.setAccessible(true);
        glintField.setAccessible(true);
        tintField.setAccessible(true);
        spriteField.setAccessible(true);
        TextureAtlasSprite sprite = (TextureAtlasSprite)spriteField.get(layer);
        if (sprite == null) {
            return;
        }
        renderLayerField.set(layer, RenderTypes.entityTranslucentCullItemTarget((Identifier)sprite.atlasLocation()));
        glintField.set(layer, ItemStackRenderState.FoilType.STANDARD);
        tintField.set(layer, new int[]{tintColor});
    }

    private static void axialutils$restoreLayer(Object layer, Object snapshot) throws ReflectiveOperationException {
        Object[] values;
        if (!(snapshot instanceof Object[]) || (values = (Object[])snapshot).length != 3) {
            return;
        }
        Field renderLayerField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "RenderLayer");
        Field glintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "Glint");
        Field tintField = PlayerItemInHandLayerContrabandMixin.axialutils$findFieldByType(layer.getClass(), "[I");
        if (renderLayerField != null) {
            renderLayerField.setAccessible(true);
            renderLayerField.set(layer, values[0]);
        }
        if (glintField != null) {
            glintField.setAccessible(true);
            glintField.set(layer, values[1]);
        }
        if (tintField != null) {
            tintField.setAccessible(true);
            tintField.set(layer, values[2]);
        }
    }

    private static int axialutils$withAlpha(int color, int alpha) {
        return color & 0xFFFFFF | (alpha & 0xFF) << 24;
    }

    private static Field axialutils$findFieldByType(Class<?> type, String typeHint) {
        for (Field field : type.getDeclaredFields()) {
            if (!field.getType().getName().contains(typeHint) && !field.getType().getSimpleName().contains(typeHint)) continue;
            return field;
        }
        return null;
    }
}

