package com.axial.compat;

/** Fill and outline colors for the immediate world overlay renderer. */
public record DrawStyle(int outline, float width, int fill) {
    public static DrawStyle filledAndStroked(int outline,float width,int fill) { return new DrawStyle(outline,width,fill); }
}
