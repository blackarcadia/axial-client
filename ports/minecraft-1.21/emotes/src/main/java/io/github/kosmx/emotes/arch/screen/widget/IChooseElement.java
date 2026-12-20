package io.github.kosmx.emotes.arch.screen.widget;

import io.github.kosmx.emotes.main.EmoteHolder;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import org.jetbrains.annotations.Nullable;

public interface IChooseElement extends Element, Drawable {
   boolean hasEmote();

   @Nullable
   EmoteHolder getEmote();

   void clearEmote();

   void setEmote(EmoteHolder var1);

   void removed();
}
