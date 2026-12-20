package org.example.launcher;

import java.nio.file.Path;
import java.util.Arrays;

/** Separate game installations share launcher accounts, never their mods or saves. */
public enum MinecraftVersion {
    V1_21("1.21",21), V1_21_11("1.21.11",21), V26_1("26.1",25), V26_2("26.2",25);

    private final String id;
    private final int javaVersion;
    MinecraftVersion(String id,int javaVersion){this.id=id;this.javaVersion=javaVersion;}
    public boolean legacyFamily(){return this==V1_21||this==V1_21_11;}
    public String id(){return id;}
    public String profileId(){return "fabric-"+id;}
    public int javaVersion(){return javaVersion;}
    Path gameDirectory(){return gameDirectory(ClientPaths.appRoot());}
    Path gameDirectory(Path appRoot){return this==V1_21_11?appRoot.resolve("client"):appRoot.resolve("clients").resolve(id);}
    static MinecraftVersion profile(String profile){
        return Arrays.stream(values()).filter(version->version.profileId().equals(profile)).findFirst()
                .orElseThrow(()->new IllegalArgumentException("Unsupported Minecraft profile: "+profile));
    }
    @Override public String toString(){return "Minecraft "+id;}
}
