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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(PressableWidget.class)
public abstract class InGameButtonSkinMixin {
    private static final Identifier BUTTON_TEXTURE = AxialCosmetics.id("textures/gui/buttons/packbutton2.png");
    private static final int BUTTON_TEXTURE_WIDTH = 200;
    private static final int BUTTON_TEXTURE_HEIGHT = 20;
    private static final StyleSpriteSource.Font UI_FONT = new StyleSpriteSource.Font(Identifier.of("axialutils", "ui_clean"));

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$renderInGameButton(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        Screen currentScreen = client.currentScreen;
        if(currentScreen instanceof EmoteMenu && (Object)this instanceof ClickableWidget emoteButton){
            EmoteMenuTheme.button(context,emoteButton,client.textRenderer);ci.cancel();return;
        }

        // Accounts renders its parent beneath the modal; preserve that parent's custom buttons too.
        // Container controls include icon-only recipe buttons and creative page
        // arrows. Let Minecraft render their own sprites and hover states.
        if (currentScreen == null || currentScreen instanceof TitleScreen || currentScreen instanceof ModMenuScreen || currentScreen instanceof QuickMenuScreen
                || currentScreen instanceof MinimapFullScreen || currentScreen instanceof MinimapSettingsScreen || currentScreen instanceof CreateWaypointScreen
                || currentScreen instanceof com.axial.cosmetics.client.WardrobeEmoteWheelScreen || currentScreen instanceof com.axial.cosmetics.client.NpcEmoteDirectorScreen || currentScreen instanceof ProfilesScreen || currentScreen instanceof FeatureSettingsScreen || currentScreen instanceof EnchantmentsScreen || currentScreen instanceof FeedbackScreen || currentScreen instanceof PollsScreen || currentScreen instanceof GangsScreen || currentScreen instanceof ClientSettingsScreen || currentScreen instanceof CosmeticRedeemScreen || currentScreen instanceof WardrobeScreen
                || currentScreen instanceof com.axial.cosmetics.client.CrosshairSettingsScreen || currentScreen instanceof CrosshairColorPickerScreen || currentScreen instanceof HandledScreen<?>
                || currentScreen instanceof AccountsScreen) {
            return;
        }

        Object self = this;
        if (!(self instanceof ClickableWidget button)) {
            return;
        }

        // Skin-library controls own their account-manager styling and focus states.
        if (button instanceof com.axial.cosmetics.client.SkinMenuButton) return;

        // Native checkboxes need their check mark, focus states and label layout.
        if (button instanceof CheckboxWidget) return;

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
            button.setX((client.getWindow().getScaledWidth() - compactWidth) / 2);
            int x = button.getX();
            int y = button.getY();
            boolean hovered = button.isHovered() || button.isFocused();
            context.fill(x, y, x + compactWidth, y + button.getHeight(), hovered ? EmoteMenuTheme.HOVER : EmoteMenuTheme.FIELD);
            context.fill(x + 1, y + 1, x + compactWidth - 1, y + 2, hovered ? EmoteMenuTheme.HOVER_LINE : EmoteMenuTheme.LINE);
            context.drawStrokedRectangle(x, y, compactWidth, button.getHeight(), hovered ? EmoteMenuTheme.HOVER_LINE : EmoteMenuTheme.LINE);
            Text text = axial_cosmetics$menuLabel(currentScreen,button.getMessage().getString()).styled(style -> style.withFont(UI_FONT));
            context.drawCenteredTextWithShadow(client.textRenderer, text, x + compactWidth / 2,
                    y + (button.getHeight() - client.textRenderer.fontHeight) / 2, EmoteMenuTheme.INK);
            ci.cancel();
            return;
        }

        int renderedWidth = Math.max(button.getWidth(), 1);
        int renderedHeight = Math.max(button.getHeight(), 1);
        int x = button.getX();
        int y = button.getY();
        boolean hovered = button.isHovered() || button.isFocused();

        context.drawTexture(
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

        TextRenderer textRenderer = client.textRenderer;
        int textColor = ColorHelper.getWhite(button.getAlpha());
        int textY = y + (renderedHeight - 8) / 2;
        Text buttonText = axial_cosmetics$menuLabel(currentScreen,button.getMessage().getString()).styled(style -> style.withFont(UI_FONT));
        context.drawCenteredTextWithShadow(textRenderer, buttonText, x + renderedWidth / 2, textY, textColor);
        ci.cancel();
    }
    private static net.minecraft.text.MutableText axial_cosmetics$menuLabel(Screen screen,String value) {
        String type=screen.getClass().getName();
        return type.startsWith("com.axial.cosmetics.client.")||type.startsWith("org.axial.axialutils.client.")
                ?com.axial.cosmetics.client.ClientMenuText.literal(value):Text.literal(value);
    }

}
