package com.axial.cosmetics.client;

/** Pure presentation rules; this feature never creates another attack or swing packet. */
public final class DualWieldVisualPolicy {
    public static final String SKY_HOST="37.230.138.62";
    public static final int SKY_PORT=25603;
    private DualWieldVisualPolicy() {}
    static boolean isAxialSky(String host,int port){return SKY_HOST.equals(host)&&port==SKY_PORT;}
    static boolean weapon(String itemId){
        if(itemId==null)return false;
        String name=itemId.substring(itemId.lastIndexOf(':')+1);
        return name.endsWith("_sword")||name.endsWith("_axe")||name.endsWith("_spear")||name.equals("trident")||name.equals("mace");
    }
    static boolean mirror(boolean axialSky,boolean offHand,boolean mainHandSwing,boolean usingItem,String mainItem,String offItem){
        return axialSky&&offHand&&mainHandSwing&&!usingItem&&weapon(mainItem)&&weapon(offItem);
    }
}
