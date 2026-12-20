package org.axial.axialutils.client.cosmetics;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** GeckoLib 4's immediate armor path, with per-definition bone selection. */
public final class ArmorCosmeticGeoRenderer extends GeoArmorRenderer<ArmorCosmeticItem> {
    private final ArmorCosmeticDefinition definition;
    public ArmorCosmeticGeoRenderer(ArmorCosmeticDefinition definition) {
        super(new ArmorCosmeticGeoModel(definition)); this.definition=definition;
    }
    public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, AbstractClientPlayerEntity player,
            float tickDelta, PlayerEntityModel<AbstractClientPlayerEntity> baseModel, ItemStack stack) {
        prepForRender(player,stack,definition.slot(),baseModel);
        this.animatable=definition.animatable();
        var layer=RenderLayer.getEntityTranslucent(definition.textureResource());
        matrices.push();
        try { render(matrices,vertices.getBuffer(layer),light,OverlayTexture.DEFAULT_UV,0xFFFFFFFF); }
        finally { matrices.pop(); }
    }
    @Override protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
        if(definition.renderMode()==ArmorCosmeticRenderMode.FULL_MODEL) { setVisible(true); return; }
        if(definition.segments().isEmpty()) { super.applyBoneVisibilityBySlot(slot); return; }
        setVisible(false);
        for(var segment:definition.segments()) setBoneVisible(switch(segment) {
            case HEAD -> head; case CHEST -> body; case LEFT_ARM -> leftArm; case RIGHT_ARM -> rightArm;
            case LEFT_LEG -> leftLeg; case RIGHT_LEG -> rightLeg; case LEFT_FOOT -> leftBoot; case RIGHT_FOOT -> rightBoot;
        },true);
    }
}
