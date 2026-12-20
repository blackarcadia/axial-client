package com.axial.cosmetics.client;

import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** Adds local waypoint drafts to coordinate triples without sending chat commands. */
public final class ChatWaypoints {
    private static final Identifier ACTION=Identifier.of("axial_cosmetics","chat_waypoint");
    private static final String NUMBER="([+-]?\\d{1,9}(?:\\.\\d+)?)";
    private static final String GAP="[ \t]+";
    private static final String START="(?<![\\w.,+-])",END="(?![\\w.+-]|,[0-9])";
    private static final Pattern COORDS=Pattern.compile(START+NUMBER+GAP+NUMBER+GAP+NUMBER+END);
    private static final Pattern BEFORE=Pattern.compile(START+NUMBER+GAP+"$");
    private static final Pattern AFTER=Pattern.compile("^"+GAP+NUMBER+END);
    private record Span(int start,int end,Style style) {}
    private record Match(int start,int end,BlockPos position) {}
    private ChatWaypoints() {}
    private static BlockPos position(String x,String y,String z) {
        try {
            double px=Double.parseDouble(x),py=Double.parseDouble(y),pz=Double.parseDouble(z);
            if(!Double.isFinite(px)||!Double.isFinite(py)||!Double.isFinite(pz)||Math.abs(px)>30_000_000||Math.abs(pz)>30_000_000||py< -2048||py>2048)return null;
            return BlockPos.ofFloored(px,py,pz);
        }catch(NumberFormatException e){return null;}
    }
    public static Text decorate(Text message) {
        var text=new StringBuilder();var spans=new ArrayList<Span>();
        message.visit((style,value)->{int start=text.length();text.append(value);spans.add(new Span(start,text.length(),style));return Optional.empty();},Style.EMPTY);
        var matcher=COORDS.matcher(text);var matches=new ArrayList<Match>();
        while(matcher.find()) {
            // A coordinate is a complete triplet, not three values taken from a longer numeric run.
            if(BEFORE.matcher(text).region(0,matcher.start()).find()
                    ||AFTER.matcher(text).region(matcher.end(),text.length()).find())continue;
            var pos=position(matcher.group(1),matcher.group(2),matcher.group(3));
            if(pos==null)continue;
            boolean linked=false;
            for(var span:spans)if(span.start<matcher.end()&&span.end>matcher.start()&&span.style.getClickEvent()!=null){linked=true;break;}
            if(!linked)matches.add(new Match(matcher.start(),matcher.end(),pos));
        }
        if(matches.isEmpty())return message;
        var result=Text.empty();
        for(var span:spans) {
            int offset=span.start;
            for(var match:matches) {
                int start=Math.max(span.start,match.start),end=Math.min(span.end,match.end);
                if(start>=end)continue;
                if(offset<start)result.append(Text.literal(text.substring(offset,start)).setStyle(span.style));
                var pos=match.position;
                var click=new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,"axialclient:waypoint:"+pos.getX()+","+pos.getY()+","+pos.getZ());
                var style=span.style.withClickEvent(click).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,Text.literal("Create waypoint at "+pos.getX()+", "+pos.getY()+", "+pos.getZ())));
                result.append(Text.literal(text.substring(start,end)).setStyle(style));offset=end;
            }
            if(offset<span.end)result.append(Text.literal(text.substring(offset,span.end)).setStyle(span.style));
        }
        return result;
    }
    public static BlockPos clickedPosition(Style style) {
        if(style==null)return null;
        var click=style.getClickEvent();String prefix="axialclient:waypoint:";
        if(click==null||click.getAction()!=ClickEvent.Action.SUGGEST_COMMAND||!click.getValue().startsWith(prefix))return null;
        var parts=click.getValue().substring(prefix.length()).split(",",-1);
        return parts.length==3?position(parts[0],parts[1],parts[2]):null;
    }
}
