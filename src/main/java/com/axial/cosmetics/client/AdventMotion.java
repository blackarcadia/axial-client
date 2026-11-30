package com.axial.cosmetics.client;

/** Seconds-based transitions shared by rendering and tests. */
final class AdventMotion {
    static final double REVEAL=1.35;
    static float ease(double t){float v=(float)Math.clamp(t,0,1);return 1-(1-v)*(1-v)*(1-v);}
    static float lid(double seconds){return ease((seconds-.55)/.7);}
    static float shake(double seconds){return seconds<.7?(float)(Math.sin(seconds*62)*Math.sin(Math.PI*seconds/.7)*3):0;}
    static boolean finished(double seconds){return seconds>=REVEAL+2.85;}
}
