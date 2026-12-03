package org.example.launcher;

import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class LauncherWindowTest {
    @Test
    void dragEventsAreCoalescedAndReleaseFlushesFinalBounds() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame();
            try {
                frame.setUndecorated(true);
                frame.setMinimumSize(new Dimension(860, 560));
                javax.swing.JPanel panel = new javax.swing.JPanel();
                panel.setPreferredSize(new Dimension(1120, 720));
                frame.setContentPane(panel);
                LauncherWindow.install(frame, panel);
                frame.pack();
                frame.setLocation(100, 100);
                long now = System.currentTimeMillis();
                panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_PRESSED, now, 0, 1118, 718, 1218, 818, 1, false, 1));
                for (int delta = 1; delta <= 100; delta++) {
                    panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_DRAGGED, now, java.awt.event.MouseEvent.BUTTON1_DOWN_MASK, 1118 + delta, 718 + delta, 1218 + delta, 818 + delta, 0, false, 0));
                }
                assertEquals(new Dimension(1120, 720), frame.getSize(), "Drag events queue only the latest bounds during this event turn");
                panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_RELEASED, now, 0, 1218, 818, 1318, 918, 1, false, 1));
                assertEquals(new Dimension(1220, 820), frame.getSize(), "Release must immediately reach the final pointer position");
            } finally {
                frame.dispose();
            }
        });
    }

    @Test
    void detectsResizeEdgesWithoutTurningHeaderIntoResizeArea() {
        Dimension window = new Dimension(1120, 720);
        assertEquals(5, LauncherWindow.edges(new Point(2, 2), window));
        assertEquals(10, LauncherWindow.edges(new Point(1118, 718), window));
        assertEquals(0, LauncherWindow.edges(new Point(100, 40), window));
    }

    @Test
    void resizingFromTopLeftPreservesOppositeCornerAndMinimumSize() {
        Rectangle initial = new Rectangle(100, 100, 1120, 720);
        Rectangle result = LauncherWindow.resized(initial, 5, 600, 600, new Dimension(860, 560));
        assertEquals(new Rectangle(360, 260, 860, 560), result);
        assertEquals(initial.x + initial.width, result.x + result.width);
        assertEquals(initial.y + initial.height, result.y + result.height);
    }

    @Test
    void resizingBottomRightLeavesWindowOriginAlone() {
        assertEquals(new Rectangle(100, 100, 1220, 820), LauncherWindow.resized(
                new Rectangle(100, 100, 1120, 720), 10, 100, 100, new Dimension(860, 560)));
    }
}
