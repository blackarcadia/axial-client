package com.axial.cosmetics.client;

/** Native boss-bar colours and divisions, shared by rendering and the settings preview. */
final class BossBarAppearance {
    private BossBarAppearance() {}
    static int color(String nativeColor){return switch(nativeColor){
        case "PINK" -> 0xFFEC00B8;case "BLUE" -> 0xFF00B5EC;case "RED" -> 0xFFEC3500;
        case "GREEN" -> 0xFF1DEC00;case "YELLOW" -> 0xFFECE300;case "PURPLE" -> 0xFF7B00EC;
        default -> 0xFFFFFFFF;
    };}
    static int divisions(String style){return switch(style){
        case "NOTCHED_6" -> 6;case "NOTCHED_10" -> 10;case "NOTCHED_12" -> 12;case "NOTCHED_20" -> 20;default -> 0;
    };}
    static int filledWidth(float progress,int width){return Float.isFinite(progress)?Math.clamp((int)Math.ceil(progress*width),0,width):0;}
}
