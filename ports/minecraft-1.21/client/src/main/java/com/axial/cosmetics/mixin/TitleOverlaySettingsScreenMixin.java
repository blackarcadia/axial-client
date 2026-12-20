package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ClientMenuText;

import net.minecraft.client.MinecraftClient;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.axial.axialutils.client.AxialConfigManager;
import org.axial.axialutils.client.AxialUiTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.util.Locale;

@Mixin(targets = "org.axial.axialutils.client.TitleOverlaySettingsScreen", remap = false)
public abstract class TitleOverlaySettingsScreenMixin {
    private static final int UNIFIED_PANEL_WIDTH = 452;
    private static final int UNIFIED_PANEL_HEIGHT = 168;
    private static final int CONTROL_START_Y_WITHOUT_PREVIEW = 58;
    private static final int CONTROL_COLUMN_WIDTH = 203;
    private static final int CONTROL_COLUMN_GAP = 10;
    private static final int BACK_BUTTON_WIDTH = 24;
    private static final int BACK_BUTTON_HEIGHT = 18;
    private static final Identifier UI_FONT = Identifier.of("axialutils", "ui_clean");

    @Shadow
    private int panelX;

    @Shadow
    private int panelY;

    @Shadow
    private int panelHeight;

    @Shadow
    private int panelWidth;

    @Shadow
    public abstract void method_25419();

    private static Field axial_cosmetics$scaleSliderField;

    @Inject(method = {"drawPreview"}, at = @At("HEAD"), cancellable = true)
    private void axial$TitleOverlaySettingsScreenMixin$hideTitlePreview(DrawContext context, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = {"drawControls"}, at = @At("HEAD"))
    private void axial$TitleOverlaySettingsScreenMixin$brightenScaleSlider(DrawContext context, int mouseX, int mouseY, CallbackInfo ci) {
        try {
            if (axial_cosmetics$scaleSliderField == null) {
                axial_cosmetics$scaleSliderField = this.getClass().getDeclaredField("scaleSlider");
                axial_cosmetics$scaleSliderField.setAccessible(true);
            }

            Object slider = axial_cosmetics$scaleSliderField.get(this);
            if (slider instanceof ClickableWidget widget) {
                widget.setAlpha(1.0f);
            }
        } catch (ReflectiveOperationException ignored) {
            // Keep the screen usable if axialutils changes the slider field.
        }
    }

    @Inject(method = {"drawControls"}, at = @At("RETURN"))
    private void axial$TitleOverlaySettingsScreenMixin$drawVisibleScaleSlider(DrawContext context, int mouseX, int mouseY, CallbackInfo ci) {
        int x = panelX + 18;
        int y = panelY + CONTROL_START_Y_WITHOUT_PREVIEW;
        int width = panelWidth - 36;
        int height = 20;

        float scale = Math.max(0.5f, Math.min(3.0f, AxialConfigManager.get().titleOverlayScale));
        float progress = (scale - 0.5f) / 2.5f;
        int handleX = x + Math.round(progress * (width - 8));

        context.fill(x, y, x + width, y + height, 0xF00E1018);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, 0x66FFFFFF);
        context.fill(x + 2, y + height / 2 - 2, x + width - 2, y + height / 2 + 2, 0xCC2A2F3C);
        context.fill(x + 2, y + height / 2 - 2, handleX + 4, y + height / 2 + 2, 0xFF8AF0C2);
        context.fill(handleX, y + 2, handleX + 8, y + height - 2, 0xFFE9D9FF);
        context.drawBorder(handleX, y + 2, 8, height - 4, 0xFF8F5DFF);
        context.drawBorder(x, y, width, height, 0xFF8F5DFF);

