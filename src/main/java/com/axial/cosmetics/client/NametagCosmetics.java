package com.axial.cosmetics.client;

import java.util.UUID;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Decorations are applied only to the overhead render state, never player/chat names. */
public final class NametagCosmetics {
    private static final Style TREE = Style.EMPTY
            .withFont(new StyleSpriteSource.Font(Identifier.of("axial_cosmetics", "nametags")))
            .withColor(0xFFFFFF).withBold(false).withItalic(false).withObfuscated(false)
            .withUnderline(false).withStrikethrough(false);
    private NametagCosmetics() {}

    public static Text decorate(Text name, UUID player) {
        return name != null && WardrobePreferences.accessoriesFor(player).contains(WardrobeAccessory.CHRISTMAS_TREE)
                ? append(name) : name;
    }

    static Text append(Text name) {
        return name.copy().append(Text.literal(" ")).append(Text.literal("\ue100").setStyle(TREE));
    }
}
