package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;
import com.axial.cosmetics.client.AccountsScreen;
import com.axial.cosmetics.client.ProfilesScreen;
import com.axial.cosmetics.client.ModMenuScreen;
import com.axial.cosmetics.client.QuickMenuScreen;
import com.axial.cosmetics.client.FeatureSettingsScreen;
import com.axial.cosmetics.client.EnchantmentsScreen;
import com.axial.cosmetics.client.FeedbackScreen;
import com.axial.cosmetics.client.PollsScreen;
import com.axial.cosmetics.client.GangsScreen;
import com.axial.cosmetics.client.EmoteMenuTheme;
import io.github.kosmx.emotes.arch.screen.EmoteMenu;
import com.axial.cosmetics.client.ClientSettingsScreen;
import com.axial.cosmetics.client.WardrobeScreen;
import com.axial.cosmetics.client.CosmeticRedeemScreen;
import com.axial.cosmetics.client.MinimapFullScreen;
import com.axial.cosmetics.client.MinimapSettingsScreen;
import com.axial.cosmetics.client.CreateWaypointScreen;
import com.axial.cosmetics.client.CrosshairColorPickerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

@Mixin(AbstractButton.class)
public abstract class InGameButtonSkinMixin {
    private static final Identifier BUTTON_TEXTURE = AxialCosmetics.id("textures/gui/buttons/packbutton2.png");
    private static final int BUTTON_TEXTURE_WIDTH = 200;
    private static final int BUTTON_TEXTURE_HEIGHT = 20;
    private static final FontDescription.Resource UI_FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("axialutils", "ui_clean"));

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$renderInGameButton(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        Screen currentScreen = client.gui.screen();
        if(currentScreen instanceof EmoteMenu && (Object)this instanceof AbstractWidget emoteButton){
            EmoteMenuTheme.button(context,emoteButton,client.font);ci.cancel();return;
        }

        // Accounts renders its parent beneath the modal; preserve that parent's custom buttons too.
        // Container controls include icon-only recipe buttons and creative page
        // arrows. Let Minecraft render their own sprites and hover states.
        if (currentScreen == null || currentScreen instanceof TitleScreen || currentScreen instanceof ModMenuScreen || currentScreen instanceof QuickMenuScreen
                || currentScreen instanceof MinimapFullScreen || currentScreen instanceof MinimapSettingsScreen || currentScreen instanceof CreateWaypointScreen
                || currentScreen instanceof com.axial.cosmetics.client.WardrobeEmoteWheelScreen || currentScreen instanceof com.axial.cosmetics.client.NpcEmoteDirectorScreen || currentScreen instanceof ProfilesScreen || currentScreen instanceof FeatureSettingsScreen || currentScreen instanceof EnchantmentsScreen || currentScreen instanceof FeedbackScreen || currentScreen instanceof PollsScreen || currentScreen instanceof GangsScreen || currentScreen instanceof ClientSettingsScreen || currentScreen instanceof CosmeticRedeemScreen || currentScreen instanceof WardrobeScreen
                || currentScreen instanceof com.axial.cosmetics.client.CrosshairSettingsScreen || currentScreen instanceof CrosshairColorPickerScreen || currentScreen instanceof AbstractContainerScreen<?>
                || currentScreen instanceof AccountsScreen) {
            return;
        }

        Object self = this;
        if (!(self instanceof AbstractWidget button)) {
            return;
        }

        // 26.2 pause actions (including Mod Menu's small button) use centered
        // icons. Drawing their full narration labels spills into adjacent buttons.
        if (button instanceof SpriteIconButton.CenteredIcon) return;

        // Skin-library controls own their account-manager styling and focus states.
        if (button instanceof com.axial.cosmetics.client.SkinMenuButton) return;

        // Native checkboxes need their check mark, focus states and label layout.
        if (button instanceof Checkbox) return;

        String lower = button.getMessage().getString().toLowerCase(Locale.ROOT);
        String buttonClass = button.getClass().getName().toLowerCase(Locale.ROOT);
        if (lower.contains("difficulty lock") || lower.contains("knowledge book") || lower.contains("recipe book")
                || buttonClass.contains("recipebook") || buttonClass.contains("accountsscreen$accountbutton")
                || buttonClass.contains("pagebutton")
                || buttonClass.contains("emoteradialconfigurebuttonmixin$configureemotesbutton")) {
            return;
        }

        if ("all emotes".equals(lower)
                && "io.github.kosmx.emotes.arch.screen.ingame.FastMenuScreen".equals(currentScreen.getClass().getName())) {
            int compactWidth = Math.min(160, Math.max(button.getWidth(), 1));
            button.setWidth(compactWidth);
            button.setX((client.getWindow().getGuiScaledWidth() - compactWidth) / 2);
            int x = button.getX();
            int y = button.getY();
            boolean hovered = button.isHovered() || button.isFocused();
            context.fill(x, y, x + compactWidth, y + button.getHeight(), hovered ? EmoteMenuTheme.HOVER : EmoteMenuTheme.FIELD);
            context.fill(x + 1, y + 1, x + compactWidth - 1, y + 2, hovered ? EmoteMenuTheme.HOVER_LINE : EmoteMenuTheme.LINE);
            context.outline(x, y, compactWidth, button.getHeight(), hovered ? EmoteMenuTheme.HOVER_LINE : EmoteMenuTheme.LINE);
            Component text = axial_cosmetics$menuLabel(currentScreen,button.getMessage().getString()).withStyle(style -> style.withFont(UI_FONT));
            context.centeredText(client.font, text, x + compactWidth / 2,
                    y + (button.getHeight() - client.font.lineHeight) / 2, EmoteMenuTheme.INK);
            ci.cancel();
            return;
        }

        int renderedWidth = Math.max(button.getWidth(), 1);
        int renderedHeight = Math.max(button.getHeight(), 1);
        int x = button.getX();
        int y = button.getY();
        boolean hovered = button.isHovered() || button.isFocused();

        context.blit(
                RenderPipelines.GUI_TEXTURED,
                BUTTON_TEXTURE,
                x,
                y,
                0.0f,
                0.0f,
                renderedWidth,
                renderedHeight,
                BUTTON_TEXTURE_WIDTH,
                BUTTON_TEXTURE_HEIGHT,
                BUTTON_TEXTURE_WIDTH,
                BUTTON_TEXTURE_HEIGHT
        );
        if (hovered) {
            context.fill(x, y, x + renderedWidth, y + renderedHeight, 0x22000000);
        }

        Font textRenderer = client.font;
        int textColor = ARGB.white(button.getAlpha());
        int textY = y + (renderedHeight - 8) / 2;
        Component buttonText = axial_cosmetics$menuLabel(currentScreen,button.getMessage().getString()).withStyle(style -> style.withFont(UI_FONT));
        context.centeredText(textRenderer, buttonText, x + renderedWidth / 2, textY, textColor);
        ci.cancel();
    }
    private static net.minecraft.network.chat.MutableComponent axial_cosmetics$menuLabel(Screen screen,String value) {
        String type=screen.getClass().getName();
        return type.startsWith("com.axial.cosmetics.client.")||type.startsWith("org.axial.axialutils.client.")
                ?com.axial.cosmetics.client.ClientMenuText.literal(value):Component.literal(value);
    }

}