        Screen screen = (Screen) (Object) this;
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, axial$TitleOverlaySettingsScreenMixin$uiText("SCALE"), x + 2, y - 12, 0xFFC6D0F3);
        String label = "SCALE: " + String.format(Locale.ROOT, "%.2fx", scale);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, axial$TitleOverlaySettingsScreenMixin$uiText(label), x + width / 2, y + 6, 0xFFFFFFFF);
    }

    @Inject(method = {"render"}, at = @At("RETURN"))
    private void axial$TitleOverlaySettingsScreenMixin$drawBackButton(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        com.axial.cosmetics.client.ModMenuBackButton.draw(context, panelX + 18, panelY + 6, mouseX, mouseY);
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialUiTheme;drawButton(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIILjava/lang/String;Ljava/lang/String;ZZI)V"
            ),
            index = 2
    )
    private int axial$TitleOverlaySettingsScreenMixin$hideDoneButtonX(int x) {
        return -10000;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialUiTheme;drawButton(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIILjava/lang/String;Ljava/lang/String;ZZI)V"
            ),
            index = 3
    )
    private int axial$TitleOverlaySettingsScreenMixin$hideDoneButtonY(int y) {
        return -10000;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialUiTheme;drawButton(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIILjava/lang/String;Ljava/lang/String;ZZI)V"
            ),
            index = 4
    )
    private int axial$TitleOverlaySettingsScreenMixin$hideDoneButtonWidth(int width) {
        return 0;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialUiTheme;drawButton(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIILjava/lang/String;Ljava/lang/String;ZZI)V"
            ),
            index = 5
    )
    private int axial$TitleOverlaySettingsScreenMixin$hideDoneButtonHeight(int height) {
        return 0;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/AxialUiTheme;drawButton(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIILjava/lang/String;Ljava/lang/String;ZZI)V"
            ),
            index = 6
    )
    private String axial$TitleOverlaySettingsScreenMixin$hideDoneButtonLabel(String label) {
        return "";
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/TitleOverlaySettingsScreen;drawStyledButton(Lnet/minecraft/client/gui/DrawContext;IIIIIILnet/minecraft/text/Text;ZJ)V"
            ),
            index = 9
    )
    private long axial$TitleOverlaySettingsScreenMixin$removeToggleButtonPressAnimation(long pressedUntilMs) {
        return 0L;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/TitleOverlaySettingsScreen;drawStyledButton(Lnet/minecraft/client/gui/DrawContext;IIIIIILnet/minecraft/text/Text;ZJ)V",
                    ordinal = 1
            ),
            index = 3
    )
    private int axial$TitleOverlaySettingsScreenMixin$alignSecondToggleButtonX(int x) {
        return panelX + 18 + CONTROL_COLUMN_WIDTH + CONTROL_COLUMN_GAP;
    }

    @ModifyArg(
            method = {"drawControls"},
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/axial/axialutils/client/TitleOverlaySettingsScreen;drawStyledButton(Lnet/minecraft/client/gui/DrawContext;IIIIIILnet/minecraft/text/Text;ZJ)V"
            ),
            index = 5
    )
    private int axial$TitleOverlaySettingsScreenMixin$alignToggleButtonWidth(int width) {
        return CONTROL_COLUMN_WIDTH;
    }

    @Inject(method = {"mouseClicked(Lcom/axial/compat/Click;Z)Z"}, at = @At("HEAD"), cancellable = true)
    private void axial$TitleOverlaySettingsScreenMixin$handleBackButton(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() != 0) {
            return;
        }

        double mouseX = click.x();
        double mouseY = click.y();
        if (axial$TitleOverlaySettingsScreenMixin$inside(mouseX, mouseY, panelX + 18, panelY + 6, BACK_BUTTON_WIDTH, BACK_BUTTON_HEIGHT)) {
            AxialUiTheme.playButtonClickSound();
            axial$TitleOverlaySettingsScreenMixin$returnToModsMenu();
            cir.setReturnValue(true);
            return;
        }

        int doneY = panelY + panelHeight - 18 - 18;
        if (axial$TitleOverlaySettingsScreenMixin$inside(mouseX, mouseY, panelX + 18, doneY, 80, 18)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyConstant(method = {"rebuildLayout"}, constant = @Constant(intValue = 316))
    private int axial$TitleOverlaySettingsScreenMixin$widenPanel(int original) {
        return UNIFIED_PANEL_WIDTH;
    }

    @ModifyConstant(method = {"rebuildLayout"}, constant = @Constant(intValue = 278))
    private int axial$TitleOverlaySettingsScreenMixin$shrinkPanelHeight(int original) {
        return UNIFIED_PANEL_HEIGHT;
    }

    @ModifyConstant(method = {"rebuildLayout"}, constant = @Constant(intValue = 130))
    private int axial$TitleOverlaySettingsScreenMixin$moveSliderWidgetUp(int original) {
        return CONTROL_START_Y_WITHOUT_PREVIEW;
    }

    @ModifyConstant(method = {"drawControls", "mouseClicked(Lcom/axial/compat/Click;Z)Z"}, constant = @Constant(intValue = 78))
    private int axial$TitleOverlaySettingsScreenMixin$removePreviewSpaceFromControls(int original) {
        return CONTROL_START_Y_WITHOUT_PREVIEW - 30 - 20;
    }

    private static boolean axial$TitleOverlaySettingsScreenMixin$inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private static Text axial$TitleOverlaySettingsScreenMixin$uiText(String value) {
        return ClientMenuText.literal(value).styled(style -> style.withFont(UI_FONT));
    }

    private static void axial$TitleOverlaySettingsScreenMixin$drawIconButton(DrawContext context, int x, int y, int width, int height, boolean hovered) {
        context.fill(x, y, x + width, y + height, hovered ? -1138749382 : -1609233884);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, hovered ? 872415231 : 385875967);
        context.drawBorder(x, y, width, height, hovered ? -1583361 : -796105729);
    }

    private void axial$TitleOverlaySettingsScreenMixin$returnToModsMenu() {
        try {
            Object rootParent = axial$TitleOverlaySettingsScreenMixin$getParentScreen((Object) this);
            if (rootParent != null && "org.axial.axialutils.client.AxialConfigScreen".equals(rootParent.getClass().getName())) {
                rootParent = axial$TitleOverlaySettingsScreenMixin$getParentScreen(rootParent);
            }

            Class<?> screenClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen");
            Class<?> modeClass = Class.forName("org.axial.axialutils.client.AxialConfigScreen$Mode");
            Object mainMode = Enum.valueOf((Class<? extends Enum>) modeClass.asSubclass(Enum.class), "MAIN");
            Object screen = screenClass.getConstructor(Screen.class, modeClass).newInstance(rootParent, mainMode);
            if (screen instanceof Screen modsScreen) {
                MinecraftClient.getInstance().setScreen(modsScreen);
                return;
            }
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Fall back to the base title overlay close behavior if axialutils internals change.
        }

        method_25419();
    }

    private static Object axial$TitleOverlaySettingsScreenMixin$getParentScreen(Object screen) throws ReflectiveOperationException {
        var parentField = screen.getClass().getDeclaredField("parent");
        parentField.setAccessible(true);
        return parentField.get(screen);
    }
}
