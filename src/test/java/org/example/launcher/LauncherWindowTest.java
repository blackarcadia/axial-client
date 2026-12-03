package org.example.launcher;

import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class LauncherWindowTest {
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
