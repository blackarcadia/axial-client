package org.example.launcher;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LauncherWebsiteTest {
    @Test
    void reducedEffectsPreservePageContentAndOnlyInstallOnceOnTheForum() throws Exception {
        var document = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        var html = document.createElement("html");
        html.setAttribute("id", "XF");
        document.appendChild(html);
        html.appendChild(document.createElement("head"));
        var body = document.createElement("body");
        body.setTextContent("Forum content");
        html.appendChild(body);
        LauncherWebsite.reduceForumEffects(document, "https://example.com/");
        assertEquals(0, document.getElementsByTagName("style").getLength());
        LauncherWebsite.reduceForumEffects(document, LauncherWebsite.HOME);
        LauncherWebsite.reduceForumEffects(document, LauncherWebsite.HOME);
        assertEquals(1, document.getElementsByTagName("style").getLength());
        assertEquals("Forum content", body.getTextContent());
        assertTrue(document.getElementsByTagName("style").item(0).getTextContent().contains("backdrop-filter: none"));
    }

    @Test
    void forumThemeOnlyAppliesToTheForumHost() {
        assertTrue(LauncherWebsite.forumAddress(LauncherWebsite.HOME));
        assertTrue(LauncherWebsite.forumAddress("https://www.axialprisons.com/login/"));
        assertFalse(LauncherWebsite.forumAddress("https://store.axialprisons.com/"));
        assertFalse(LauncherWebsite.forumAddress("https://axialprisons.com.example.com/"));
        assertFalse(LauncherWebsite.forumAddress("about:blank"));
        assertFalse(LauncherWebsite.forumAddress(null));
    }

    @Test
    void repeatedWebsiteClicksKeepOriginalPlayBounds() {
        LauncherViewState state = new LauncherViewState();
        Rectangle original = new Rectangle(120, 80, 1120, 720);
        assertTrue(state.enterWebsite(original, Frame.NORMAL));
        original.x = 999;
        assertFalse(state.enterWebsite(new Rectangle(0, 0, 1920, 1040), Frame.MAXIMIZED_BOTH));
        assertTrue(state.leaveWebsite());
        assertEquals(new Rectangle(120, 80, 1120, 720), state.playBounds());
        assertEquals(Frame.NORMAL, state.playState());
    }

    @Test
    void switchingBackDuringCollapsePreservesTheInitialWindow() {
        LauncherViewState state = new LauncherViewState();
        Rectangle original = new Rectangle(40, 70, 1000, 650);
        state.enterWebsite(original, Frame.NORMAL);
        state.leaveWebsite();
        state.enterWebsite(new Rectangle(20, 40, 1500, 850), Frame.NORMAL);
        state.leaveWebsite();
        assertEquals(original, state.playBounds());
        state.restored();
        Rectangle resized = new Rectangle(60, 90, 1200, 780);
        state.enterWebsite(resized, Frame.MAXIMIZED_BOTH);
        state.leaveWebsite();
        assertEquals(resized, state.playBounds());
        assertEquals(Frame.MAXIMIZED_BOTH, state.playState());
    }

    @Test
    void expansionAndRestorationReachExactBoundsOnSecondaryMonitor() {
        Rectangle original = new Rectangle(-1400, 80, 1120, 720), full = new Rectangle(-1920, 24, 1920, 1016);
        assertEquals(original, LauncherWindowTransition.interpolate(original, full, 0));
        assertEquals(full, LauncherWindowTransition.interpolate(original, full, 1));
        assertEquals(original, LauncherWindowTransition.interpolate(full, original, 1));
        Rectangle middle = LauncherWindowTransition.interpolate(original, full, .5);
        assertTrue(middle.width > original.width && middle.width < full.width);
        assertTrue(middle.x < original.x && middle.x > full.x);
    }

    @Test
    void browserNavigationOnlyAcceptsWebAddresses() {
        assertTrue(LauncherWebsite.webAddress(LauncherWebsite.HOME));
        assertTrue(LauncherWebsite.webAddress("https://axialprisons.com/forums/server-updates.11/"));
        for (String value : List.of("javascript:alert(1)", "file:///etc/passwd", "data:text/html,test", "https://", "https://user:pass@axialprisons.com/", "discord://invite/axial"))
            assertFalse(LauncherWebsite.webAddress(value), value);
    }

    @Test
    void websiteAndPlayTabsChangeViewWithoutLaunchingTheGame() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int[] launches = {0};
            LauncherPanel[] holder = new LauncherPanel[1];
            JPanel website = new JPanel();
            website.setName("website-fixture");
            holder[0] = new LauncherPanel(() -> launches[0]++, () -> {
            },
                    new LauncherPanel.WindowActions(() -> {
                    }, () -> {
                    }, () -> {
                    }), url -> fail("Website tab must stay inside launcher"),
                    () -> holder[0].showWebsite(website), () -> holder[0].showPlay());
            LauncherPanel panel = holder[0];
            panel.setSize(1440, 900);
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY, "Ready", 100));
            ((JButton) named(panel, "website-tab")).doClick(0);
            assertTrue(website.isVisible());
            assertFalse(named(panel, "launch-dock").isVisible());
            assertTrue(((JButton) named(panel, "website-tab")).isSelected());
            assertTrue(website.getBounds().getMaxY() <= panel.getHeight());
            ((JButton) named(panel, "play-tab")).doClick(0);
            assertFalse(website.isVisible());
            assertTrue(named(panel, "launch-dock").isVisible());
            assertTrue(panel.playEnabled());
            assertEquals(0, launches[0]);
            ((JButton) named(panel, "play")).doClick(0);
            assertEquals(1, launches[0]);
        });
    }

    private static Component named(Container container, String name) {
        for (Component child : container.getComponents()) {
            if (name.equals(child.getName())) return child;
            if (child instanceof Container nested) {
                Component found = named(nested, name);
                if (found != null) return found;
            }
        }
        return null;
    }
}
