package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Native window gestures for the undecorated launcher; never handles game lifecycle.
 */
final class LauncherWindow extends MouseAdapter {
    private static final int EDGE = 7;
    private final JFrame frame;
    private final JComponent content;
    private Point press;
    private Rectangle original;
    private int resize;
    private boolean moving;
    private Rectangle pendingBounds;
    private final Timer resizePulse = new Timer(16, event -> applyPendingBounds());

    private LauncherWindow(JFrame frame, JComponent content) {
        this.frame = frame;
        this.content = content;
        resizePulse.setCoalesce(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                resizePulse.stop();
                pendingBounds = null;
            }
        });
    }

    static void install(JFrame frame, JComponent content) {
        var gestures = new LauncherWindow(frame, content);
        gestures.register(content);
        frame.getRootPane().registerKeyboardAction(e -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)),
                KeyStroke.getKeyStroke(KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        frame.getRootPane().registerKeyboardAction(e -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)),
                KeyStroke.getKeyStroke(KeyEvent.VK_W, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    static void toggleMaximise(JFrame frame) {
        if ((frame.getExtendedState() & Frame.MAXIMIZED_BOTH) != 0) frame.setExtendedState(Frame.NORMAL);
        else if (Toolkit.getDefaultToolkit().isFrameStateSupported(Frame.MAXIMIZED_BOTH)) {
            Rectangle bounds = frame.getGraphicsConfiguration().getBounds();
            Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(frame.getGraphicsConfiguration());
            frame.setMaximizedBounds(new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                    bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom));
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        }
    }

    private void register(Component component) {
        // Let buttons keep their own hover/click behaviour instead of dragging the window.
        if (component instanceof AbstractButton) return;
        component.addMouseListener(this);
        component.addMouseMotionListener(this);
        if (component instanceof Container container) for (Component child : container.getComponents()) register(child);
    }

    private Point local(MouseEvent event) {
        return SwingUtilities.convertPoint(event.getComponent(), event.getPoint(), content);
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        int edge = maximised() ? 0 : edges(local(event), content.getSize());
        content.setCursor(Cursor.getPredefinedCursor(cursor(edge)));
    }

    @Override
    public void mouseExited(MouseEvent event) {
        if (press == null) content.setCursor(Cursor.getDefaultCursor());
    }

    @Override
    public void mousePressed(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) return;
        Point point = local(event);
        resize = maximised() ? 0 : edges(point, content.getSize());
        moving = resize == 0 && point.y < 86 && !maximised();
        if (resize == 0 && !moving) return;
        press = event.getLocationOnScreen();
        original = frame.getBounds();
    }

    @Override
    public void mouseDragged(MouseEvent event) {
        if (press == null) return;
        Point now = event.getLocationOnScreen();
        int dx = now.x - press.x, dy = now.y - press.y;
        pendingBounds = moving ? new Rectangle(original.x + dx, original.y + dy, original.width, original.height)
                : resized(original, resize, dx, dy, frame.getMinimumSize());
        if (!resizePulse.isRunning()) resizePulse.start();
    }

    @Override
    public void mouseReleased(MouseEvent event) {
        // Flush the final pointer position, so frame pacing never leaves the window behind.
        applyPendingBounds();
        resizePulse.stop();
        press = null;
        moving = false;
        resize = 0;
        content.setCursor(Cursor.getDefaultCursor());
    }

    @Override
    public void mouseClicked(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2 && local(event).y < 86)
            toggleMaximise(frame);
    }

    private void applyPendingBounds() {
        if (pendingBounds == null) return;
        Rectangle next = pendingBounds;
        pendingBounds = null;
        if (!frame.getBounds().equals(next)) {
            frame.setBounds(next);
            frame.validate();
        }
    }

    private boolean maximised() {
        return (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
    }

    // Bit flags keep opposite edges independent, including corner resizing.
    static int edges(Point point, Dimension size) {
        return (point.x < EDGE ? 1 : point.x >= size.width - EDGE ? 2 : 0)
                | (point.y < EDGE ? 4 : point.y >= size.height - EDGE ? 8 : 0);
    }

    static Rectangle resized(Rectangle start, int edges, int dx, int dy, Dimension minimum) {
        Rectangle result = new Rectangle(start);
        if ((edges & 1) != 0) {
            result.width = Math.max(minimum.width, start.width - dx);
            result.x = start.x + start.width - result.width;
        }
        if ((edges & 2) != 0) result.width = Math.max(minimum.width, start.width + dx);
        if ((edges & 4) != 0) {
            result.height = Math.max(minimum.height, start.height - dy);
            result.y = start.y + start.height - result.height;
        }
        if ((edges & 8) != 0) result.height = Math.max(minimum.height, start.height + dy);
        return result;
    }

    private static int cursor(int edge) {
        return switch (edge) {
            case 1 -> Cursor.W_RESIZE_CURSOR;
            case 2 -> Cursor.E_RESIZE_CURSOR;
            case 4 -> Cursor.N_RESIZE_CURSOR;
            case 8 -> Cursor.S_RESIZE_CURSOR;
            case 5 -> Cursor.NW_RESIZE_CURSOR;
            case 6 -> Cursor.NE_RESIZE_CURSOR;
            case 9 -> Cursor.SW_RESIZE_CURSOR;
            case 10 -> Cursor.SE_RESIZE_CURSOR;
            default -> Cursor.DEFAULT_CURSOR;
        };
    }
}
