package io.github.kosmx.emotes.arch.gui.widgets.search;

import io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class VanillaSearch implements ISearchEngine {
   public static final VanillaSearch INSTANCE = new VanillaSearch();

   protected VanillaSearch() {
   }

   @Override
   public TextFieldWidget createEditBox(TextRenderer font, Text message, Supplier<List<EmoteListWidget.ListEntry>> entries) {
      return new TextFieldWidget(font, 0, 0, 200, 20, message);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      return false;
   }

   public void render(DrawContext guiGraphics, int mouseX, int mouseY, float partialTick) {
   }

   @Override
   public Stream<EmoteListWidget.ListEntry> filter(Stream<EmoteListWidget.ListEntry> entries, String search) {
      return entries.filter(entry -> entry.matches(search.toLowerCase()));
   }
}
