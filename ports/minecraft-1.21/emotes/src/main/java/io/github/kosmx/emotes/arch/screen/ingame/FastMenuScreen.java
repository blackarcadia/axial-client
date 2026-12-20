package io.github.kosmx.emotes.arch.screen.ingame;
import com.axial.compat.AbstractInput;

import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.EmotecraftClientMod;
import io.github.kosmx.emotes.arch.network.client.ClientNetwork;
import io.github.kosmx.emotes.arch.screen.widget.AbstractFastChooseWidget;
import io.github.kosmx.emotes.arch.screen.widget.FastChooseController;
import io.github.kosmx.emotes.arch.screen.widget.IChooseElement;
import io.github.kosmx.emotes.arch.screen.widget.preview.PreviewFastChooseWidget;
import io.github.kosmx.emotes.main.config.CloseWheel;
import io.github.kosmx.emotes.main.network.ClientPacketManager;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.client.gui.widget.Positioner;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;

import com.axial.compat.KeyInput;
import com.axial.compat.MouseInput;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;

public class FastMenuScreen extends Screen implements FastChooseController {
   protected static final Text TITLE = Text.translatable("emotecraft.fastmenu");
   private static final Text WARN_NO_SERVER = Text.translatable("emotecraft.no_server").withColor(-2142128);
   public static final Text WARN_DIFFERENT_SERVER = Text.translatable("emotecraft.different_server").withColor(-2142128);
   private static final Text WARN_ONLY_PROXY = Text.translatable("emotecraft.only_proxy");
   private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 0, 33);
   protected final Screen parent;
   protected AbstractFastChooseWidget fastMenu;

   public FastMenuScreen(Screen parent) {
      super(TITLE);
      this.parent = parent;
   }

   public void init() {
      this.layout.setHeaderHeight(9 * 2);
      if (ClientNetwork.INSTANCE.isActive()) {
         if (ClientPacketManager.isInstanceOutdatedForStreaming(ClientNetwork.INSTANCE)) {
            MultilineTextWidget widget = (MultilineTextWidget)this.layout
               .addHeader(
                  new MultilineTextWidget(WARN_DIFFERENT_SERVER, this.textRenderer)
                     .setCentered(true)
                     .setMaxRows(3)
                     .setMaxWidth(MathHelper.ceil(this.width / 1.2))
               );
            this.layout.setHeaderHeight(widget.getHeight());
         } else {
            this.layout.setHeaderHeight(0);
         }
      } else if (ClientPacketManager.isAvailableProxy()) {
         this.layout.addHeader(WARN_ONLY_PROXY, this.textRenderer);
      } else {
         this.layout.addHeader(WARN_NO_SERVER, this.textRenderer);
      }

      this.fastMenu = (AbstractFastChooseWidget)this.layout.addBody(new PreviewFastChooseWidget(this, true, 0, 0, 512), Positioner::alignVerticalCenter);
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      linearLayout.add(ButtonWidget.builder(ScreenTexts.CANCEL, button -> this.close()).width(120).build());
      linearLayout.add(ButtonWidget.builder(FullMenuScreen.TITLE, button -> this.client.setScreen(new FullMenuScreen(this))).width(120).build());
      this.layout.forEachChild(x$0 -> {
         ClickableWidget var10000 = (ClickableWidget)this.addDrawableChild(x$0);
      });
      this.refreshWidgetPositions();
   }

   protected void refreshWidgetPositions() {
      if (this.fastMenu != null) {
         this.fastMenu.setSize(Math.min(Math.round(Math.min(this.width * 0.8F, (this.height - this.layout.getHeaderHeight()) * 0.8F)), 512));
      }

      this.layout.refreshPositions();
   }

   public void removed() {
      super.removed();
      if (this.fastMenu != null) {
         this.fastMenu.removed();
      }
   }

   protected void applyBlur(@NotNull DrawContext guiGraphics) {
   }

   public boolean keyPressed(int axialKey,int axialScan,int axialMods) {return keyPressed(new KeyInput(axialKey,axialScan,axialMods));}
    public boolean keyPressed(@NotNull KeyInput keyEvent) {
      if (this.supportsKeyboardNavigation()) {
         List<IChooseElement> chooseElements = this.fastMenu.getChooseElements();
         int digit = keyEvent.asNumber() - 1;
         if (digit >= 0 && digit < chooseElements.size() && this.onClick(chooseElements.get(digit), keyEvent, false)) {
            return true;
         }
      }

      if (PlatformTools.getConfig().closeWheelType.get() == CloseWheel.PRESS && EmotecraftClientMod.OPEN_MENU_KEY.matchesKey(keyEvent.key(),keyEvent.scancode())) {
         return this.onToggleKey(keyEvent);
      } else if (!super.keyPressed(keyEvent.key(),keyEvent.scancode(),keyEvent.modifiers())) {
         return false;
      } else {
         if (this.supportsKeyboardNavigation() && (keyEvent.isRight() || keyEvent.isLeft())) {
            this.fastMenu.keyPressed(keyEvent);
         }

         return true;
      }
   }

   public boolean keyReleased(int axialKey,int axialScan,int axialMods) {return keyReleased(new KeyInput(axialKey,axialScan,axialMods));}
    public boolean keyReleased(@NotNull KeyInput keyEvent) {
      return PlatformTools.getConfig().closeWheelType.get() == CloseWheel.HOLD && EmotecraftClientMod.OPEN_MENU_KEY.matchesKey(keyEvent.key(),keyEvent.scancode())
         ? this.onToggleKey(keyEvent)
         : super.keyReleased(keyEvent.key(),keyEvent.scancode(),keyEvent.modifiers());
   }

   public boolean mouseClicked(double axialX,double axialY,int axialButton) {return mouseClicked(new Click(axialX,axialY,axialButton),false);}
    public boolean mouseClicked(@NotNull Click event, boolean bl) {
      return PlatformTools.getConfig().closeWheelType.get() == CloseWheel.PRESS && EmotecraftClientMod.OPEN_MENU_KEY.matchesMouse(event.button())
         ? this.onToggleKey(event)
         : super.mouseClicked(event.x(),event.y(),event.button());
   }

   public boolean mouseReleased(double axialX,double axialY,int axialButton) {return mouseReleased(new Click(axialX,axialY,axialButton));}
    public boolean mouseReleased(@NotNull Click event) {
      return PlatformTools.getConfig().closeWheelType.get() == CloseWheel.HOLD && EmotecraftClientMod.OPEN_MENU_KEY.matchesMouse(event.button())
         ? this.onToggleKey(event)
         : super.mouseReleased(event.x(),event.y(),event.button());
   }

   protected boolean onToggleKey(AbstractInput event) {
      this.close();
      return true;
   }

   public void tick() {
      super.tick();
      if (this.fastMenu != null) {
         this.fastMenu.tick();
      }
   }

   public boolean shouldPause() {
      return false;
   }

   public void close() {
      this.client.setScreen(this.parent);
   }

   @Override
   public boolean doHoverPart(IChooseElement part) {
      return part.hasEmote();
   }

   @Override
   public boolean isValidClickButton(MouseInput info) {
      return info.button() == 0;
   }

   @Override
   public boolean onClick(IChooseElement element, AbstractInput event, boolean unused) {
      if (element.getEmote() != null) {
         boolean bl = element.getEmote().playEmote();
         if (bl) {
            MinecraftClient.getInstance().setScreen(null);
         }

         return bl;
      } else {
         return false;
      }
   }

   @Override
   public boolean doesShowInvalid() {
      return false;
   }

   @Override
   public boolean supportsKeyboardNavigation() {
      return PlatformTools.getConfig().enableWheelKeyboardNav.get();
   }
}
