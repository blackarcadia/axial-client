package org.example.launcher;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class LauncherPanelTest {
    @Test
    void switchingOffChristmasRestoresTheOriginalAppearanceExactly() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                LauncherPanel panel = new LauncherPanel(() -> {}, () -> {});
                panel.state(new LauncherSession.State(LauncherSession.Phase.READY, "Ready to play", 100));
                panel.setSize(1120, 720); layout(panel);
                BufferedImage original = capture(panel);
                panel.christmas(true);
                BufferedImage festive = capture(panel);
                panel.christmas(false);
                BufferedImage restored = capture(panel);
                assertArrayEquals(original.getRGB(0,0,1120,720,null,0,1120), restored.getRGB(0,0,1120,720,null,0,1120));
                assertFalse(java.util.Arrays.equals(original.getRGB(0,0,1120,720,null,0,1120), festive.getRGB(0,0,1120,720,null,0,1120)));
                Path directory = Path.of("build/reports/launcher"); Files.createDirectories(directory);
                ImageIO.write(festive, "png", directory.resolve("christmas-preview.png").toFile());
            } catch (java.io.IOException error) { throw new RuntimeException(error); }
        });
    }

    @Test
    void versionSelectorUsesExactVersionsAndLocksDuringPreparation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LauncherPanel panel = new LauncherPanel(() -> {}, () -> {});
            var selected = new java.util.ArrayList<MinecraftVersion>();
            panel.versions(MinecraftVersion.V1_21_11, selected::add);
            JButton picker = (JButton) named(panel, "minecraft-version");
            panel.setSize(1120,720);layout(panel);picker.doClick();layout(panel);
            assertTrue(named(panel,"versions-page").isVisible());
            ((JButton)named(panel,"version-family-26")).doClick();
            JComboBox<?> releases = (JComboBox<?>)named(panel,"version-release");
            JButton apply = (JButton)named(panel,"apply-version");
            assertEquals(2,releases.getItemCount());
            assertEquals(MinecraftVersion.V26_1,releases.getItemAt(0));
            assertEquals(MinecraftVersion.V26_2,releases.getItemAt(1));
            releases.setSelectedItem(MinecraftVersion.V26_1);apply.doClick();
            releases.setSelectedItem(MinecraftVersion.V26_2);apply.doClick();
            assertEquals(java.util.List.of(MinecraftVersion.V26_1,MinecraftVersion.V26_2),selected);
            assertTrue(picker.getText().contains("26.2"));
            panel.state(new LauncherSession.State(LauncherSession.Phase.PREPARING,"Preparing",0));
            assertFalse(releases.isEnabled());assertFalse(apply.isEnabled());
            ((JButton)named(panel,"version-family-1.21")).doClick();
            assertEquals(2,releases.getItemCount());
            assertEquals(MinecraftVersion.V1_21,releases.getItemAt(0));
            assertEquals(MinecraftVersion.V1_21_11,releases.getItemAt(1));
            assertFalse(apply.isEnabled());
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY,"Ready",100));
            assertTrue(releases.isEnabled());assertTrue(apply.isEnabled());
            apply.doClick();assertEquals(MinecraftVersion.V1_21_11,selected.getLast());
            releases.setSelectedItem(MinecraftVersion.V1_21);apply.doClick();
            assertEquals(MinecraftVersion.V1_21,selected.getLast());
            ((JButton)named(panel,"version-family-26")).doClick();
            ((JButton)named(panel,"version-family-1.21")).doClick();
            assertEquals(MinecraftVersion.V1_21,releases.getSelectedItem());
            for (Dimension size : new Dimension[]{new Dimension(1120,720),new Dimension(860,560)}) {
                panel.setSize(size);layout(panel);
                var page=named(panel,"versions-page");var dock=named(panel,"launch-dock");
                assertTrue(page.getY()+page.getHeight()<=dock.getY());
                assertFalse(named(panel,"version-family-26").getBounds().intersects(named(panel,"version-family-1.21").getBounds()));
                try {
                    Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);
                    ImageIO.write(capture(panel),"png",directory.resolve("versions-"+size.width+".png").toFile());
                } catch(java.io.IOException error) {throw new RuntimeException(error);}
            }
            panel.showSettings(new JPanel());assertFalse(named(panel,"versions-page").isVisible());
            panel.showVersions();assertTrue(named(panel,"versions-page").isVisible());
            panel.showPlay();assertFalse(named(panel,"versions-page").isVisible());
        });
    }

    private static BufferedImage capture(JComponent component) {
        BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics(); component.printAll(graphics); graphics.dispose(); return image;
    }
    @Test
    void promotionCanChangeItsCopyAndDestinationWithoutChangingPlay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var links = new java.util.ArrayList<String>();
            LauncherPanel panel = new LauncherPanel(() -> fail("Promotion must not start Minecraft"), () -> {},
                    new LauncherPanel.WindowActions(() -> {}, () -> {}, () -> {}), links::add);
            LauncherPromotionCard card = (LauncherPromotionCard) named(panel, "cosmetics-feature");
            var content = LauncherPromotion.parse("""
                    {"title":"Winter arrivals", "button":"Shop winter", "link":"https://axialclient.com/store/?campaign=winter"}
                    """, LauncherPromotion.ENDPOINT);
            card.apply(new LauncherPromotion.Loaded(content, null));
            JButton button = (JButton) named(panel, "store-link");
            assertEquals("Shop winter", button.getText());
            button.doClick(0);
            assertEquals(java.util.List.of("https://axialclient.com/store/?campaign=winter"), links);
        });
    }

    @Test
    void playIsAvailableOnlyAfterPreparationAndLayoutFitsMinimumWindow() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LauncherPanel panel = new LauncherPanel(() -> {
            }, () -> {
            });
            assertFalse(panel.playEnabled());
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY, "Ready to play", 100));
            assertTrue(panel.playEnabled());
            panel.account("Player");
            for (Dimension size : new Dimension[]{new Dimension(1120, 720), new Dimension(860, 560), new Dimension(999, 639), new Dimension(1000, 640), new Dimension(1001, 641), new Dimension(1440, 900)}) {
                panel.setSize(size);
                layout(panel);
                Component feature = named(panel, "cosmetics-feature"), dock = named(panel, "launch-dock");
                assertFalse(feature.getBounds().intersects(dock.getBounds()), "Feature and launch dock must not overlap");
                Component description = named(panel, "cosmetics-description");
                assertTrue(description.getHeight() >= description.getPreferredSize().height, "Cosmetics description must fit without clipping");
                for (Component row : ((Container) description).getComponents()) {
                    if (row instanceof JLabel) {
                        assertTrue(row.getHeight() >= row.getPreferredSize().height, "Each text row must fit vertically");
                        assertTrue(row.getWidth() >= row.getPreferredSize().width, "Each text row must fit horizontally");
                    }
                }
                JButton play = findButton(panel);
                assertTrue(play.getWidth() >= 180);
                assertTrue(play.getHeight() >= 58);
                Point origin = SwingUtilities.convertPoint(play, 0, 0, panel);
                assertTrue(origin.x >= 0 && origin.y >= 0);
                assertTrue(origin.x + play.getWidth() <= panel.getWidth());
                assertTrue(origin.y + play.getHeight() <= panel.getHeight());
                BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                panel.printAll(graphics);
                graphics.dispose();
                try {
                    Path directory = Path.of("build/reports/launcher");
                    Files.createDirectories(directory);
                    ImageIO.write(image, "png", directory.resolve("preview-" + size.width + ".png").toFile());
                } catch (java.io.IOException error) {
                    throw new RuntimeException(error);
                }
            }
            panel.state(new LauncherSession.State(LauncherSession.Phase.LAUNCHING, "Starting Minecraft", 100));
            assertFalse(panel.playEnabled());
        });
    }

    @Test
    void customControlsLinksAndRetryCallTheirOwnActions() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int[] calls = new int[5];
            var links = new java.util.ArrayList<String>();
            LauncherPanel panel = new LauncherPanel(() -> calls[0]++, () -> calls[1]++,
                    new LauncherPanel.WindowActions(() -> calls[2]++, () -> calls[3]++, () -> calls[4]++), links::add);
            ((JButton) named(panel, "minimise")).doClick(0);
            ((JButton) named(panel, "maximise")).doClick(0);
            ((JButton) named(panel, "close")).doClick(0);
            ((JButton) named(panel, "store-link")).doClick(0);
            assertEquals(java.util.List.of("https://axialclient.com/store/"), links);
            assertArrayEquals(new int[]{0, 0, 1, 1, 1}, calls);
            findButton(panel).doClick(0);
            assertEquals(0, calls[0]);
            panel.state(new LauncherSession.State(LauncherSession.Phase.FAILED, "Try again", 0));
            findButton(panel).doClick(0);
            assertEquals(1, calls[1]);
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY, "Ready", 100));
            findButton(panel).doClick(0);
            assertEquals(1, calls[0]);
        });
    }

    @Test
    void resizingAcrossOldBreakpointsMovesLayoutContinuously() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LauncherPanel panel = new LauncherPanel(() -> {
            }, () -> {
            });
            panel.setSize(999, 639);
            layout(panel);
            Rectangle before = named(panel, "cosmetics-feature").getBounds();
            panel.setSize(1000, 640);
            layout(panel);
            Rectangle after = named(panel, "cosmetics-feature").getBounds();
            assertTrue(Math.abs(after.height - before.height) <= 1, "No height jump at the old compact breakpoint");
            assertTrue(Math.abs(after.y - before.y) <= 1);
        });
    }

    private static Component named(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (name.equals(child.getName())) return child;
            if (child instanceof Container container) {
                Component result = named(container, name);
                if (result != null) return result;
            }
        }
        return null;
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) if (child instanceof Container container) layout(container);
    }

    private static JButton findButton(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button && "play".equals(button.getName())) return button;
            if (child instanceof Container container) {
                JButton button = findButton(container);
                if (button != null) return button;
            }
        }
        return null;
    }
}
