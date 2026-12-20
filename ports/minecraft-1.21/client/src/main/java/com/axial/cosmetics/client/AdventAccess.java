package com.axial.cosmetics.client;

import com.google.gson.JsonParser;

/** Live VPS calendar visibility; never restored from the editable disk cache. */
public final class AdventAccess {
    private static volatile boolean visible;
    private AdventAccess() {}
    public static boolean allowed(){return visible;}
    static void update(String json){
        try {var value=JsonParser.parseString(json).getAsJsonObject().get("adventVisible");visible=value!=null&&value.getAsBoolean();}
        catch(RuntimeException ex){visible=false;}
    }
}
