package com.axial.cosmetics.client;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;

/** Refresh the chosen saved account without changing the running session or startup account. */
final class AccountSkinAccess {
    static void change(AccountStore store,AccountStore.Entry entry,MinecraftSkinService.Skin skin,MinecraftSkinService.Variant variant) throws Exception {
        String token=token(store,entry);
        var service=new MinecraftSkinService();
        if(skin==null)service.reset(token,entry.uuid());else service.upload(token,entry.uuid(),skin,variant);
    }
    static MinecraftSkinService.Current current(AccountStore store,AccountStore.Entry entry)throws Exception{
        return new MinecraftSkinService().current(token(store,entry),entry.uuid());
    }
    private static String token(AccountStore store,AccountStore.Entry entry)throws Exception {
        final JavaAuthManager auth;
        final String token;
        try {
            auth=JavaAuthManager.fromJson(MinecraftAuth.createHttpClient("AxialLauncher/1.0"),JsonParser.parseString(Files.readString(store.file(entry.fileName()))).getAsJsonObject());
            auth.getChangeListeners().add(()->{
                try {AccountStore.write(store.file(entry.fileName()),JavaAuthManager.toJson(auth).toString());}
                catch(java.io.IOException ex){throw new java.io.UncheckedIOException(ex);}
            });
            token=auth.getMinecraftToken().getUpToDate().getToken();
            if(!entry.uuid().equals(auth.getMinecraftProfile().getUpToDate().getId()))throw new IllegalStateException();
            store.save(auth);
        }catch(Exception ex){throw new MinecraftSkinService.SkinError("Sign in to this Microsoft account again.");}
        return token;
    }
}
