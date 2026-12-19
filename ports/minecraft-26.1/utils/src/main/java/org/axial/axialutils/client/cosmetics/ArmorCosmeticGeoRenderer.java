/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticDefinition;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticGeoModel;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticItem;
import org.axial.axialutils.client.cosmetics.ArmorCosmeticRenderMode;
import org.joml.Matrix4fc;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.util.ClientUtil;

@Environment(value=EnvType.CLIENT)
public final class ArmorCosmeticGeoRenderer
extends GeoArmorRenderer<ArmorCosmeticItem, AvatarRenderState> {
    private final ArmorCosmeticDefinition definition;

    public ArmorCosmeticGeoRenderer(ArmorCosmeticDefinition definition) {
        super((GeoModel)new ArmorCosmeticGeoModel(definition));
        this.definition = definition;
    }

    public void render(PoseStack matrices, SubmitNodeCollector queue, int light, AvatarRenderState state, float partialTick, PlayerModel baseModel, ItemStack stack) {
        if (!this.matches(stack)) {
            return;
        }
        GeoArmorRenderer.RenderData renderData = new GeoArmorRenderer.RenderData(stack, this.definition.slot(), null, (HumanoidModel)baseModel);
        this.fillRenderState(this.definition.animatable(), renderData, state, partialTick);
        state.addGeckolibData(DataTickets.PACKED_LIGHT, light);
        if (stack.hasFoil()) {
            state.addGeckolibData(DataTickets.HAS_GLINT, true);
        }
        if (Minecraft.getInstance().gameRenderer == null || Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState == null) {
            return;
        }
        CameraRenderState cameraRenderState = Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
        if (cameraRenderState == null) {
            return;
        }
        this.performRenderPass(state, matrices, queue, cameraRenderState, null);
    }

    public void adjustModelBonesForRender(RenderPassInfo<AvatarRenderState> renderPassInfo, BoneSnapshots snapshots) {
        if (this.definition.renderMode() == ArmorCosmeticRenderMode.FULL_MODEL) {
            return;
        }
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
    }

    public void submitRenderTasks(RenderPassInfo<AvatarRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType) {
        if (this.definition.renderMode() == ArmorCosmeticRenderMode.FULL_MODEL) {
            if (renderType == null) {
                return;
            }
            int packedLight = renderPassInfo.packedLight();
            int packedOverlay = renderPassInfo.packedOverlay();
            int renderColor = renderPassInfo.renderColor();
            renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, vertexConsumer) -> {
                renderPassInfo.poseStack().pushPose();
                renderPassInfo.poseStack().last().mulPose((Matrix4fc)pose.pose());
                renderPassInfo.renderPosed(() -> renderPassInfo.model().render(renderPassInfo, vertexConsumer, packedLight, packedOverlay, renderColor));
                renderPassInfo.poseStack().popPose();
            });
            return;
        }
        super.submitRenderTasks(renderPassInfo, renderTasks, renderType);
    }

    public long getInstanceId(ArmorCosmeticItem animatable, GeoArmorRenderer.RenderData renderData) {
        long stackId = GeoItem.getId((ItemStack)renderData.itemStack());
        if (stackId == Long.MAX_VALUE) {
            return 31L * (long)renderData.slot().ordinal() + (long)renderData.itemStack().hashCode();
        }
        return stackId * 31L + (long)renderData.slot().ordinal();
    }

    public void captureDefaultRenderState(ArmorCosmeticItem animatable, GeoArmorRenderer.RenderData renderData, AvatarRenderState renderState, float partialTick) {
        long instanceId = this.getInstanceId(animatable, renderData);
        renderState.addGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, instanceId);
        renderState.addGeckolibData(DataTickets.ANIMATABLE_MANAGER, animatable.getAnimatableInstanceCache().getManagerForId(instanceId));
        renderState.addGeckolibData(DataTickets.PARTIAL_TICK, Float.valueOf(partialTick));
        renderState.addGeckolibData(DataTickets.RENDER_COLOR, this.getRenderColor(animatable, renderData, partialTick));
        renderState.addGeckolibData(DataTickets.PACKED_OVERLAY, this.getPackedOverlay(animatable, renderData, 0.0f, partialTick));
        renderState.addGeckolibData(DataTickets.IS_MOVING, false);
        renderState.addGeckolibData(DataTickets.ANIMATABLE_CLASS, ((animatable)).getClass());
        renderState.addGeckolibData((DataTicket)DataTickets.TICK, ClientUtil.getCurrentTick());
        renderState.addGeckolibData(GeoArmorRenderer.CURRENT_SLOT, renderData.slot());
        renderState.addGeckolibData(DataTickets.HAS_GLINT, renderData.itemStack().hasFoil());
        renderState.addGeckolibData(GeoArmorRenderer.BASE_MODEL, renderData.baseModel());
    }

    public List<GeoArmorRenderer.ArmorSegment> getSegmentsForSlot(AvatarRenderState renderState, EquipmentSlot slot) {
        if (this.definition.renderMode() == ArmorCosmeticRenderMode.FULL_MODEL) {
            return List.of();
        }
        if (!this.definition.segments().isEmpty()) {
            return this.definition.segments();
        }
        return super.getSegmentsForSlot(renderState, slot);
    }

    private boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CustomModelData customModelData = (CustomModelData)stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (customModelData == null) {
            return false;
        }
        Float value = customModelData.getFloat(0);
        return value != null && Math.round(value.floatValue()) == this.definition.customModelData();
    }
}
