package org.example.launcher;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LauncherAdventPanelTest {
    static void layout(Container c){c.doLayout();for(var child:c.getComponents())if(child instanceof Container nested)layout(nested);}
    static void labelsFit(Container c){for(var child:c.getComponents()){if(child instanceof JLabel label&&label.getText()!=null&&label.getText().startsWith("Day "))assertTrue(label.getWidth()>=label.getPreferredSize().width,"Door date must be fully visible");if(child instanceof Container nested)labelsFit(nested);}}
    static Component named(Container c,String name){for(var child:c.getComponents()){if(name.equals(child.getName()))return child;if(child instanceof Container n){var result=named(n,name);if(result!=null)return result;}}return null;}
    @Test void calendarFitsMinimumAndNormalWindowsAndVpsHidingClosesIt()throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var calendar=new LauncherAdventPanel(new LauncherAdventService(),()->{throw new AssertionError("No authentication during layout");},()->{},()->{});
            try {
                var panel=new LauncherPanel(()->{},()->{});panel.adventVisible(true);panel.showAdvent(calendar);
                var state=LauncherAdventService.parseStatus(LauncherAdventServiceTest.status(LauncherAdventServiceTest.ID),java.util.UUID.fromString(LauncherAdventServiceTest.ID));calendar.display(state,"Player");
                for(var size:new Dimension[]{new Dimension(860,560),new Dimension(1120,720)}){
                    panel.setSize(size);layout(panel);assertTrue(calendar.isVisible());labelsFit(calendar);
                    var claim=(JButton)named(calendar,"advent-claim");assertFalse(claim.isEnabled());((JButton)named(calendar,"advent-day-2")).doClick(0);layout(panel);labelsFit(calendar);assertTrue(claim.isEnabled());
                    var origin=SwingUtilities.convertPoint(claim,0,0,calendar);assertTrue(origin.y>=0&&origin.y+claim.getHeight()<=calendar.getHeight());assertTrue(claim.getWidth()>100&&claim.getHeight()>=25);
                    for(int day=1;day<=12;day++){var door=named(calendar,"advent-day-"+day);assertTrue(door.getHeight()>60);assertTrue(door.getWidth()>70);}
                    var image=new BufferedImage(size.width,size.height,BufferedImage.TYPE_INT_RGB);var g=image.createGraphics();panel.printAll(g);g.dispose();var directory=Path.of("build/reports/launcher");Files.createDirectories(directory);ImageIO.write(image,"png",directory.resolve("advent-"+size.width+".png").toFile());
                    ((JButton)named(calendar,"advent-day-1")).doClick(0);
                }
                panel.adventVisible(false);assertFalse(calendar.isVisible());assertTrue(named(panel,"launch-dock").isVisible());assertNull(named(panel,"advent-tab"));
            }catch(java.io.IOException e){throw new RuntimeException(e);}finally{calendar.close();}
        });
    }
    @Test void accountChangesDiscardInFlightCalendarResponses()throws Exception {
        var entered=new CountDownLatch(1);var release=new CountDownLatch(1);var finished=new CountDownLatch(1);var holder=new LauncherAdventPanel[1];
        var service=new LauncherAdventService((uri,body,bearer)->{
            if(uri.getPath().endsWith("advent_status")){entered.countDown();try{release.await(5,TimeUnit.SECONDS);}catch(InterruptedException ex){Thread.currentThread().interrupt();}SwingUtilities.invokeLater(finished::countDown);return LauncherAdventServiceTest.status(LauncherAdventServiceTest.ID);}
            if(uri.getPath().endsWith("challenge"))return com.google.gson.JsonParser.parseString("{\"challenge\":\""+"a".repeat(40)+"\"}").getAsJsonObject();
            if(uri.getPath().endsWith("authenticate"))return com.google.gson.JsonParser.parseString("{\"token\":\""+"b".repeat(64)+"\"}").getAsJsonObject();return new com.google.gson.JsonObject();
        });
        SwingUtilities.invokeAndWait(()->{holder[0]=new LauncherAdventPanel(service,()->LauncherAdventServiceTest.LOGIN,()->{},()->{});holder[0].resume();});
        try {
            assertTrue(entered.await(5,TimeUnit.SECONDS));SwingUtilities.invokeAndWait(holder[0]::accountChanged);release.countDown();assertTrue(finished.await(5,TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(()->{});SwingUtilities.invokeAndWait(()->assertFalse(((JButton)named(holder[0],"advent-claim")).isEnabled()));
        }finally{release.countDown();SwingUtilities.invokeAndWait(holder[0]::close);}
    }
}
