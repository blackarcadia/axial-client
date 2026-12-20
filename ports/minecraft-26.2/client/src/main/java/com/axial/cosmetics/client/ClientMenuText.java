package com.axial.cosmetics.client;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Display casing for client menus only; stored names, identifiers and input values are untouched. */
public final class ClientMenuText {
    private ClientMenuText(){}
    public static String uppercase(String value){return value.toUpperCase(Locale.ROOT);}
    public static MutableComponent literal(String value){return Component.literal(uppercase(value));}
}
