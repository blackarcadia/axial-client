package com.axial.cosmetics.client;

import org.axial.axialutils.client.AxialConfigManager;

import static com.axial.cosmetics.client.ModMenuUi.*;
import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** HUD previews reuse in-game rendering; scene illustrations are kept separate. */
final class ModFeaturePreviews {
    private ModFeaturePreviews() {}
    static void draw(String feature,GuiGraphicsExtractor c,Rect area) {
        switch(feature) {
            case "KEYSTROKES" -> {
                if(KeystrokesConfig.visibleMask()==0)line(c,area,"NO KEYS SELECTED",area.y()+24,MUTED);
                else KeystrokesHud.example(c,area.x()+(area.width()-KeystrokesConfig.width())/2,area.y()+Math.max(0,(area.height()-KeystrokesConfig.height())/2));
            }
            case "COOLDOWNS" -> {
                if(CooldownsConfig.combat())CombatCooldownHud.example(c,area.x()+(area.width()-CombatCooldownHud.SIZE)/2,area.y()+Math.max(0,(area.height()-CombatCooldownHud.SIZE)/2));
                else line(c,area,"COMBAT TIMER HIDDEN",area.y()+24,MUTED);
            }
            case "CROSSHAIR" -> CrosshairRenderer.render(c,area.x()+area.width()/2,area.y()+area.height()/2,CrosshairConfigManager.get(),1);
            case "ARMOR HUD" -> armor(c,area);
            case "MINIMAP" -> MinimapRenderer.renderSettingsPreview(c,Minecraft.getInstance(),area.x(),area.y(),area.width(),area.height());
            case "COMPASS" -> {
                var client=Minecraft.getInstance();
                int w=CompassHudRenderer.getWidth(client.getWindow().getGuiScaledWidth()),h=CompassHudRenderer.getHeight();
                hud(c,area,w,h,CompassConfig.getX(client.getWindow().getGuiScaledWidth(),w),
                        CompassConfig.getY(client.getWindow().getGuiScaledHeight(),h),()->CompassHudRenderer.renderPreview(c,client));
            }
            case "ITEM SCALER" -> {
                scaledItem(c,Items.DIAMOND_PICKAXE,area.x()+area.width()/3,area.y()+area.height()/2,ItemScalerConfig.mainHandScale());
                scaledItem(c,Items.SHIELD,area.x()+area.width()*2/3,area.y()+area.height()/2,ItemScalerConfig.offHandScale());sample(c,area);
            }
            case "TITLE OVERLAY" -> {
                float scale=AxialConfigManager.get().titleOverlayScale;
                c.pose().pushMatrix();
                boolean centered=AxialConfigManager.get().titleOverlayCentered;
                c.pose().translate(centered?area.x()+area.width()/2f:area.x()+8,area.y()+area.height()/2f);c.pose().scale(scale,scale);
                label(c,Minecraft.getInstance().font,"AXIAL CLIENT",centered?-42:0,-5,INK,1,100,true);c.pose().popMatrix();sample(c,area);
            }
            case "HUD" -> information(c,area);
            case "SATCHEL HELPER" -> nativeHud(c,area,"SATCHEL HELPER");
            case "CPS" -> nativeHud(c,area,"CPS");
            case "POTIONS HUD" -> {
                var client=Minecraft.getInstance();
                if(client.player==null){joinWorld(c,area);break;}
                if(client.player.getActiveEffects().isEmpty()){line(c,area,"No active effects",area.y()+20,MUTED);break;}
                var b=PotionsHudRenderer.bounds(client,false);
                hud(c,area,b.width(),b.height(),b.x(),b.y(),()->PotionsHudRenderer.renderPreview(c,client));
            }
            case "CHUNK BORDERS" -> {
                int color=ChromaColor.resolve(ChunkBordersConfig.color()),size=Math.min(area.width()-12,area.height()-30),left=area.x()+(area.width()-size)/2,top=area.y()+8;
                for(int i=0;i<=4;i++){int p=i*size/4;c.fill(left+p,top,left+p+1,top+size,color);c.fill(left,top+p,left+size,top+p+1,color);}
                sample(c,area);
            }
            default -> {}
        }
    }
    static void crosshairStyle(GuiGraphicsExtractor c,Rect area,int index) {
        CrosshairConfig config=new CrosshairConfig();CrosshairPresets.apply(config,CrosshairConfig.CrosshairStyle.values()[index]);
        CrosshairRenderer.render(c,area.x()+area.width()/2,area.y()+area.height()/2,config,1);
    }
    private static void armor(GuiGraphicsExtractor c,Rect area) {nativeHud(c,area,"ARMOR HUD");}
    private static void information(GuiGraphicsExtractor c,Rect area) {nativeHud(c,area,"HUD");}
    private static void joinWorld(GuiGraphicsExtractor c,Rect area) {line(c,area,"Join a world to preview",area.y()+20,MUTED);}
    private static void nativeHud(GuiGraphicsExtractor c,Rect area,String feature) {
        var client=Minecraft.getInstance();
        if(client.player==null){joinWorld(c,area);return;}
        var config=AxialConfigManager.get();
        switch(feature) {
            case "ARMOR HUD" -> hud(c,area,org.axial.axialutils.client.ArmorHudRenderer.getWidth(client),
                    org.axial.axialutils.client.ArmorHudRenderer.getHeight(client),config.armorHudX,config.armorHudY,
                    ()->org.axial.axialutils.client.ArmorHudRenderer.render(c,client.getDeltaTracker()));
            case "HUD" -> hud(c,area,org.axial.axialutils.client.AxialHudRenderer.getWidth(client),
                    org.axial.axialutils.client.AxialHudRenderer.getHeight(client),config.hudX,config.hudY,
                    ()->org.axial.axialutils.client.AxialHudRenderer.render(c,client.getDeltaTracker()));
            case "CPS" -> hud(c,area,org.axial.axialutils.client.CpsHudRenderer.getWidth(client),
                    org.axial.axialutils.client.CpsHudRenderer.getHeight(client),config.cpsHudX,config.cpsHudY,
                    ()->org.axial.axialutils.client.CpsHudRenderer.render(c,client.getDeltaTracker()));
            case "SATCHEL HELPER" -> hud(c,area,org.axial.axialutils.client.SatchelHudRenderer.getWidth(client),
                    org.axial.axialutils.client.SatchelHudRenderer.getHeight(client),config.satchelsHudX,config.satchelsHudY,
                    ()->org.axial.axialutils.client.SatchelHudRenderer.render(c,client.getDeltaTracker()));
            default -> { }
        }
    }
    private static void hud(GuiGraphicsExtractor c,Rect area,int width,int height,int originX,int originY,Runnable render) {
        if(width<=0||height<=0)return;
        c.pose().pushMatrix();
        try {
            float fit=Math.min(1,Math.min(area.width()/(float)width,area.height()/(float)height));
            c.pose().translate(area.x()+(area.width()-width*fit)/2,area.y()+(area.height()-height*fit)/2);
            c.pose().scale(fit,fit);
            c.pose().translate(-originX,-originY);
            render.run();
        } finally {c.pose().popMatrix();}
    }
    private static void scaledItem(GuiGraphicsExtractor c,Item item,int x,int y,float scale) {
        c.pose().pushMatrix();c.pose().translate(x,y);c.pose().scale(scale,scale);
        c.item(new ItemStack(item),-8,-8);c.pose().popMatrix();
    }
    private static void line(GuiGraphicsExtractor c,Rect area,String text,int y,int color) {
        label(c,Minecraft.getInstance().font,text==null?"":text,area.x()+4,y,color,.85f,area.width()-8,false);
    }
    private static void sample(GuiGraphicsExtractor c,Rect area){line(c,area,"EXAMPLE",area.bottom()-10,MUTED);}
}
