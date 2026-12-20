package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/** Rejoins the remembered server as a fresh login, without the old account's cookies. */
final class AccountServerSwitch {
    private AccountServerSwitch(){}
    static Screen serverList(){return new JoinMultiplayerScreen(new TitleScreen());}
    static AccountSwitchFlow capture(Minecraft client){
        if(client.isLocalServer())throw new IllegalStateException("Leave the singleplayer world before switching accounts.");
        var connection=client.getConnection();
        ServerData source=client.getCurrentServer();
        if(source==null&&connection!=null)source=connection.getServerData();
        if((connection!=null||client.level!=null)&&source==null)throw new IllegalStateException("The current server address is unavailable. Please reconnect from the server list.");
        ServerData target;
        if(source!=null){
            target=new ServerData(source.name,source.ip,source.type());target.copyFrom(source);
        }else target=null;
        return new AccountSwitchFlow(new AccountSwitchFlow.Host(){
            public Object account(){return client.getUser();}
            public Object connection(){return client.getConnection();}
            public boolean hasWorld(){return client.level!=null;}
            public void disconnect(){
                if(client.level!=null)client.level.disconnect(Component.literal("Switching accounts"));
                client.disconnect(new ProgressScreen(true),false,true);
            }
            public void reconnect(){
                ConnectScreen.startConnecting(serverList(),client,ServerAddress.parseString(target.ip),target,false,null);
            }
        },connection!=null||client.level!=null);
    }
}
