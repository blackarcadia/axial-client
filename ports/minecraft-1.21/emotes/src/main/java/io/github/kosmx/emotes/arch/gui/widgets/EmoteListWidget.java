package io.github.kosmx.emotes.arch.gui.widgets;

import com.mojang.blaze3d.platform.GlStateManager;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.gui.widgets.search.ISearchEngine;
import io.github.kosmx.emotes.arch.gui.widgets.search.VanillaSearch;
import io.github.kosmx.emotes.arch.screen.utils.BageUtils;
import io.github.kosmx.emotes.arch.screen.utils.PageButton;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.mc.McUtils;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;

import net.minecraft.client.gui.DrawContext;



import net.minecraft.client.gui.screen.recipebook.RecipeBookResults;
import com.axial.compat.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import com.axial.compat.AlwaysSelectedEntryListWidget.Entry;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import com.axial.compat.ColorHelper;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EmoteListWidget extends AlwaysSelectedEntryListWidget<EmoteListWidget.ListEntry> {
   private static final List<Text> LAST_OPENED_PATH = new CopyOnWriteArrayList<>();
   private final EmoteListWidget.FolderEntry mainFolder = new EmoteListWidget.FolderEntry(Text.translatable("emotecraft.folder.main"));
   private EmoteListWidget.FolderEntry lastClickedFolder;
   private boolean compactMode;
   private HeaderEntry headerEntry;
   private final PageButton backButton = new PageButton(20, 20, RecipeBookResults.PAGE_BACKWARD_TEXTURES, true, button -> {
      this.setLastFolder(null);
      if (this.lastClickedFolder == null) {
         this.setScrollY(0.0);
      } else {
         this.centerScrollOn(this.lastClickedFolder);
      }
   });

   public EmoteListWidget(MinecraftClient minecraft, int width, int height, int y, int itemHeight) {
      super(minecraft, width, height, y, itemHeight);
      this.centerListVertically = false;
      this.backButton.active = false;
   }

   public int getRowWidth() {
      return this.compactMode ? this.width : this.width / 2;
   }

   protected int getScrollbarX() {
      return !this.compactMode ? super.getScrollbarX() : this.getX() + this.getRowWidth() - 6;
   }

   protected void renderSelection(DrawContext guiGraphics, EmoteListWidget.ListEntry entry, int outerColor) {
      if (this.compactMode && this.overflows()) {
         int j = entry.getX();
         int k = entry.getY();
         int l = j + entry.getWidth() - 8;
         int m = k + entry.getHeight();
         guiGraphics.fill(j, k, l, m, outerColor);
         guiGraphics.fill(j + 1, k + 1, l - 1, m - 1, -16777216);
      } else {
         super.drawSelectionHighlight(guiGraphics, entry, outerColor);
      }
   }

   @Override protected void renderHeader(DrawContext context,int x,int y) {
      if(headerEntry!=null){headerEntry.bounds(getRowLeft(),y,getRowWidth(),13);headerEntry.render(context,0,0,false,0);}
   }

   public void setEmotes(Iterable<EmoteHolder> list, boolean showInvalid) {
      this.mainFolder.entries.clear();

      for (EmoteHolder emoteHolder : list) {
         if (emoteHolder.folder.isEmpty()) {
            this.mainFolder.entries.put(emoteHolder.get(), new EmoteListWidget.EmoteEntry(emoteHolder));
         } else {
            this.createFoldersTree(emoteHolder.folder).entries.put(emoteHolder.get(), new EmoteListWidget.EmoteEntry(emoteHolder));
         }
      }

      if (showInvalid) {
         for (EmoteHolder emoteHolderx : this.getEmptyEmotes()) {
            this.mainFolder.entries.put(emoteHolderx.get(), new EmoteListWidget.EmoteEntry(emoteHolderx));
         }
      }

      this.filter(VanillaSearch.INSTANCE, false, "");

      for (Text folderName : LAST_OPENED_PATH) {
         EmoteListWidget.ListEntry child = Objects.requireNonNullElse(this.lastClickedFolder, this.mainFolder).entries.get(folderName);
         if (!(child instanceof EmoteListWidget.FolderEntry folder)) {
            break;
         }

         this.lastClickedFolder = folder;
         this.setLastFolder(folder);
      }
   }

   public void filter(ISearchEngine engine, boolean isSearchActive, String search) {
      this.clearEntries();
      this.headerEntry=new HeaderEntry();setRenderHeader(true,13);
      this.setSelected(null);
      engine.filter(this.getEmotes(isSearchActive).stream(), search).forEach(x$0 -> this.addEntry(x$0));
      this.refreshScroll();
   }

   public EmoteListWidget.FolderEntry createFoldersTree(List<Text> folders) {
      EmoteListWidget.FolderEntry last = this.mainFolder;

      for (Text folder : folders) {
         last = last.getOrCreateFolder(folder);
      }

      return last;
   }

   public Iterable<EmoteHolder> getEmptyEmotes() {
      Collection<EmoteHolder> empties = new LinkedList<>();

      for (Pair<UUID, Key> pair : PlatformTools.getConfig().emoteKeyMap) {
         if (!EmoteHolder.list.containsKey(pair.left())) {
            empties.add(new EmoteHolder.Empty((UUID)pair.left()));
         }
      }

      return empties;
   }

   public List<EmoteListWidget.ListEntry> getEmotes(boolean isSearchActive) {
      List<EmoteListWidget.ListEntry> emotes = new ArrayList<>();
      this.mainFolder.collectEmotes(isSearchActive, emotes);
      emotes.sort(EmoteListWidget.ListEntry::compareTo);
      return Collections.unmodifiableList(emotes);
   }

   public void position(int width, ThreePartsLayoutWidget layout) {
      super.position(width, layout);
      if (this.compactMode) {
         layout.refreshPositions();
         this.refreshScroll();
      }
   }

   public void position(int width, int height, int x, int y) {
      super.position(this.compactMode ? width / 3 : width, height, x, y);
   }

   @Nullable
   public EmoteHolder getFocusedEmote() {
      return this.getFocused() instanceof EmoteListWidget.EmoteEntry emote ? emote.getEmote() : null;
   }

   @Nullable
   public EmoteListWidget.ListEntry getHovered() {
      return (EmoteListWidget.ListEntry)super.getHoveredEntry();
   }

   public void setSelected(@Nullable EmoteListWidget.ListEntry selected) {
      super.setSelected(selected);
      if (selected instanceof EmoteListWidget.FolderEntry folder) {
         this.lastClickedFolder = folder;
         this.setLastFolder(folder);
      }
   }

   public boolean setLastFolder(EmoteListWidget.FolderEntry folder) {
      if (this.mainFolder.setLastFolder(folder)) {
         this.backButton.active = this.mainFolder.next != null;
         LAST_OPENED_PATH.clear();
         updateLastOpenedPath(this.mainFolder.next);
         return true;
      } else {
         return false;
      }
   }

   public void setCompactMode(boolean compactMode) {
      this.compactMode = compactMode;
   }

   public static MutableText appendScreenPath(EmoteListWidget.FolderEntry folder, MutableText component) {
      component = component.append(McUtils.SLASH).append(ScreenTexts.SPACE);
      return folder.next != null
         ? appendScreenPath(folder.next, component.append(folder.name).append(ScreenTexts.SPACE))
         : component.append(folder.name.copy().styled(style -> style.withBold(true)));
   }

   private static void updateLastOpenedPath(@Nullable EmoteListWidget.FolderEntry folder) {
      if (folder != null) {
         LAST_OPENED_PATH.add(folder.name);
         if (folder.next != null) {
            updateLastOpenedPath(folder.next);
         }
      }
   }

   public PageButton createBackButton() {
      return this.backButton;
   }

   public class EmoteEntry extends EmoteListWidget.ListEntry {
      public final EmoteHolder emote;

      public EmoteEntry(EmoteHolder emote) {
         super(emote.name, emote.description, emote.bages);
         this.emote = emote;
      }

      @Override
      public void renderAdditional(DrawContext matrices, int mouseX, int mouseY, boolean hovered, float tickDelta) {
         if (!this.emote.author.getString().isEmpty()) {
            Text text = Text.translatable("emotecraft.emote.author").formatted(Formatting.GOLD).append(this.emote.author);
            matrices.drawTextWithShadow(EmoteListWidget.this.client.textRenderer, text, this.getContentX() + 31, this.getContentY() + 23, -8355712);
         }

         Identifier texture = this.emote.getIconIdentifier();
         if (texture != null) {
            GlStateManager._enableBlend();
            com.axial.compat.GuiTextures.draw(matrices, texture, this.getContentX(), this.getContentY(), 0.0F, 0.0F, 32, 32, 256, 256, 256, 256);
            GlStateManager._disableBlend();
         }
      }

      public EmoteHolder getEmote() {
         return this.emote;
      }

      @NotNull
      @Override
      public Text getNarration() {
         return this.emote.name;
      }

      @Override
      public boolean matches(String string) {
         return super.matches(string)
            || this.description.getString().toLowerCase().contains(string.toLowerCase())
            || this.emote.fileName != null && this.emote.fileName.getString().toLowerCase().contains(string.toLowerCase())
            || this.emote.author.getString().equalsIgnoreCase(string);
      }

      @Override
      protected void collectEmotes(boolean excludeFolders, List<EmoteListWidget.ListEntry> collection) {
         collection.add(this);
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof EmoteListWidget.EmoteEntry entry && this.emote.equals(entry.emote);
      }

      @Override
      public int hashCode() {
         return this.emote.hashCode();
      }

      @Override
      public int compareTo(@NotNull EmoteListWidget.ListEntry o) {
         return o instanceof EmoteListWidget.EmoteEntry ? super.compareTo(o) : 1;
      }
   }

   public class FolderEntry extends EmoteListWidget.ListEntry {
      public static final Identifier FOLDER = McUtils.newIdentifier("textures/folder.png");
      public static final Identifier FOLDER_OPEN = McUtils.newIdentifier("textures/folder_open.png");
      public static final Text FOLDER_DESC = Text.translatable("emotecraft.folder");
      private final Map<Object, EmoteListWidget.ListEntry> entries = new HashMap<>();
      private EmoteListWidget.FolderEntry next;

      private FolderEntry(Object obj) {
         this((Text)obj);
      }

      public FolderEntry(@NotNull Text name) {
         super(name, FOLDER_DESC, Collections.emptyList());
      }

      @Override
      public void renderAdditional(DrawContext guiGraphics, int mouseX, int mouseY, boolean hovering, float tickDelta) {
         com.axial.compat.GuiTextures.draw(guiGraphics, hovering ? FOLDER_OPEN : FOLDER, this.getX(), this.getContentY(), 0.0F, 0.0F, 32, 32, 32, 32);
      }

      @Override
      protected void collectEmotes(boolean isSearchActive, List<EmoteListWidget.ListEntry> collection) {
         if (this.next != null && this.entries.containsValue(this.next)) {
            this.next.collectEmotes(isSearchActive, collection);
         } else {
            for (EmoteListWidget.ListEntry entry : this.entries.values()) {
               if (entry instanceof EmoteListWidget.FolderEntry folder) {
                  boolean isInvalid = StringUtils.isBlank(this.name.getString());
                  if (!isInvalid) {
                     collection.add(folder);
                  }

                  if (isSearchActive || isInvalid) {
                     for (EmoteListWidget.ListEntry folderEntry : folder.entries.values()) {
                        folderEntry.collectEmotes(isSearchActive, collection);
                     }
                  }
               } else {
                  entry.collectEmotes(isSearchActive, collection);
               }
            }
         }
      }

      public boolean setLastFolder(EmoteListWidget.FolderEntry folder) {
         if (this.next != null) {
            if (folder == null && this.next.next == null) {
               this.setSelectedFolder(null);
               return true;
            } else {
               return this.next.setLastFolder(folder);
            }
         } else {
            return this.setSelectedFolder(folder);
         }
      }

      public boolean setSelectedFolder(EmoteListWidget.FolderEntry folder) {
         if (folder != null && !this.entries.containsValue(folder)) {
            return false;
         } else {
            this.next = folder;
            return true;
         }
      }

      public EmoteListWidget.FolderEntry getOrCreateFolder(Text name) {
         return (EmoteListWidget.FolderEntry)this.entries.computeIfAbsent(name, x$0 -> EmoteListWidget.this.new FolderEntry(x$0));
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof EmoteListWidget.FolderEntry entry && this.name.equals(entry.name);
      }

      @Override
      public int hashCode() {
         return this.name.hashCode();
      }

      @Override
      public int compareTo(@NotNull EmoteListWidget.ListEntry o) {
         return o instanceof EmoteListWidget.FolderEntry ? super.compareTo(o) : -1;
      }
   }

   public class HeaderEntry extends EmoteListWidget.ListEntry {
      public HeaderEntry() {
         super(ScreenTexts.EMPTY, ScreenTexts.EMPTY, Collections.emptyList());
      }

      @Override
      public void render(DrawContext guiGraphics, int mouseX, int mouseY, boolean hovered, float tickDelta) {
         Text path = EmoteListWidget.appendScreenPath(EmoteListWidget.this.mainFolder, Text.empty());
         if (EmoteListWidget.this.compactMode) {
            com.axial.compat.GuiText.marquee(guiGraphics,path, this.getContentX(), this.getContentX(), this.getContentRightEnd(), this.getContentY(), this.getContentY() + 9);
         } else {
            com.axial.compat.GuiText.text(guiGraphics,path, this.getContentX(), this.getContentRightEnd(), this.getContentY(), this.getContentY() + 9);
         }
      }

      @Override
      public void renderAdditional(DrawContext matrices, int mouseX, int mouseY, boolean hovered, float tickDelta) {
      }

      @Override
      protected void collectEmotes(boolean isSearchActive, List<EmoteListWidget.ListEntry> collection) {
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof EmoteListWidget.HeaderEntry;
      }

      @Override
      public int hashCode() {
         return 984359084;
      }

      @Override
      public int compareTo(@NotNull EmoteListWidget.ListEntry o) {
         return 1;
      }

      @Override
      public boolean matches(String string) {
         return false;
      }
   }

   public abstract class ListEntry extends Entry<EmoteListWidget.ListEntry> implements Comparable<EmoteListWidget.ListEntry> {
      public final Text name;
      public final Text description;
      public final List<Text> bages;

      public ListEntry(@NotNull Text name, Text description, List<Text> bages) {
         this.name = name;
         this.description = description;
         this.bages = bages;
      }

      public void render(DrawContext matrices, int mouseX, int mouseY, boolean hovered, float tickDelta) {
         int maxX = this.getContentRightEnd() - (EmoteListWidget.this.compactMode && EmoteListWidget.this.overflows() ? 7 : 0);
         matrices.enableScissor(this.getX() - 1, this.getY() - 1, maxX, this.getY() + this.getHeight() + 1);
         if (hovered) {

            matrices.fill(this.getContentX() - 1, this.getContentY() - 1, maxX, this.getContentBottomEnd() + 1, ColorHelper.getArgb(128, 66, 66, 66));
         }

         int maxBadgesWidth = Math.max(maxX - EmoteListWidget.this.client.textRenderer.getWidth(this.name), maxX / 3) - (this.getContentX() + 31);
         int badgeWidth = BageUtils.drawBadges(matrices, EmoteListWidget.this.client.textRenderer, this.bages, maxX, this.getContentY(), maxBadgesWidth, true);
         com.axial.compat.GuiText.marquee(matrices,this.name, this.getContentX() + 31, this.getContentX() + 31, maxX - badgeWidth, this.getContentY(), this.getContentY() + 9);
         matrices.drawTextWithShadow(EmoteListWidget.this.client.textRenderer, this.description, this.getContentX() + 31, this.getContentY() + 12, -8355712);
         this.renderAdditional(matrices, mouseX, mouseY, hovered, tickDelta);
         matrices.disableScissor();
      }

      public abstract void renderAdditional(DrawContext var1, int var2, int var3, boolean var4, float var5);

      @NotNull
      public Text getNarration() {
         return this.name;
      }

      public boolean matches(String string) {
         return this.name.getString().toLowerCase().contains(string.toLowerCase());
      }

      protected abstract void collectEmotes(boolean var1, List<EmoteListWidget.ListEntry> var2);

      @Override
      public abstract boolean equals(Object var1);

      @Override
      public abstract int hashCode();

      public int compareTo(@NotNull EmoteListWidget.ListEntry o) {
         return this.name.getString().compareTo(o.name.getString());
      }
   }
}
