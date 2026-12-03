package org.example.launcher;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LauncherMotionTest {
    @Test
    void easingDoesNotDependOnFrameCount() {
        double single = LauncherMotion.approach(0, 1, 120, 100), subdivided = 0;
        for (int i = 0; i < 12; i++) subdivided = LauncherMotion.approach(subdivided, 1, 10, 100);
        assertEquals(single, subdivided, .000001);
    }

    @Test
    void reversingHoverMidTransitionRemainsContinuousAndNeverOvershoots() {
        double hover = LauncherMotion.approach(0, 1, 40, 75);
        double reverse = LauncherMotion.approach(hover, 0, 16, 75);
        assertTrue(reverse > 0 && reverse < hover);
        for (int i = 0; i < 100; i++) reverse = LauncherMotion.approach(reverse, 0, 16, 75);
        assertEquals(0, reverse);
        assertEquals(hover, LauncherMotion.approach(hover, 1, 0, 75));
    }
}
