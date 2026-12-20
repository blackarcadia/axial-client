package io.github.kosmx.emotes.arch.screen.ingame;

import io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget;
import io.github.kosmx.emotes.arch.screen.EmoteMenu;
import io.github.kosmx.emotes.arch.screen.components.EmoteSubScreen;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.main.emotePlay.EmotePlayer;
import io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class FullMenuScreen extends EmoteSubScreen {
   protected static final Text TITLE = Text.translatable("emotecraft.emotelist");
   protected static final Text CONFIG = Text.translatable("emotecraft.config");

   public FullMenuScreen(Screen parent) {
      super(TITLE, false, parent);
   }

   @Override
   protected void addOptions() {
      this.list.setEmotes(EmoteHolder.list, false);
   }

   @Override
   protected void addFooter() {
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      if (this.list != null) {
         linearLayout.add(this.list.createBackButton());
      }

      linearLayout.add(ButtonWidget.builder(ScreenTexts.CANCEL, button -> this.close()).build());
      linearLayout.add(ButtonWidget.builder(CONFIG, button -> this.client.setScreen(new EmoteMenu(this))).build());
   }

   @Override
   protected void onPressed(EmoteListWidget.ListEntry selected) {
      if (selected instanceof EmoteListWidget.EmoteEntry entry && entry.getEmote().playEmote() && this.lastScreen instanceof FastMenuScreen fast) {
         this.lastScreen = fast.parent;
      }
   }

   protected void applyBlur(float delta) {
      ClientPlayerEntity var3 = this.client.player;
      if (!(var3 instanceof IPlayerEntity) || !EmotePlayer.isRunningEmote(((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)var3).emotecraft$getEmote())) {
         super.applyBlur(delta);
      }
   }

   @Override
   protected void refreshWidgetPositions() {
      this.addOptions();
      super.refreshWidgetPositions();
      this.layout.refreshPositions();
   }

   @Override
   public void tick() {
      if (this.preview != null && this.list.getSelectedOrNull() == this.list.getHovered()) {
         ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.preview.getMannequin()).stopEmote();
      }

      super.tick();
   }

   public boolean shouldPause() {
      return false;
   }
}
