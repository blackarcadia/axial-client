package com.axial.cosmetics.client;

import java.util.*;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChatWaypointsTest {
    private static List<Style> links(Text text) {
        var styles=new ArrayList<Style>();
        text.visit((style,value)->{if(ChatWaypoints.clickedPosition(style)!=null)styles.add(style);return Optional.empty();},Style.EMPTY);
        return styles;
    }
    @Test void onlyCompleteSpaceSeparatedCoordinateTripletsBecomeClickableWithoutAnUnderline() {
        for(String text:List.of("982 763 1230","Meet at (982 763 1230)","[982   763  1230]","982\t763\t1230")) {
            var result=ChatWaypoints.decorate(Text.literal(text));assertEquals(text,result.getString());
            assertEquals(new BlockPos(982,763,1230),ChatWaypoints.clickedPosition(links(result).getFirst()));
            assertTrue(links(result).stream().noneMatch(Style::isUnderlined));
        }
        assertEquals(new BlockPos(-2,64,3),ChatWaypoints.clickedPosition(links(ChatWaypoints.decorate(Text.literal("-1.2 64.9 +3.8"))).getFirst()));
    }
    @Test void coordinateTriplesCanSpanStyledComponentsWithoutChangingTheirAppearance() {
        var message=Text.literal("Meet at ").formatted(Formatting.GOLD)
                .append(Text.literal("-123").formatted(Formatting.RED)).append(Text.literal(" 70 ").formatted(Formatting.GREEN))
                .append(Text.literal("400").formatted(Formatting.BLUE)).append(Text.literal(" please"));
        var result=ChatWaypoints.decorate(message);assertEquals(message.getString(),result.getString());assertEquals(3,links(result).size());
        for(var link:links(result)){assertEquals(new BlockPos(-123,70,400),ChatWaypoints.clickedPosition(link));assertFalse(link.isUnderlined());}
        assertEquals(Formatting.RED.getColorValue().intValue(),links(result).getFirst().getColor().getRgb());
        assertEquals(Formatting.BLUE.getColorValue().intValue(),links(result).getLast().getColor().getRgb());
        assertNotNull(links(result).getFirst().getHoverEvent());
    }
    @Test void handlesMultipleLocationsIndependentlyWithoutMutatingTheOriginal() {
        var original=Text.literal("A: 1 64 2; B: -3 70 -4");var result=ChatWaypoints.decorate(original);
        assertEquals(List.of(new BlockPos(1,64,2),new BlockPos(-3,70,-4)),links(result).stream().map(ChatWaypoints::clickedPosition).toList());
        assertTrue(links(original).isEmpty());assertSame(result,ChatWaypoints.decorate(result));
    }
    @Test void rejectsOrdinaryNumbersCommaGroupsIncompleteCoordinatesAndLongerRuns() {
        for(String text:List.of("hi there","982","982 763","2026-11-29","12:34:56","1.2.3.4",
                "100 coins and 64 blocks and 20","1,234,567","982,763,1230","982, 763, 1230",
                "X:982 Y:763 Z:1230","982 763\n1230","982\n763 1230","1 2 3 4","1 2 3 4 5 6",
                "1,982 763 1230","982 763 1,230","30000001 64 0","0 2049 0","0 -2049 0","123456789012 64 0","abc982 763 1230","982 763 1230abc"))
            assertTrue(links(ChatWaypoints.decorate(Text.literal(text))).isEmpty(),text);
    }
    @Test void preservesExistingChatActionsIncludingLinksAcrossCoordinatePieces() {
        var style=Style.EMPTY.withClickEvent(new ClickEvent.SuggestCommand("/existing"));
        var whole=Text.literal("1 64 2").setStyle(style);assertSame(whole,ChatWaypoints.decorate(whole));
        var split=Text.literal("1").append(Text.literal(" 64").setStyle(style)).append(" 2");
        assertSame(split,ChatWaypoints.decorate(split));assertNull(ChatWaypoints.clickedPosition(style));assertNull(ChatWaypoints.clickedPosition(null));
    }
}
