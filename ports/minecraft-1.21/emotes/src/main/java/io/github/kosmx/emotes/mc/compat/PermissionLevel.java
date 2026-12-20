package io.github.kosmx.emotes.mc.compat;

/** Vanilla command levels before Minecraft introduced the permission value objects. */
public enum PermissionLevel {
    ALL(0),MODERATORS(1),GAMEMASTERS(2),ADMINS(3),OWNERS(4);
    private final int level;
    PermissionLevel(int level){this.level=level;}
    public int level(){return level;}
}
