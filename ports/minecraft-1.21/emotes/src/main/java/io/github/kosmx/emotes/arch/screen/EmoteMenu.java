package io.github.kosmx.emotes.arch.screen;
import com.axial.compat.AbstractInput;

import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.gui.screen.ConfigScreen;
import io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget;
import io.github.kosmx.emotes.arch.screen.components.EmoteSubScreen;
import io.github.kosmx.emotes.arch.screen.widget.AbstractFastChooseWidget;
import io.github.kosmx.emotes.arch.screen.widget.FastChooseController;
import io.github.kosmx.emotes.arch.screen.widget.IChooseElement;
import io.github.kosmx.emotes.arch.screen.widget.preview.PreviewFastChooseWidget;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.server.config.Serializer;
import java.util.UUID;
import com.axial.compat.Click;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.client.gui.widget.Positioner;
import net.minecraft.client.gui.widget.GridWidget.Adder;

import com.axial.compat.KeyInput;
import com.axial.compat.MouseInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

public class EmoteMenu extends EmoteSubScreen implements FastChooseController {
   private static final Text TITLE = Text.translatable("emotecraft.menu");
   public static final Text OPEN_FOLDER = Text.translatable("emotecraft.openFolder");
   private static final Text OPTIONS = Text.translatable("emotecraft.options.options");
   public static final Text RESET = Text.translatable("controls.reset");
   private static final Text KEYBIND = Text.translatable("emotecraft.options.keybind");
   private static final Text FASTMENU = Text.translatable("emotecraft.options.fastmenu")
      .append(ScreenTexts.SPACE)
      .append(Text.translatable("emotecraft.options.fastmenu2"))
      .append(ScreenTexts.SPACE)
      .append(Text.translatable("emotecraft.options.fastmenu3"));
   private static final Text SURE = Text.translatable("emotecraft.sure");
   private static final Text SURE2 = Text.translatable("emotecraft.sure2");
   private static final Text RESET_ONE = Text.translatable("controls.reset");
   private static final Text RESET_ALL = Text.translatable("controls.resetAll");
   private static final Text RESET_ALL_TITLE = Text.translatable("emotecraft.resetAllKeys.title");
   private static final Text RESET_ALL_MSG = Text.translatable("emotecraft.resetAllKeys.message");
   public long activeKeyTime;
   private ButtonWidget setKeyButton;
   private ButtonWidget resetButton;
   private boolean resetOnlySelected;
   protected AbstractFastChooseWidget fastChoose;

   public EmoteMenu(Screen parent) {
      super(TITLE, true, parent);
   }

   @Override
   protected void addContents() {
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addBody(DirectionalLayoutWidget.horizontal().spacing(8));
      this.list = (EmoteListWidget)linearLayout.add(this.newEmoteListWidget(), Positioner::alignBottom);
      this.list.setCompactMode(true);
      this.addOptions();
      GridWidget gridLayout = (GridWidget)linearLayout.add(new GridWidget());
      gridLayout.getMainPositioner().margin(4, 2, 4, 0);
      Adder rowHelper = gridLayout.createAdder(2);
      rowHelper.add(new MultilineTextWidget(KEYBIND, this.textRenderer).setMaxWidth(240), 2);
      this.setKeyButton = (ButtonWidget)rowHelper.add(ButtonWidget.builder(InputUtil.UNKNOWN_KEY.getLocalizedText(), button -> {
         if (this.list != null && this.list.getSelectedOrNull() != null) {
            this.activeKeyTime = 200L;
         }
      }).width(120).build());
      this.setKeyButton.active = false;
      this.resetButton = (ButtonWidget)rowHelper.add(ButtonWidget.builder(RESET, this::resetKeyAction).width(120).build());
      this.resetButton.active = false;
      rowHelper.add(new MultilineTextWidget(FASTMENU, this.textRenderer).setMaxWidth(240), 2, gridLayout.copyPositioner().marginTop(8));
      this.fastChoose = (AbstractFastChooseWidget)rowHelper.add(
         new PreviewFastChooseWidget(this, false, 0, 0, 256), 2, rowHelper.copyPositioner().alignHorizontalCenter().marginTop(4)
      );
   }

   @Override
   protected void addOptions() {
      if (this.list != null) {
         this.list.setEmotes(EmoteHolder.list, true);
      }
   }

