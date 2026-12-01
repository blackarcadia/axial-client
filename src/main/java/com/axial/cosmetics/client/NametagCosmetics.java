package com.axial.cosmetics.client;

import java.util.UUID;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Decorations are applied only to the overhead render state, never player/chat names. */
public final class NametagCosmetics {
    private static final Style ICON = Style.EMPTY
            .withFont(new StyleSpriteSource.Font(Identifier.of("axial_cosmetics", "nametags")))
            .withColor(0xFFFFFF).withBold(false).withItalic(false).withObfuscated(false)
            .withUnderline(false).withStrikethrough(false);
    private NametagCosmetics() {}

    static String glyph(WardrobeAccessory accessory) {
        return switch(accessory) {
            case CHRISTMAS_TREE -> "\ue100";
            case SNOWBALL -> "\ue101";
            case ARCADE -> "\ue102";
            case HEART -> "\ue103";
            case SHERIF -> "\ue104";
            default -> null;
        };
    }

    public static Text decorate(Text name, UUID player) {
        if(name==null)return null;
        return WardrobePreferences.accessoriesFor(player).stream()
                .filter(item->glyph(item)!=null).findFirst().map(item->append(name,item)).orElse(name);
    }

    static Text append(Text name) {return append(name,WardrobeAccessory.CHRISTMAS_TREE);}
    static Text append(Text name,WardrobeAccessory accessory) {
        var glyph=glyph(accessory);
        return glyph==null?name:name.copy().append(Text.literal(" ")).append(Text.literal(glyph).setStyle(ICON));
    }
}
