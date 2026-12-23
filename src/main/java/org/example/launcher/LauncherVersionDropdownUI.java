package org.example.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;

/** Native combo-box behaviour with launcher-owned colours in every enabled state. */
final class LauncherVersionDropdownUI extends BasicComboBoxUI {
    private static final Color SURFACE = new Color(43,32,60), INK = new Color(244,241,250);
    private static final Color MUTED = new Color(170,162,188), BRAND = new Color(192,139,255);
    private final Timer motion = new Timer(16, e -> animate());
    private AnimatedPopup menu;
    private double hover, expanded;
    private boolean over;
    private long lastFrame;
    private final MouseAdapter mouse = new MouseAdapter() {
        @Override public void mouseEntered(MouseEvent e) { over = true; wake(); }
        @Override public void mouseExited(MouseEvent e) { over = false; wake(); }
    };
    private final FocusAdapter focus = new FocusAdapter() {
        @Override public void focusGained(FocusEvent e) { wake(); }
        @Override public void focusLost(FocusEvent e) { wake(); }
    };

    @Override protected void installDefaults() {
        super.installDefaults();
        comboBox.setOpaque(false);
        comboBox.setBorder(new EmptyBorder(1,2,1,2));
        motion.setCoalesce(true);
    }
    @Override protected void installListeners() {
        super.installListeners();
        comboBox.addMouseListener(mouse);
        comboBox.addFocusListener(focus);
    }
    @Override protected void uninstallListeners() {
        motion.stop();
        comboBox.removeMouseListener(mouse);
        comboBox.removeFocusListener(focus);
        super.uninstallListeners();
    }
    @Override public void uninstallUI(JComponent c) {
        motion.stop();
        super.uninstallUI(c);
        menu = null;
    }
    @Override protected ComboPopup createPopup() {
        menu = new AnimatedPopup();
        return menu;
    }
    @Override protected JButton createArrowButton() {
        var arrow = new JButton() {
            @Override protected void paintComponent(Graphics graphics) {
                var g = (Graphics2D)graphics.create();
                LauncherPanel.quality(g);
                g.setColor(comboBox.isEnabled() ? BRAND : MUTED);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.translate(getWidth()/2.0,getHeight()/2.0);
                g.rotate(Math.PI * expanded);
                var chevron = new Path2D.Double();
                chevron.moveTo(-4,-2);chevron.lineTo(0,2);chevron.lineTo(4,-2);
                g.draw(chevron);g.dispose();
            }
        };
        arrow.setOpaque(false);arrow.setContentAreaFilled(false);arrow.setBorderPainted(false);
        arrow.setFocusable(false);arrow.addMouseListener(mouse);
        return arrow;
    }
    @Override public void paint(Graphics graphics, JComponent component) {
        var g = (Graphics2D)graphics.create();
        LauncherPanel.quality(g);
        int width = component.getWidth(), height = component.getHeight();
        g.setColor(SURFACE);g.fillRoundRect(0,0,width,height,12,12);
        g.setColor(LauncherMotion.blend(new Color(83,64,109),BRAND,hover));
        g.drawRoundRect(0,0,width-1,height-1,12,12);g.dispose();
        super.paint(graphics,component);
    }
    @Override public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focus) {
        // BasicComboBoxUI otherwise uses the look-and-feel's white disabledBackground.
    }
    @Override public void paintCurrentValue(Graphics graphics, Rectangle bounds, boolean focus) {
        var value = comboBox.getRenderer().getListCellRendererComponent(listBox,
                comboBox.getSelectedItem(),-1,false,false);
        value.setFont(comboBox.getFont());
        value.setForeground(comboBox.isEnabled() ? INK : MUTED);
        value.setBackground(SURFACE);
        // Paint disabled text ourselves rather than inheriting a platform-specific embossed label.
        value.setEnabled(true);
        if (value instanceof JComponent child) child.setOpaque(false);
        currentValuePane.paintComponent(graphics,value,comboBox,bounds.x,bounds.y,bounds.width,bounds.height);
    }
    private void wake() {
        if (comboBox == null || !comboBox.isShowing()) return;
        if (!motion.isRunning()) { lastFrame = System.nanoTime();motion.start(); }
    }
    private void animate() {
        if (comboBox == null || !comboBox.isShowing()) { motion.stop();return; }
        long now = System.nanoTime();
        double elapsed = Math.min(64,(now-lastFrame)/1_000_000.0);lastFrame = now;
        boolean open = menu != null && menu.isVisible();
        double hoverTarget = comboBox.isEnabled() && (over || comboBox.hasFocus() || open) ? 1 : 0;
        hover = LauncherMotion.approach(hover,hoverTarget,elapsed,75);
        expanded = LauncherMotion.approach(expanded,open ? 1 : 0,elapsed,55);
        boolean moving = menu != null && menu.advance(now,elapsed);
        comboBox.repaint();
        if (!moving && hover == hoverTarget && expanded == (open ? 1 : 0)) motion.stop();
    }
    @Override public void setPopupVisible(JComboBox<?> box, boolean visible) {
        super.setPopupVisible(box,visible);
        wake();
    }

    private final class AnimatedPopup extends BasicComboPopup {
        private long opened;
        private double reveal = 1, selectionY;
        AnimatedPopup() {
            super(LauncherVersionDropdownUI.this.comboBox);
            setOpaque(true);setBackground(SURFACE);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(83,64,109)),new EmptyBorder(4,0,4,0)));
            scroller.setBorder(null);scroller.setBackground(SURFACE);scroller.getViewport().setBackground(SURFACE);
            scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
            scroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            list.setOpaque(false);list.setBackground(SURFACE);list.setForeground(INK);list.setFixedCellHeight(38);
            list.addListSelectionListener(e -> wake());
        }
        @Override protected int getPopupHeightForRowCount(int maximumRows) {
            // BasicComboPopup measures renderer labels, which are shorter than our fixed rows.
            // Size the viewport for every full row, independent of Swing's maximum-row limit.
            Insets listInsets = list.getInsets();
            int height = comboBox.getItemCount() * list.getFixedCellHeight() + listInsets.top + listInsets.bottom;
            for (var border : new javax.swing.border.Border[]{scroller.getBorder(),scroller.getViewportBorder()}) {
                if (border != null) {
                    Insets insets = border.getBorderInsets(scroller);
                    height += insets.top + insets.bottom;
                }
            }
            return Math.max(1,height);
        }
        @Override protected void paintComponent(Graphics graphics) {
            graphics.setColor(SURFACE);
            graphics.fillRect(0,0,getWidth(),getHeight());
        }
        @Override protected JList<Object> createList() {
            return new JList<>(LauncherVersionDropdownUI.this.comboBox.getModel()) {
                @Override protected void paintComponent(Graphics graphics) {
                    var g = (Graphics2D)graphics.create();LauncherPanel.quality(g);
                    g.setColor(SURFACE);g.fillRect(0,0,getWidth(),getHeight());
                    if (getSelectedIndex() >= 0) {
                        g.setColor(new Color(76,48,109));
                        g.fillRoundRect(4,(int)Math.round(selectionY)+3,Math.max(0,getWidth()-8),getFixedCellHeight()-6,10,10);
                    }
                    g.dispose();super.paintComponent(graphics);
                }
            };
        }
        @Override public void show() {
            opened = System.nanoTime();reveal = 0;
            selectionY = Math.max(0,comboBox.getSelectedIndex()) * 38.0;
            super.show();wake();
        }
        @Override public void hide() { super.hide();wake(); }
        @Override protected void paintChildren(Graphics graphics) {
            var g = (Graphics2D)graphics.create();
            g.setComposite(AlphaComposite.SrcOver.derive((float)reveal));
            g.translate(0,4*(1-reveal));
            super.paintChildren(g);g.dispose();
        }
        boolean advance(long now, double elapsed) {
            if (!isVisible()) return false;
            double fraction = LauncherMotion.fraction((now-opened)/160_000_000.0);
            reveal = 1-Math.pow(1-fraction,3);
            double target = Math.max(0,list.getSelectedIndex()) * (double)list.getFixedCellHeight();
            selectionY = LauncherMotion.approach(selectionY,target,elapsed,45);
            repaint();
            return reveal < 1 || selectionY != target;
        }
    }
}
