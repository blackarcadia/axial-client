package com.axial.cosmetics.client;

/** Seconds-based transitions shared by rendering and tests. */
final class AdventMotion {
    static final double REVEAL=1.55;
    static float ease(double t){float v=(float)Math.clamp(t,0,1);return 1-(1-v)*(1-v)*(1-v);}
    static float lid(double seconds){return ease((seconds-.65)/.85);}
    static float lidRise(float p){return -p*(2.35f-.5f*p);}
    static float lidDrift(float p){return .85f*p*p;}
    static float lidRotation(float p){return -1.5f*p;}
    static float lidOpacity(float p){return 1-ease((p-.82)/.18);}
    static float shake(double seconds){return seconds<.7?(float)(Math.sin(seconds*62)*Math.sin(Math.PI*seconds/.7)*3):0;}
    static boolean finished(double seconds){return seconds>=REVEAL+2.85;}
}
