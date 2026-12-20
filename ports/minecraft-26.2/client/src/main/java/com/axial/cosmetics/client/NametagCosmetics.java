package com.axial.cosmetics.client;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Decorations are applied only to the overhead render state, never player/chat names. */
public final class NametagCosmetics {
    private static final Style ICON = Style.EMPTY
            .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("axial_cosmetics", "nametags")))
            .withColor(0xFFFFFF).withBold(false).withItalic(false).withObfuscated(false)
            .withUnderlined(false).withStrikethrough(false);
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

    public static Component decorate(Component name, UUID player) {
        if(name==null)return null;
        return WardrobePreferences.accessoriesFor(player).stream()
                .filter(item->glyph(item)!=null).findFirst().map(item->append(name,item)).orElse(name);
    }

    static Component append(Component name) {return append(name,WardrobeAccessory.CHRISTMAS_TREE);}
    static Component append(Component name,WardrobeAccessory accessory) {
        var glyph=glyph(accessory);
        return glyph==null?name:name.copy().append(Component.literal(" ")).append(Component.literal(glyph).setStyle(ICON));
    }
}
