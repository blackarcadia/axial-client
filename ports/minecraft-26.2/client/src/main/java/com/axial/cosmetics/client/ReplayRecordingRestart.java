package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/** Restores an actionable start control when the previous recorder has been finalized. */
public final class ReplayRecordingRestart {
    private static volatile boolean requested;
    private ReplayRecordingRestart() {}
    public static boolean requested(){return requested;}
    public static void clear(){requested=false;}
    static boolean showStart(boolean enabled,boolean world,boolean playback,boolean active){return enabled&&world&&!playback&&!active;}
    public static boolean showStart() {
        var client=Minecraft.getInstance();boolean enabled=ReplayRecordingConfig.enabled(),world=client.level!=null;
        if(!enabled||!world)return showStart(enabled,world,false,false);
        try {
            boolean playback=NpcReplayBridge.playback()!=null;
            var recording=playback?null:NpcReplayBridge.recording();
            boolean active=recording!=null&&(!(recording.listener() instanceof ReplayRecorderStatus status)||!status.axial$isFinished());
            return showStart(enabled,world,playback,active);
        }catch(ReflectiveOperationException ex){return false;}
    }
    public static void open(Screen parent) {
        var client=Minecraft.getInstance();var server=client.getCurrentServer();boolean singleplayer=client.isLocalServer();
        client.gui.setScreen(new ConfirmScreen(accepted->{
            if(!accepted||!ReplayRecordingConfig.enabled()){client.gui.setScreen(parent);return;}
            requested=true;
            client.disconnectFromWorld(Component.literal("Starting a fresh replay recording"));
            if(!singleplayer&&server!=null)ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()),client,ServerAddress.parseString(server.ip),server,false,null);
            else client.gui.setScreen(new SelectWorldScreen(new TitleScreen()));
        },ClientMenuText.literal("Start recording"),ClientMenuText.literal(singleplayer?
                "Save and reopen this world to start a fresh replay.":"Reconnect to this server to start a fresh replay. Your current connection will close."),
                ClientMenuText.literal(singleplayer?"Save & choose world":"Reconnect & record"),ClientMenuText.literal("Back")));
    }
    /** A manual start overrides native auto-record choices for this one connection only. */
    public static boolean forceSetting(Object key) {
        if(!requested)return false;
        try {var type=Class.forName("com.replaymod.recording.Setting");for(String name:new String[]{"RECORD_SINGLEPLAYER","RECORD_SERVER","AUTO_START_RECORDING"})if(type.getField(name).get(null)==key)return true;return false;}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Replay recording settings API changed",ex);}
    }
}