   @Override
   protected void addFooter() {
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      if (this.list != null) {
         linearLayout.add(this.list.createBackButton());
      }

      linearLayout.add(ButtonWidget.builder(OPEN_FOLDER, button -> PlatformTools.openExternalEmotesDir()).width(120).build());
      linearLayout.add(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close()).width(120).build());
      linearLayout.add(ButtonWidget.builder(OPTIONS, button -> this.client.setScreen(new ConfigScreen(this))).width(120).build());
   }

   private void resetKeyAction(ButtonWidget button) {
      if (this.resetOnlySelected) {
         if (this.list == null || this.list.getFocused() == null) {
            return;
         }

         PlatformTools.getConfig().emoteKeyMap.removeL(this.list.getFocusedEmote().getUuid());
         this.onPressed((EmoteListWidget.ListEntry)this.list.getSelectedOrNull());
      } else {
         this.client.setScreen(new ConfirmScreen(aBoolean -> {
            if (aBoolean) {
               PlatformTools.getConfig().emoteKeyMap.clear();
               this.onPressed((EmoteListWidget.ListEntry)this.list.getSelectedOrNull());
            }

            this.client.setScreen(this);
         }, RESET_ALL_TITLE, RESET_ALL_MSG.copy().append(" (" + PlatformTools.getConfig().emoteKeyMap.size() + ")")));
      }
   }

   @Override
   protected void refreshWidgetPositions() {
      if (this.fastChoose != null) {
         this.fastChoose.setSize(Math.min(Math.round(Math.min(this.width / 2.5F, this.height / 2.3F)), 256));
      }

      super.refreshWidgetPositions();
   }

   @Override
   protected void onPressed(EmoteListWidget.ListEntry selected) {
      if (this.resetButton != null) {
         this.setKeyButton.active = this.resetButton.active = selected instanceof EmoteListWidget.EmoteEntry;
         if (selected instanceof EmoteListWidget.EmoteEntry entry) {
            this.setKeyButton.setMessage(getKey(entry.getEmote().getUuid()).getLocalizedText());
            this.resetOnlySelected = PlatformTools.getConfig().emoteKeyMap.containsL(entry.getEmote().getUuid());
         } else {
            this.resetOnlySelected = false;
         }

         if (this.resetOnlySelected) {
            this.resetButton.active = true;
            this.resetButton.setMessage(RESET_ONE);
         } else if (!PlatformTools.getConfig().emoteKeyMap.isEmpty()) {
            this.resetButton.active = true;
            this.resetButton.setMessage(RESET_ALL.copy().append(" (" + PlatformTools.getConfig().emoteKeyMap.size() + ")"));
         } else {
            this.resetButton.active = false;
            this.resetButton.setMessage(RESET_ONE);
         }
      }
   }

   @Override
   public void tick() {
      if (this.activeKeyTime == 1L) {
         this.setFocused(null);
      }

      if (this.activeKeyTime != 0L) {
         this.activeKeyTime--;
      }

      super.tick();
      if (this.fastChoose != null) {
         this.fastChoose.tick();
      }
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click event, boolean bl) {
      return this.activeKeyTime != 0L && this.list != null && this.list.getFocused() != null
         ? this.setKey(Type.MOUSE.createFromCode(event.button()))
         : super.mouseClicked(event.x(),event.y(),event.button());
   }

   private boolean setKey(Key key) {
      boolean bl = false;
      if (this.list != null && this.list.getFocused() != null) {
         bl = true;
         if (!this.applyKey(false, this.list.getFocusedEmote(), key)) {
            this.client.setScreen(new ConfirmScreen(choice -> {
               if (choice) {
                  this.applyKey(true, this.list.getFocusedEmote(), key);
               }

               this.client.setScreen(this);
            }, SURE, SURE2));
         }
      }

      return bl;
   }

   private boolean applyKey(boolean force, EmoteHolder emote, Key key) {
      boolean bl = true;

      for (EmoteHolder emoteHolder : EmoteHolder.list) {
         if (!key.equals(InputUtil.UNKNOWN_KEY) && getKey(emoteHolder.getUuid()).equals(key)) {
            bl = false;
            if (force) {
               PlatformTools.getConfig().emoteKeyMap.removeL(emoteHolder.getUuid());
            }
         }
      }

      if (bl || force) {
         PlatformTools.getConfig().emoteKeyMap.put(emote.getUuid(), key);
         this.onPressed((EmoteListWidget.ListEntry)this.list.getSelectedOrNull());
      }

      this.activeKeyTime = 0L;
      return bl;
   }

   @NotNull
   public static Key getKey(UUID emoteID) {
      Key key;
      return (key = PlatformTools.getConfig().emoteKeyMap.getR(emoteID)) == null ? InputUtil.UNKNOWN_KEY : key;
   }

   @Override
   public void removed() {
      super.removed();
      Serializer.INSTANCE.saveConfig();
      if (this.fastChoose != null) {
         this.fastChoose.removed();
      }
   }

   public boolean keyPressed(int axialKey, int axialScan, int axialMods) { return keyPressed(new KeyInput(axialKey,axialScan,axialMods)); }
    public boolean keyPressed(KeyInput keyEvent) {
      if (this.list == null || this.list.getFocused() == null || this.activeKeyTime == 0L) {
         return super.keyPressed(keyEvent.key(),keyEvent.scancode(),keyEvent.modifiers());
      } else {
         return keyEvent.isEscape() ? this.setKey(InputUtil.UNKNOWN_KEY) : this.setKey(InputUtil.fromKeyCode(keyEvent.key(),keyEvent.scancode()));
      }
   }

   @Override
   public boolean isValidClickButton(MouseInput info) {
      return (info.button() == 0 || info.button() == 1) && this.activeKeyTime == 0L;
   }

   @Override
   public boolean onClick(IChooseElement element, AbstractInput event, boolean bl) {
      if (this.activeKeyTime != 0L) {
         return false;
      } else if (event.getKeycode() == 1) {
         element.clearEmote();
         return true;
      } else if (this.list != null && this.list.getFocused() != null) {
         element.setEmote(this.list.getFocusedEmote());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean doHoverPart(IChooseElement part) {
      return this.activeKeyTime == 0L;
   }

   @Override
   public boolean doesShowInvalid() {
      return true;
   }

   @Override
   public boolean supportsKeyboardNavigation() {
      return false;
   }
}
