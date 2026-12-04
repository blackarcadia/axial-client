package org.example.launcher;

import java.awt.Rectangle;

/**
 * Saves the Play view once, including when tabs are clicked during a size transition.
 */
final class LauncherViewState {
    private Rectangle playBounds;
    private int playState;
    private boolean website, returning;

    boolean enterWebsite(Rectangle bounds, int extendedState) {
        if (website) return false;
        if (!returning) {
            playBounds = new Rectangle(bounds);
            playState = extendedState;
        }
        returning = false;
        website = true;
        return true;
    }

    boolean leaveWebsite() {
        if (!website) return false;
        website = false;
        returning = true;
        return true;
    }

    void restored() {
        returning = false;
    }

    boolean website() {
        return website;
    }

    Rectangle playBounds() {
        return playBounds == null ? null : new Rectangle(playBounds);
    }

    int playState() {
        return playState;
    }
}
