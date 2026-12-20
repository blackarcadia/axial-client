package io.github.kosmx.emotes.arch.screen.widget;

import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.screen.utils.PageButton;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import com.axial.compat.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.navigation.GuiNavigation;
import net.minecraft.client.gui.navigation.GuiNavigationPath;
import net.minecraft.client.gui.screen.recipebook.RecipeBookResults;
import net.minecraft.client.gui.widget.ClickableWidget;
import com.axial.compat.KeyInput;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractFastChooseWidget extends ClickableWidget implements ParentElement {
   private final List<ClickableWidget> elements = new ArrayList<>();
   private final List<IChooseElement> chooseElements = new ArrayList<>();
   public final FastChooseController controller;
   @Nullable
   private Element focused;
   private boolean isDragging;
   protected final PageButton forwardButton = new PageButton(RecipeBookResults.PAGE_FORWARD_TEXTURES, false, this::onForwardButton);
   protected final PageButton backButton = new PageButton(RecipeBookResults.PAGE_BACKWARD_TEXTURES, false, this::onBackButton);
   private static int currentPage;
   private double scrollAccumulator = 0.0;

   protected AbstractFastChooseWidget(FastChooseController controller, int x, int y, int size, Text message) {
      super(x, y, size, size, message);
      this.controller = controller;
      this.elements.add(this.forwardButton);
      this.elements.add(this.backButton);
   }

   protected void renderWidget(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
      int centerX = this.getX() + this.getWidth() / 2;
      int centerY = this.getY() + this.getHeight() / 2;
      Text text = Text.literal(String.valueOf(this.getCurrentPage() + 1));
      TextRenderer font = MinecraftClient.getInstance().textRenderer;
      int textWidth = font.getWidth(text);
      int buttonPadding = Math.max((12 + textWidth) / 2 + 2, this.globalPadding());
      this.forwardButton.setPosition(centerX - this.forwardButton.getWidth() / 2 + buttonPadding, centerY - this.forwardButton.getHeight() / 2);
      this.backButton.setPosition(centerX - this.backButton.getWidth() / 2 - buttonPadding, centerY - this.backButton.getHeight() / 2);
      guiGraphics.drawTextWithShadow(font, text, centerX - textWidth / 2, centerY - 9 / 2, -1);

      for (Drawable renderable : this.elements) {
         renderable.render(guiGraphics, mouseX, mouseY, partialTick);
      }
   }

   public int globalPadding() {
      return Math.min(this.getWidth() / 8, this.getHeight() / 8);
   }

   public abstract void tick();

   public void removed() {
      for (ClickableWidget widget : this.elements) {
         if (widget instanceof IChooseElement element) {
            element.removed();
         }
      }
   }

   @NotNull
   public List<ClickableWidget> children() {
      return this.elements;
   }

   protected void addChild(ClickableWidget widget) {
      this.elements.add(widget);
      if (widget instanceof IChooseElement element) {
         this.chooseElements.add(element);
      }
   }

   public List<IChooseElement> getChooseElements() {
      return this.chooseElements;
   }

   public boolean isDragging() {
      return this.isDragging;
   }

   public void setDragging(boolean isDragging) {
      this.isDragging = isDragging;
   }

   @Nullable
   public Element getFocused() {
      return this.focused;
   }

   public void setFocused(@Nullable Element focused) {
      if (this.focused != null) {
         this.focused.setFocused(false);
      }

      if (focused != null) {
         focused.setFocused(true);
      }

      this.focused = focused;
   }

   public int getCurrentPage() {
      return currentPage;
   }

   public void setSize(int size) {
      this.setDimensions(size, size);
   }

   public void playDownSound(SoundManager handler) {
   }

   public boolean mouseClicked(double axialX, double axialY, int axialButton) { return mouseClicked(new Click(axialX,axialY,axialButton),false); }
    public boolean mouseClicked(Click event, boolean bl) {
      super.mouseClicked(event.x(),event.y(),event.button());
      return super.mouseClicked(event.x(),event.y(),event.button());
   }

   protected void onForwardButton(PageButton button) {
      if (currentPage < PlatformTools.getConfig().fastMenuEmotes.length - 1) {
         currentPage++;
      } else {
         currentPage = 0;
      }
   }

   protected void onBackButton(PageButton button) {
      if (currentPage > 0) {
         currentPage--;
      } else {
         currentPage = PlatformTools.getConfig().fastMenuEmotes.length - 1;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      boolean ret = super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      this.scrollAccumulator += scrollX;

      int maxPages;
      for (maxPages = PlatformTools.getConfig().fastMenuEmotes.length; this.scrollAccumulator >= 2.0; ret = true) {
         this.scrollAccumulator -= 2.0;
         currentPage = (currentPage + 1) % maxPages;
      }

      while (this.scrollAccumulator <= -2.0) {
         this.scrollAccumulator += 2.0;
         currentPage = (currentPage - 1 + maxPages) % maxPages;
         ret = true;
      }

      return ret;
   }

   @Nullable
   public GuiNavigationPath getNavigationPath(GuiNavigation event) {
      return super.getNavigationPath(event);
   }

   public boolean mouseReleased(double axialX, double axialY, int axialButton) { return mouseReleased(new Click(axialX,axialY,axialButton)); }
    public boolean mouseReleased(Click event) {
      super.mouseReleased(event.x(),event.y(),event.button());
      return super.mouseReleased(event.x(),event.y(),event.button());
   }

   public boolean mouseDragged(double axialX, double axialY, int axialButton, double axialDx, double axialDy) { return mouseDragged(new Click(axialX,axialY,axialButton),axialDx,axialDy); }
    public boolean mouseDragged(Click event, double d, double e) {
      super.mouseDragged(event.x(),event.y(),event.button(),d,e);
      return super.mouseDragged(event.x(),event.y(),event.button(),d,e);
   }

   public boolean isFocused() {
      return super.isFocused();
   }

   public void setFocused(boolean focused) {
      super.setFocused(focused);
   }

   public boolean keyPressed(int axialKey,int axialScan,int axialMods) {return keyPressed(new KeyInput(axialKey,axialScan,axialMods));}
    public boolean keyPressed(@NotNull KeyInput event) {
      if (this.controller.supportsKeyboardNavigation()) {
         if (event.isLeft()) {
            this.onBackButton(this.backButton);
         }

         if (event.isRight()) {
            this.onForwardButton(this.forwardButton);
         }
      }

      return super.keyPressed(event.key(),event.scancode(),event.modifiers());
   }
}
