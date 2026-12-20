package com.axial.cosmetics.client;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Brand casing and native font sizes; glyphs are never shrunk with a GUI matrix. */
final class UiTypography {
    private UiTypography() {}

    static String uppercase(String value) { return ClientMenuText.uppercase(value); }

    static int size(float scale) {
        int requested=Math.round(9*scale);
        if(requested<=7)return 7;
        if(requested<=8)return 8;
        if(requested<=9)return 9;
        if(requested<=11)return 11;
        if(requested<=12)return 12;
        return 16;
    }

    static Identifier font(float scale,boolean bold) {
        int size=size(scale);
        String path=size==9?(bold?"accounts_bold":"accounts"):"ui_"+size+(bold?"_bold":"");
        return Identifier.fromNamespaceAndPath("axial_cosmetics",path);
    }

    static Component text(String value,float scale,boolean bold) {
        var face=new FontDescription.Resource(font(scale,bold));
        return Component.literal(uppercase(value)).withStyle(style->style.withFont(face));
    }

    static int width(Font renderer,String value,float scale,boolean bold) {
        return renderer.width(text(value,scale,bold));
    }
}
