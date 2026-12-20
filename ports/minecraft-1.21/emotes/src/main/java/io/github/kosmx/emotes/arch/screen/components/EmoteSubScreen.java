package io.github.kosmx.emotes.arch.screen.components;

import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.Animation.LoopType;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget;
import io.github.kosmx.emotes.arch.gui.widgets.PlayerPreview;
import io.github.kosmx.emotes.arch.gui.widgets.search.ISearchEngine;
import io.github.kosmx.emotes.arch.screen.utils.EmoteListener;
import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.server.serializer.EmoteSerializer;
import io.github.kosmx.emotes.server.serializer.EmoteWriter;
import io.github.kosmx.emotes.server.services.InstanceService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

public abstract class EmoteSubScreen extends Screen {
   protected final boolean reloadOnOpen;
   protected final ISearchEngine searchEngine;
   protected Screen lastScreen;
   @Nullable
   public EmoteListener watcher;
   @Nullable
   protected PlayerPreview preview;
   @Nullable
   protected EmoteListWidget list;
   protected ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);
   @Nullable
   protected TextFieldWidget searchBox;

   protected EmoteSubScreen(Text title, boolean reloadOnOpen, Screen lastScreen) {
      this(title, reloadOnOpen, ISearchEngine.getInstance(), lastScreen);
   }

   protected EmoteSubScreen(Text title, boolean reloadOnOpen, ISearchEngine searchEngine, Screen lastScreen) {
      super(title);
      this.reloadOnOpen = reloadOnOpen;
      this.searchEngine = searchEngine;
      this.lastScreen = lastScreen;
   }

   public void onDisplayed() {
      if (this.watcher == null) {
         this.watcher = EmoteListener.create(InstanceService.INSTANCE.getExternalEmoteDir());
         if (this.reloadOnOpen && this.watcher != null) {
            this.watcher.load(this::addOptions, this.client);
         }
      }

      super.onDisplayed();
   }

   protected void init() {
      this.addTitle();
      this.addPlayerPreview();
      this.addContents();
      this.addFooter();
      this.layout.forEachChild(x$0 -> {
         ClickableWidget var10000 = (ClickableWidget)this.addDrawableChild(x$0);
      });
      this.refreshWidgetPositions();
   }

   protected void addTitle() {
      this.searchBox = (TextFieldWidget)this.layout
         .addHeader(
            this.searchEngine
               .createEditBox(this.textRenderer, RecipeBookWidget.SEARCH_HINT_TEXT, () -> Objects.requireNonNull(this.list).getEmotes(this.isSearchActive()))
         );
      this.searchBox.setPlaceholder(RecipeBookWidget.SEARCH_HINT_TEXT);
      this.searchBox.setChangedListener(string -> Objects.requireNonNull(this.list).filter(this.searchEngine, this.isSearchActive(), string));
   }

   protected void addPlayerPreview() {
      this.preview = (PlayerPreview)this.layout
         .addBody(new PlayerPreview(this.client.getGameProfile(), 0, 0, 0, 0, true), layoutSettings -> layoutSettings.alignLeft().marginLeft(8));
   }

   protected EmoteListWidget newEmoteListWidget() {
      return new EmoteListWidget(this.client, this.width, this.layout.getContentHeight(), this.layout.getHeaderHeight(), 36) {
         @Override
         public void setSelected(@Nullable EmoteListWidget.ListEntry entry) {
            super.setSelected(entry);
            EmoteSubScreen.this.onPressed(entry);
         }

         @Override
         public boolean setLastFolder(EmoteListWidget.FolderEntry folder) {
            if (super.setLastFolder(folder)) {
               if (EmoteSubScreen.this.searchBox != null) {
                  EmoteSubScreen.this.searchBox.setText("");
               }

               if (EmoteSubScreen.this.preview != null) {
                  ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)EmoteSubScreen.this.preview.getMannequin()).stopEmote();
               }

               return true;
            } else {
               return false;
            }
         }
      };
   }

   protected void addContents() {
      this.list = (EmoteListWidget)this.layout.addBody(this.newEmoteListWidget());
      this.addOptions();
   }

   protected abstract void addOptions();

   protected void addFooter() {
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      if (this.list != null) {
         linearLayout.add(this.list.createBackButton());
      }

      linearLayout.add(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close()).width(200).build());
   }

   protected abstract void onPressed(@Nullable EmoteListWidget.ListEntry var1);

   protected void refreshWidgetPositions() {
      this.layout.refreshPositions();
      if (this.preview != null) {
         this.preview.setDimensions(this.width / 6, this.height / 2);
      }

      if (this.list != null) {
         this.list.position(this.width, this.layout);
         if (this.preview != null) {
            this.preview.visible = this.preview.getRight() <= this.list.getRowLeft();
         }
      }
   }

   public void tick() {
      if (this.watcher != null) {
         try {
            if (this.watcher.pollForChange()) {
               this.watcher.load(this::addOptions, this.client);
            }
         } catch (IOException var3) {
            CommonData.LOGGER.warn("Failed to poll for directory changes, stopping", var3);
            this.closeWatcher();
         }
      }

      super.tick();
      if (this.preview != null) {
         EmoteListWidget.ListEntry hovered = this.list.getHovered();
         if (this.list.getSelectedOrNull() == hovered) {
            hovered = null;
         }

         if (hovered instanceof EmoteListWidget.EmoteEntry emote) {
            this.preview.playAnimation(emote.emote.emote, LoopType.DEFAULT, true);
         } else if (hovered instanceof EmoteListWidget.FolderEntry) {
            ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.preview.getMannequin()).stopEmote();
         }

         this.preview.tick();
      }
   }

   public void removed() {
      if (this.watcher != null) {
         this.watcher.blockWhileLoading();
      }

      super.removed();
      if (this.preview != null) {
         ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.preview.getMannequin()).stopEmote();
      }
   }

   private void closeWatcher() {
      if (this.watcher != null) {
         try {
            this.watcher.close();
            this.watcher = null;
         } catch (Throwable var2) {
            CommonData.LOGGER.warn("Failed to close watcher!", var2);
         }
      }
   }

   public void close() {
      if (this.watcher != null && this.watcher.isLoading()) {
         PlatformTools.addToast(EmoteListener.RELOADING_WAIT);
      } else {
         this.client.setScreen(this.lastScreen);
      }
   }

   public boolean shouldCloseOnEsc() {
      return this.watcher == null || !this.watcher.isLoading();
   }

   public void render(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.searchEngine.render(guiGraphics, mouseX, mouseY, partialTick);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      return this.searchEngine.mouseScrolled(mouseX, mouseY, scrollX, scrollY) ? true : super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   public void onFilesDropped(List<Path> paths) {
      for (Path path : paths) {
         try (Stream<Path> stream = Files.walk(path)) {
            stream.forEach(emote -> {
               Map<String, Animation> animations = EmoteSerializer.serializeExternalEmote(emote);
               if (!animations.isEmpty()) {
                  for (Animation animation : animations.values()) {
                     try {
                        EmoteWriter.writeAnimationInBestFormat(animation, InstanceService.INSTANCE.getExternalEmoteDir());
                     } catch (Throwable var5) {
                        CommonData.LOGGER.warn("Failed to move animation!", var5);
                     }
                  }
               }
            });
         } catch (Throwable var9) {
            CommonData.LOGGER.warn("Failed to walk!", var9);
         }
      }
   }

   public boolean isSearchActive() {
      return this.searchBox != null && !StringUtils.isBlank(this.searchBox.getText());
   }
}
