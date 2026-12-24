package com.axial.cosmetics.client;

enum WardrobeCategory {
    ALL("All cosmetics", "grid", "Search cosmetics..."),
    CAPES("Capes", "capes", "Search capes..."),
    AURAS("Auras", "auras", "Search auras..."),
    HEADWEAR("Headwear", "headwear", "Search headwear..."),
    OUTFITS("Bodywear", "bodywear", "Search bodywear..."),
    NAMETAGS("Nametags", "nametags", "Search nametags..."),
    PETS("Pets", "pets", "Search pets..."),
    EMOTES("Emotes", "emotes", "Search emotes..."),
    WINGS("Wings", "wings", "Search wings...");

    final String label, icon, search;
    WardrobeCategory(String label, String icon, String search) {
        this.label=label;this.icon=icon;this.search=search;
    }
    boolean includesAuras() {return this==ALL||this==AURAS;}
    boolean includesCapes() {return this==ALL||this==CAPES;}
}
