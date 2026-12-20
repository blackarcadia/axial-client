package io.github.kosmx.emotes.arch.gui.widgets.search;

import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.gui.widgets.EmoteListWidget;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public interface ISearchEngine extends Drawable {
   TextFieldWidget createEditBox(TextRenderer var1, Text var2, Supplier<List<EmoteListWidget.ListEntry>> var3);

   boolean mouseScrolled(double var1, double var3, double var5, double var7);

   Stream<EmoteListWidget.ListEntry> filter(Stream<EmoteListWidget.ListEntry> var1, String var2);

   static ISearchEngine getInstance() {
      return VanillaSearch.INSTANCE;
   }
}
