package com.axial.cosmetics.client;

/** Seconds-based transitions shared by rendering and tests. */
final class AdventMotion {
    // The supplied opening clip runs for 1.332 seconds; lift the lid immediately afterwards.
    static final double LID_POP=1.34;
    static final double REVEAL=LID_POP+.90;
    static float ease(double t){float v=(float)Math.clamp(t,0,1);return 1-(1-v)*(1-v)*(1-v);}
    static String dayLabel(int day){if(day<1||day>12)throw new IllegalArgumentException("Invalid calendar day");return "DAY "+day;}
    static float doorAppear(int day,double seconds){return ease((seconds-(day-1)*.018)/.30);}
    static float detail(double seconds){return ease(seconds/.22);}
    static float bob(double seconds,int day){return (float)Math.sin(seconds*1.8+day*.55)*1.2f;}
    static float lid(double seconds){return ease((seconds-LID_POP)/.85);}
    static float lidRise(float p){return -p*(2.35f-.5f*p);}
    static float lidDrift(float p){return .85f*p*p;}
    static float lidRotation(float p){return -1.5f*p;}
    static float lidOpacity(float p){return 1-ease((p-.82)/.18);}
    static float shake(double seconds){return seconds<LID_POP?(float)(Math.sin(seconds*62)*Math.sin(Math.PI*seconds/LID_POP)*3):0;}
    static boolean finished(double seconds){return seconds>=REVEAL+2.85;}
}
