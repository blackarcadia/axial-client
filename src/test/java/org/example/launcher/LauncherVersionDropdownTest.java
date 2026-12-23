package org.example.launcher;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboPopup;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class LauncherVersionDropdownTest {
    @Test void preparingKeepsTheFieldDarkAndReadableDespiteWhitePlatformDefaults() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Object previous = UIManager.get("ComboBox.disabledBackground");
            try {
                UIManager.put("ComboBox.disabledBackground",Color.WHITE);
                var panel = new LauncherPanel(() -> {},() -> {});
                panel.versions(MinecraftVersion.V26_1,version -> {});
                panel.showVersions();panel.setSize(1120,720);layout(panel);
                var releases = (JComboBox<?>)named(panel,"version-release");
                panel.state(new LauncherSession.State(LauncherSession.Phase.READY,"Ready",100));
                var ready = capture(releases);
                panel.state(new LauncherSession.State(LauncherSession.Phase.PREPARING,"Preparing",0));
                assertFalse(releases.isEnabled());
                var preparing = capture(releases);
                assertEquals(new Color(43,32,60).getRGB(),preparing.getRGB(releases.getWidth()-45,releases.getHeight()/2));
                assertEquals(ready.getRGB(releases.getWidth()-45,releases.getHeight()/2),preparing.getRGB(releases.getWidth()-45,releases.getHeight()/2));
                int white = 0;
                for (int y=1;y<preparing.getHeight()-1;y++)for(int x=1;x<preparing.getWidth()-1;x++) {
                    var pixel = new Color(preparing.getRGB(x,y));
                    if (pixel.getRed()>225 && pixel.getGreen()>225 && pixel.getBlue()>225)white++;
                }
                assertEquals(0,white,"Preparing must not introduce a white disabled field");
                var paintedValue = (Component)releases.getRenderer();
                // paintCurrentValue supplies its own disabled foreground, preserving legibility.
                capture(releases);
                assertEquals(new Color(170,162,188),paintedValue.getForeground());
                panel.state(new LauncherSession.State(LauncherSession.Phase.READY,"Ready",100));
                assertTrue(releases.isEnabled());
                Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);
                ImageIO.write(preparing,"png",directory.resolve("version-dropdown-preparing.png").toFile());
                panel.state(new LauncherSession.State(LauncherSession.Phase.PREPARING,"Preparing",0));
                ImageIO.write(capture(panel),"png",directory.resolve("versions-preparing.png").toFile());
            } catch (java.io.IOException e) { throw new RuntimeException(e); }
            finally { if(previous==null)UIManager.getDefaults().remove("ComboBox.disabledBackground");else UIManager.put("ComboBox.disabledBackground",previous); }
        });
    }
    @Test void popupRetainsNativeSelectionAndUsesTheDarkPalette() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var page=new LauncherVersionsPanel();
            page.versions(MinecraftVersion.V26_2,version -> {});
            var releases=(JComboBox<?>)named(page,"version-release");
            assertInstanceOf(LauncherVersionDropdownUI.class,releases.getUI());
            var popup=(BasicComboPopup)releases.getUI().getAccessibleChild(releases,0);
            var list=popup.getList();
            assertSame(releases.getModel(),list.getModel());
            assertEquals(38,list.getFixedCellHeight());
            assertEquals(new Color(43,32,60),popup.getBackground());
            assertEquals(new Color(43,32,60),list.getBackground());
            releases.setSelectedItem(MinecraftVersion.V26_1);
            assertEquals(MinecraftVersion.V26_1,releases.getSelectedItem());
            assertNotNull(releases.getActionMap().get("selectNext"));
            assertNotNull(releases.getActionMap().get("selectPrevious"));
            assertNotNull(releases.getActionMap().get("hidePopup"));
            assertEquals("Minecraft release",releases.getAccessibleContext().getAccessibleName());
            page.selectionAllowed(false);
            assertFalse(releases.isPopupVisible());assertFalse(releases.isEnabled());
            page.selectionAllowed(true);assertTrue(releases.isEnabled());
        });
    }
    @Test void popupFitsEveryFullRowWithoutScrollbarsForEitherVersionFamily() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                var page=new LauncherVersionsPanel();
                for (var version : new MinecraftVersion[]{MinecraftVersion.V26_2,MinecraftVersion.V1_21_11}) {
                    page.versions(version,ignored -> {});
                    var releases=(JComboBox<?>)named(page,"version-release");
                    releases.setMaximumRowCount(1); // The release menu must still show every option.
                    var popup=(BasicComboPopup)releases.getUI().getAccessibleChild(releases,0);
                    var list=popup.getList();
                    var measure=popup.getClass().getDeclaredMethod("getPopupHeightForRowCount",int.class);
                    measure.setAccessible(true);
                    int height=(int)measure.invoke(popup,1);
                    var scroller=(JScrollPane)popup.getComponent(0);
                    scroller.setPreferredSize(new Dimension(248,height));
                    popup.setSize(popup.getPreferredSize());layout(popup);
                    var last=list.getCellBounds(list.getModel().getSize()-1,list.getModel().getSize()-1);
                    assertNotNull(last);
                    assertTrue(scroller.getViewport().getExtentSize().height>=last.y+last.height,"Every version row must fit completely");
                    assertEquals(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,scroller.getVerticalScrollBarPolicy());
                    assertFalse(scroller.getVerticalScrollBar().isVisible());
                    assertTrue(scroller.getHorizontalScrollBar()==null || !scroller.getHorizontalScrollBar().isVisible());
                    assertEquals(0,scroller.getViewport().getViewPosition().y);
                    Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);
                    ImageIO.write(capture(popup),"png",directory.resolve("version-popup-"+version.id()+".png").toFile());
                }
            } catch (ReflectiveOperationException|java.io.IOException e) { throw new RuntimeException(e); }
        });
    }
    private static void layout(Container container) { container.doLayout();for(Component child:container.getComponents())if(child instanceof Container nested)layout(nested); }
    private static Component named(Container parent,String name) {
        for(Component child:parent.getComponents()) {
            if(name.equals(child.getName()))return child;
            if(child instanceof Container nested){var result=named(nested,name);if(result!=null)return result;}
        }
        return null;
    }
    private static BufferedImage capture(JComponent component) {
        var image=new BufferedImage(component.getWidth(),component.getHeight(),BufferedImage.TYPE_INT_RGB);
        var graphics=image.createGraphics();component.printAll(graphics);graphics.dispose();return image;
    }
}
