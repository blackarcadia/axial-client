package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ClientMenuText;

import com.axial.cosmetics.client.CrosshairColorPickerScreen;
import com.axial.cosmetics.client.EnchantGlintConfig;
import com.axial.cosmetics.client.ChromaColor;
import com.axial.cosmetics.client.EnchantGlintSliderWidget;
import com.axial.cosmetics.client.ThirdPersonNameTagsConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

@Mixin(targets = "org.axial.axialutils.client.AxialConfigScreen", remap = false)
public abstract class AxialConfigScreenEnchantGlintMixin extends Screen {
    @Unique private static final FontDescription.Resource AXIAL_GLINT_FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("axialutils", "ui_clean"));
    @Unique private static final int AXIAL_GLINT_HEADER_HEIGHT = 20;
    @Unique private static final int AXIAL_GLINT_SECTION_GAP = 24;
    @Shadow @Final private List<?> optionRows;
    @Shadow private int panelHeight;
    @Shadow private int panelWidth;
    @Shadow private int panelTargetY;
    @Shadow private int submenuContentHeight;
    @Shadow private int currentPanelBaseY() { throw new AssertionError(); }

    @Unique private EnchantGlintSliderWidget axial_cosmetics$glintSlider;
    @Unique private Button axial_cosmetics$glintColor;
    @Unique private Button axial_cosmetics$glintReset;
    @Unique private int axial_cosmetics$glintY;
    @Unique private boolean axial_cosmetics$glintOptions;
    @Unique private static Field axial_cosmetics$rowXField;
    @Unique private static Method axial_cosmetics$addOptionRowMethod;
    @Unique private static Class<?> axial_cosmetics$booleanSupplierClass;
    @Unique private static Class<?> axial_cosmetics$booleanConsumerClass;

    protected AxialConfigScreenEnchantGlintMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private void axial_cosmetics$initGlintControls(CallbackInfo ci) {
        axial_cosmetics$glintSlider = addWidget(new EnchantGlintSliderWidget());
        axial_cosmetics$glintColor = addWidget(new AxialGlintButton(0, 0, 308, axial_cosmetics$glintText("ENCHANT GLINT COLOR"), () ->
                Minecraft.getInstance().gui.setScreen(new CrosshairColorPickerScreen(this, "ENCHANT GLINT",
                        EnchantGlintConfig.color(), EnchantGlintConfig::setColor, EnchantGlintConfig::save))));
        axial_cosmetics$glintReset = addWidget(new AxialGlintButton(0, 0, 76, axial_cosmetics$glintText("DEFAULT"),
                EnchantGlintConfig::resetColor));
        axial_cosmetics$positionGlintControls();
    }

    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false)
    private void axial_cosmetics$extendOptions(CallbackInfo ci) {
        axial_cosmetics$glintOptions = false;
        for (Object row : optionRows) {
            try {
                Field label = row.getClass().getDeclaredField("label");
                label.setAccessible(true);
                if (!"PLAYER SHADOWS".equals(label.get(row))) continue;
                int rowX = axial_cosmetics$rowX(row);
                int rowY = axial_cosmetics$rowY(row);
                axial_cosmetics$addThirdPersonNameTagsRow(rowX, rowY + 28);
                axial_cosmetics$glintOptions = true;
                break;
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException("Could not place enchant glint options below Player Shadows", ex);
            }
        }
        axial_cosmetics$positionGlintControls();
    }

    /**
     * Runs after the shared Axial menu has normalized its rows.  The glint
     * controls must use that final layout; otherwise the unified menu moves
     * the name-tag row but leaves these controls below the visible panel.
     */
    @Inject(method = "rebuildLayout", at = @At("RETURN"), remap = false, order = 3000)
    private void axial_cosmetics$layoutGlintControlsLast(CallbackInfo ci) {
        if (!axial_cosmetics$glintOptions) return;

        // Three native rows (Coming Soon, Player Shadows, and Name Tags)
        // occupy y=30, 60, and 90. Leave space below the added Name Tags
        // control so the Enchant Glint divider does not overlap it.
        axial_cosmetics$glintY = 30 + optionRows.size() * 30 + AXIAL_GLINT_SECTION_GAP;
        submenuContentHeight = axial_cosmetics$glintY + 68;
        panelHeight = Math.min(height - 32, submenuContentHeight);
        panelTargetY = (height - panelHeight) / 2;
        axial_cosmetics$positionGlintControls();
    }

    @Unique
    private void axial_cosmetics$positionGlintControls() {
        if (axial_cosmetics$glintSlider == null) return;
        int x = (width - panelWidth) / 2 + 14;
        int y = currentPanelBaseY() + axial_cosmetics$glintY - axial_cosmetics$optionsScrollOffset();
        axial_cosmetics$glintSlider.setPosition(x, y);
        axial_cosmetics$glintColor.setPosition(x, y + 28);
        axial_cosmetics$glintReset.setPosition(x + 316, y + 28);
        axial_cosmetics$glintSlider.visible = axial_cosmetics$glintOptions;
        axial_cosmetics$glintColor.visible = axial_cosmetics$glintOptions;
        axial_cosmetics$glintReset.visible = axial_cosmetics$glintOptions;
    }

    @Inject(method = "drawPanel", at = @At("TAIL"), remap = false)
    private void axial_cosmetics$drawGlintControls(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        axial_cosmetics$positionGlintControls();
        if (!axial_cosmetics$glintOptions || axial_cosmetics$glintSlider == null) return;
        int panelX = (width - panelWidth) / 2;
        int panelBaseY = currentPanelBaseY();
        context.enableScissor(panelX, panelBaseY + 26, panelX + panelWidth, panelBaseY + panelHeight - 14);
        try {
            int headerX = axial_cosmetics$glintSlider.getX();
            int headerY = axial_cosmetics$glintSlider.getY() - AXIAL_GLINT_HEADER_HEIGHT;
            Component header = axial_cosmetics$glintText("ENCHANT GLINT");
            context.text(font, header, headerX + 2, headerY + 2, 0xFFC6D0F3);
            context.fill(headerX + font.width(header) + 10, headerY + 6,
                    headerX + panelWidth - 28, headerY + 7, 0x998F5DFF);
            axial_cosmetics$glintSlider.extractRenderState(context, mouseX, mouseY, delta);
            axial_cosmetics$glintColor.extractRenderState(context, mouseX, mouseY, delta);
            axial_cosmetics$glintReset.extractRenderState(context, mouseX, mouseY, delta);
            int x = axial_cosmetics$glintColor.getX() + 8;
            int y = axial_cosmetics$glintColor.getY() + 6;
            context.fill(x, y, x + 8, y + 8, ChromaColor.resolve(EnchantGlintConfig.color()));
        } finally {
            context.disableScissor();
        }
    }

    @Unique
    private static Component axial_cosmetics$glintText(String value) {
        return ClientMenuText.literal(value).withStyle(style -> style.withFont(AXIAL_GLINT_FONT));
    }

    @Unique
    private static int axial_cosmetics$rowX(Object row) throws ReflectiveOperationException {
        if (axial_cosmetics$rowXField == null) {
            axial_cosmetics$rowXField = row.getClass().getDeclaredField("x");
            axial_cosmetics$rowXField.setAccessible(true);
        }
        return axial_cosmetics$rowXField.getInt(row);
    }

    @Unique
    private static int axial_cosmetics$rowY(Object row) throws ReflectiveOperationException {
        Field y = row.getClass().getDeclaredField("y");
        y.setAccessible(true);
        return y.getInt(row);
    }

    @Unique
    private void axial_cosmetics$addThirdPersonNameTagsRow(int x, int y) throws ReflectiveOperationException {
        if (axial_cosmetics$booleanSupplierClass == null) {
            axial_cosmetics$booleanSupplierClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanSupplier");
            axial_cosmetics$booleanConsumerClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$BooleanConsumer");
            axial_cosmetics$addOptionRowMethod = getClass().getDeclaredMethod("addOptionRow", int.class, int.class,
                    String.class, axial_cosmetics$booleanSupplierClass, axial_cosmetics$booleanConsumerClass);
            axial_cosmetics$addOptionRowMethod.setAccessible(true);
        }

        Object getter = java.lang.reflect.Proxy.newProxyInstance(
                axial_cosmetics$booleanSupplierClass.getClassLoader(),
                new Class<?>[]{axial_cosmetics$booleanSupplierClass},
                (proxy, method, args) -> "getAsBoolean".equals(method.getName()) && ThirdPersonNameTagsConfig.enabled());
        Object setter = java.lang.reflect.Proxy.newProxyInstance(
                axial_cosmetics$booleanConsumerClass.getClassLoader(),
                new Class<?>[]{axial_cosmetics$booleanConsumerClass},
                (proxy, method, args) -> {
                    if ("accept".equals(method.getName()) && args != null && args.length == 1) {
                        ThirdPersonNameTagsConfig.setEnabled((boolean) args[0]);
                    }
                    return null;
                });
        axial_cosmetics$addOptionRowMethod.invoke(this, x, y, "THIRD PERSON NAME TAGS", getter, setter);
    }

    @Unique
    private int axial_cosmetics$optionsScrollOffset() {
        try {
            Field scroll = getClass().getDeclaredField("submenuScrollOffset");
            scroll.setAccessible(true);
            return scroll.getInt(this);
        } catch (ReflectiveOperationException ex) {
            return 0;
        }
    }

    /** Matches the compact dark selector buttons used in the Minimap submenu. */
    @Unique
    private static final class AxialGlintButton extends Button {
        private AxialGlintButton(int x, int y, int width, net.minecraft.network.chat.Component text, Runnable action) {
            super(x, y, width, 20, text, ignored -> action.run(), DEFAULT_NARRATION);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), width = getWidth();
            boolean hovered = isHovered() || isFocused();
            context.fill(x, y, x + width, y + 20, hovered ? 0xBC20283A : 0xA0181D2C);
            context.fill(x + 1, y + 1, x + width - 1, y + 2, hovered ? 0x33FFFFFF : 0x17FFFFFF);
            context.outline(x, y, width, 20, 0xFFE7D9FF);
            context.centeredText(Minecraft.getInstance().font, getMessage(), x + width / 2, y + 5,
                    active ? 0xFFF7F7FF : 0xFF8B8A96);
        }
    }

}
