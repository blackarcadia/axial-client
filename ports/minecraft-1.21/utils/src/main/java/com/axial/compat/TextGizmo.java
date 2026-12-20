package com.axial.compat;

public final class TextGizmo {
    private TextGizmo() {}
    public record Style(int color,float scale) {
        public static Style centered(int color){return new Style(color,1);}
        public Style scaled(float scale){return new Style(color,scale);}
    }
}
