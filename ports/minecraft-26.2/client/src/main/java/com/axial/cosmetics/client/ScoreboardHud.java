package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.InGameHudScoreboardInvoker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.axial.axialutils.client.AxialConfigManager;

/** Uses vanilla's measured sidebar so custom team prefixes and number formats fit. */
public final class ScoreboardHud {
    public record Bounds(int x,int y,int width,int height){
        public boolean contains(double mx,double my){return mx>=x&&mx<x+width&&my>=y&&my<y+height;}
    }
    private static Bounds bounds;
    private static Objective sample;
    private ScoreboardHud(){}
    public static boolean enabled(){return Boolean.TRUE.equals(AxialConfigManager.get().showScoreboard);}
    public static Bounds bounds(){return bounds;}
    public static void place(GuiGraphicsExtractor context,int left,int top,int right,int bottom){
        int width=right-left,height=bottom-top;
        int x=ScoreboardHudConfig.x(left,context.guiWidth(),width);
        int y=ScoreboardHudConfig.y(top,context.guiHeight(),height);
        bounds=new Bounds(x,y,width,height);
        context.pose().translate(x-left,y-top);
    }
    public static void renderPreview(GuiGraphicsExtractor context,Minecraft client){
        if(!enabled()){bounds=null;return;}
        Objective objective=null;
        if(client.level!=null){
            var scoreboard=client.level.getScoreboard();
            if(client.player!=null){
                var team=scoreboard.getPlayersTeam(client.player.getScoreboardName());
                var slot=team==null?null:team.getColor().map(net.minecraft.world.scores.TeamColor::displaySlot).orElse(null);
                if(slot!=null)objective=scoreboard.getDisplayObjective(slot);
            }
            if(objective==null)objective=scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        }
        if(objective==null)objective=sample();
        ((InGameHudScoreboardInvoker)client.gui.hud).axial$renderSidebar(context,objective);
    }
    private static Objective sample(){
        if(sample==null){
            var scoreboard=new Scoreboard();
            sample=scoreboard.addObjective("axial_hud_preview",ObjectiveCriteria.DUMMY,Component.literal("AxialPrisons").withStyle(ChatFormatting.LIGHT_PURPLE,ChatFormatting.BOLD),ObjectiveCriteria.RenderType.INTEGER,false,BlankFormat.INSTANCE);
            String[] lines={"Player: Your name","Rank: Prisoner","Balance: $10,000","Blocks: 1,234","play.axialprisons.com"};
            for(int i=0;i<lines.length;i++)scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(lines[i]),sample).set(lines.length-i);
        }
        return sample;
    }
}
