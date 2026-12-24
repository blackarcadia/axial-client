package com.axial.cosmetics.client;

import net.minecraft.client.font.TextRenderer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

final class ModMenuUi {
    static final int INK = 0xFFF0F2F3, MUTED = 0xFFA0A7AE, LINE = 0xFF454C53;
    static final int BRAND = 0xFFC78DF5;
    static final int GREEN = 0xFF46D57D, RED = 0xFFF0646C;
    static final int PANEL = 0xD914171B, PANEL_BORDER = 0xFF646B73, SURFACE = 0xA61B1F24;
    static final int FIELD = 0xC4202429, DIVIDER = 0xFF353A40, FOCUS = 0xFF9099A3;
    static final int SELECTED = 0xFF343B43, SELECTED_LINE = 0xFFB0B8C0;
    static final int HOVER = 0xFF2B323A, HOVER_LINE = 0xFF7C858E;
    private static float opacity=1;
    private ModMenuUi() {}
    static float opacity(float value) { float previous=opacity;opacity=value;return previous; }
    static int tint(int color) { return (color&0xFFFFFF)|Math.round((color>>>24)*opacity)<<24; }
    static int mixColor(int a,int b,float t) {
        int red=Math.round(((a>>16)&255)*(1-t)+((b>>16)&255)*t);
        int green=Math.round(((a>>8)&255)*(1-t)+((b>>8)&255)*t);
        int blue=Math.round((a&255)*(1-t)+(b&255)*t);
        return 0xFF000000|(red<<16)|(green<<8)|blue;
    }
    static Text text(String value) { return UiTypography.text(value,1,false); }
    static void icon(DrawContext context, String name, int x, int y, int w, int h, int color) {
        if(name.equals("block_outliner")||name.equals("hit_vignette")||name.equals("emotes")) {
            // Fit the supplied artwork without stretching its 1312:1199 aspect ratio.
            int imageWidth=Math.min(w,Math.max(1,h*1312/1199));
            int imageHeight=Math.max(1,imageWidth*1199/1312);
            x+=(w-imageWidth)/2;y+=(h-imageHeight)/2;w=imageWidth;h=imageHeight;
            int ink=tint(color);
            context.setShaderColor(((ink>>>16)&255)/255f,((ink>>>8)&255)/255f,(ink&255)/255f,(ink>>>24)/255f);
            try { context.drawGuiTexture(Identifier.of("axial_cosmetics","mods/"+name),x,y,w,h); }
            finally { context.setShaderColor(1,1,1,1); }
            return;
        }
        if(name.equals("replay_mod")||name.equals("boss_bars")||name.equals("headwear")||name.equals("auras")||name.equals("bodywear")||name.equals("capes")||name.equals("nametags")||name.equals("pets")||name.equals("wings")||name.equals("equipped")) {
            // Keep the supplied artwork at its original 3:2 aspect ratio.
            int imageWidth=Math.min(w,Math.max(1,h*3/2));
            int imageHeight=Math.max(1,imageWidth*2/3);
            x+=(w-imageWidth)/2;y+=(h-imageHeight)/2;w=imageWidth;h=imageHeight;
        }
        if(name.equals("replay")) {
            context.getMatrices().push();
            try {
                context.getMatrices().translate(x,y,0);context.getMatrices().scale(w/24f,h/24f,1);
                int ink=tint(color);
                context.fill(3,4,21,6,ink);context.fill(3,18,21,20,ink);
                context.fill(3,4,5,20,ink);context.fill(19,4,21,20,ink);
                for(int side:new int[]{6,16})for(int row:new int[]{7,11,15})context.fill(side,row,side+2,row+2,ink);
                context.fill(10,8,12,16,ink);context.fill(12,10,14,14,ink);context.fill(14,11,16,13,ink);
            }finally{context.getMatrices().pop();}
            return;
        }
        if(name.equals("book")) {
            context.getMatrices().push();
            try {
                context.getMatrices().translate(x,y,0);context.getMatrices().scale(w/24f,h/24f,1);
                int ink=tint(color);
                context.fill(2,4,4,20,ink);context.fill(20,4,22,20,ink);
                context.fill(4,3,10,5,ink);context.fill(14,3,20,5,ink);
                context.fill(10,4,14,6,ink);context.fill(11,5,13,22,ink);
                context.fill(4,18,10,20,ink);context.fill(14,18,20,20,ink);
                context.fill(10,19,14,21,ink);
            } finally {context.getMatrices().pop();}
            return;
        }
        context.drawGuiTexture( Identifier.of("axial_cosmetics", "mods/"+name), x, y, w, h, tint(color));
    }
    static void rounded(DrawContext context, int x, int y, int w, int h, int color) {
        context.drawGuiTexture( Identifier.of("axial_cosmetics", "accounts/rounded"), x, y, w, h, tint(color));
    }
    static void circle(DrawContext context, int x, int y, int size, int color) {
        context.drawGuiTexture( Identifier.of("axial_cosmetics", "accounts/circle"), x, y, size, size, tint(color));
    }
    static void toggle(DrawContext context, int x, int y, int width, int height, int knobSize, float progress, int knobColor) {
        rounded(context,x,y,width,height,mixColor(RED,GREEN,progress));
        context.getMatrices().push();
        try {
            context.getMatrices().translate(1+(width-knobSize-2)*progress,0,0);
            circle(context,x,y+(height-knobSize)/2,knobSize,knobColor);
        } finally { context.getMatrices().pop(); }
    }
    static void frame(DrawContext context, ModMenuLayout.Rect r, int border, int fill) {
        rounded(context,r.x(),r.y(),r.width(),r.height(),fill);
        context.drawGuiTexture(Identifier.of("axial_cosmetics","accounts/outline"),
                r.x(),r.y(),r.width(),r.height(),tint(border));
    }
    static void label(DrawContext context, TextRenderer renderer, String value, int x, int y, int color, float scale, int maxWidth, boolean bold) {
        if (maxWidth <= 0 || opacity < .01f) return;
        Text text=UiTypography.text(value,scale,bold);
        String trimmed=renderer.trimToWidth(text,maxWidth).getString();
        context.drawText(renderer,UiTypography.text(trimmed,scale,bold),x,y,tint(color),false);
    }
}
