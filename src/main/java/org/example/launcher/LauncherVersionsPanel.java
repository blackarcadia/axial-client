package org.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/** Artwork families browse independently of the exact release being prepared. */
final class LauncherVersionsPanel extends JPanel {
    private static final Color INK=new Color(244,241,250), MUTED=new Color(170,162,188), BRAND=new Color(192,139,255);
    private static final BufferedImage LEGACY=LauncherPanel.image("/launcher/versions/1.21.jpg");
    private static final BufferedImage MODERN=LauncherPanel.image("/launcher/versions/26.png");
    private final FamilyCard legacy=new FamilyCard("1.21",LEGACY,.59), modern=new FamilyCard("26",MODERN,.52);
    private final JPanel details=new JPanel(null) {
        @Override protected void paintComponent(Graphics graphics) {
            var g=(Graphics2D)graphics.create(); LauncherPanel.quality(g);
            g.setColor(new Color(20,15,31,235));g.fillRoundRect(0,0,getWidth(),getHeight(),24,24);
            g.setColor(new Color(77,59,100));g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,24,24);g.dispose();
        }
    };
    private final JLabel heading=label("Minecraft versions",24,true,INK), subtitle=label("Choose a Minecraft version to play.",12,false,MUTED);
    private final JLabel familyTitle=label("Minecraft 1.21",22,true,INK), releaseLabel=label("RELEASE",10,true,MUTED);
    private final JLabel current=label("",12,true,INK), hint=label("",11,false,MUTED);
    private final JComboBox<MinecraftVersion> releases=new JComboBox<>();
    private final JButton apply=new LauncherPanel.ActionButton("Select version",true);
    private MinecraftVersion selected=MinecraftVersion.V1_21_11, modernChoice=MinecraftVersion.V26_2, legacyChoice=MinecraftVersion.V1_21_11;
    private Consumer<MinecraftVersion> choose=version->{};
    private boolean modernFamily, syncing, allowed=true;

    LauncherVersionsPanel() {
        setName("versions-page");setLayout(null);setOpaque(false);
        add(heading);add(subtitle);add(legacy);add(modern);add(details);details.setOpaque(false);
        legacy.addActionListener(e->browse(false));modern.addActionListener(e->browse(true));
        releases.setName("version-release");releases.setFont(LauncherPanel.face(14,true));
        releases.setBackground(new Color(43,32,60));releases.setForeground(INK);
        releases.setBorder(BorderFactory.createLineBorder(new Color(83,64,109)));
        releases.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                var arrow=new JButton() {
                    @Override protected void paintComponent(Graphics graphics) {
                        var g=(Graphics2D)graphics.create();LauncherPanel.quality(g);
                        g.setColor(new Color(43,32,60));g.fillRect(0,0,getWidth(),getHeight());
                        g.setColor(isEnabled()?BRAND:MUTED);g.setStroke(new BasicStroke(1.5f));
                        int x=getWidth()/2,y=getHeight()/2;g.drawLine(x-4,y-2,x,y+2);g.drawLine(x,y+2,x+4,y-2);g.dispose();
                    }
                };
                arrow.setBorderPainted(false);arrow.setFocusable(false);return arrow;
            }
        });
        releases.getAccessibleContext().setAccessibleName("Minecraft release");
        releases.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                super.getListCellRendererComponent(list,value instanceof MinecraftVersion version?version.id():value,index,selected,focus);
                setBackground(selected?new Color(76,48,109):new Color(43,32,60));setForeground(INK);
                setFont(LauncherPanel.face(14,true));setBorder(BorderFactory.createEmptyBorder(6,10,6,10));return this;
            }
        });
        releases.addActionListener(e->{if(!syncing){if(modernFamily)modernChoice=(MinecraftVersion)releases.getSelectedItem();else legacyChoice=(MinecraftVersion)releases.getSelectedItem();refresh();}});
        apply.setFont(LauncherPanel.face(14,true));
        apply.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override protected void paintText(Graphics graphics,AbstractButton button,Rectangle bounds,String text) {
                if(button.isEnabled()) {super.paintText(graphics,button,bounds,text);return;}
                var g=(Graphics2D)graphics.create();LauncherPanel.quality(g);
                g.setColor(INK);
                javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(g,text,button.getDisplayedMnemonicIndex(),
                        bounds.x,bounds.y+g.getFontMetrics().getAscent());
                g.dispose();
            }
        });
        apply.setName("apply-version");apply.addActionListener(e->{if(allowed&&releases.getSelectedItem() instanceof MinecraftVersion version)choose.accept(version);});
        for(var child:new JComponent[]{familyTitle,releaseLabel,releases,current,hint,apply})details.add(child);
        browse(false);
    }

    void versions(MinecraftVersion version,Consumer<MinecraftVersion> callback) {choose=callback;selection(version);}
    void selection(MinecraftVersion version) {
        selected=version;if(version.legacyFamily())legacyChoice=version;else modernChoice=version;
        browse(!version.legacyFamily());
    }
    void selectionAllowed(boolean value) {allowed=value;refresh();}
    @Override public void setVisible(boolean value) {
        super.setVisible(value);
        if(!value&&legacy!=null) {legacy.resetMotion();modern.resetMotion();}
    }
    private void browse(boolean modernFamily) {
        this.modernFamily=modernFamily;syncing=true;
        try {
            releases.setModel(new DefaultComboBoxModel<>(modernFamily
                    ?new MinecraftVersion[]{MinecraftVersion.V26_1,MinecraftVersion.V26_2}
                    :new MinecraftVersion[]{MinecraftVersion.V1_21,MinecraftVersion.V1_21_11}));
            releases.setSelectedItem(modernFamily?modernChoice:legacyChoice);
        } finally {syncing=false;}
        refresh();
    }
    private void refresh() {
        familyTitle.setText("Minecraft "+(modernFamily?"26":"1.21"));
        current.setText("Selected: Minecraft "+selected.id());
        hint.setText(allowed?"Changes apply to your next launch.":"Finish preparation before switching.");
        releases.setEnabled(allowed);
        boolean same=releases.getSelectedItem()==selected;
        apply.setText(same?"Selected":"Use Minecraft "+((MinecraftVersion)releases.getSelectedItem()).id());
        apply.setEnabled(allowed&&!same);
        legacy.selected=!modernFamily;modern.selected=modernFamily;
        legacy.active=selected.legacyFamily();modern.active=!legacy.active;
        legacy.repaint();modern.repaint();
    }
    @Override public void doLayout() {
        int available=Math.min(1020,getWidth()-32), x=(getWidth()-available)/2;
        int y=76, height=Math.max(180,getHeight()-y-8), gap=20, detailWidth=Math.clamp(available/3,230,290);
        int cardWidth=Math.min(280,(available-detailWidth-gap*2)/2);
        x=(getWidth()-(cardWidth*2+detailWidth+gap*2))/2;
        heading.setBounds(x,4,available,32);subtitle.setBounds(x,40,available,18);
        modern.setBounds(x,y,cardWidth,height);legacy.setBounds(x+cardWidth+gap,y,cardWidth,height);
        details.setBounds(x+(cardWidth+gap)*2,y,detailWidth,height);
        familyTitle.setBounds(20,22,detailWidth-40,30);
        releaseLabel.setBounds(20,74,detailWidth-40,16);releases.setBounds(20,98,detailWidth-40,40);
        current.setBounds(20,151,detailWidth-40,20);hint.setBounds(20,174,detailWidth-40,18);
        hint.setVisible(height>=280);
        apply.setBounds(20,height-62,detailWidth-40,42);
    }
    private static JLabel label(String text,int size,boolean bold,Color color) {
        var label=new JLabel(text);label.setFont(LauncherPanel.face(size,bold));label.setForeground(color);return label;
    }

    final class FamilyCard extends JButton {
        private final String family;
        private final BufferedImage artwork;
        private final double focalX;
        private boolean selected,active;
        private double hover;
        private long lastFrame;
        private final Timer animation=new Timer(16,e->animate());
        FamilyCard(String family,BufferedImage artwork,double focalX) {
            super("Minecraft "+family);this.family=family;this.artwork=artwork;this.focalX=focalX;
            setName("version-family-"+family);getAccessibleContext().setAccessibleName("Minecraft "+family+" versions");
            setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getModel().addChangeListener(e->wake());
            addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){wake();}public void focusLost(FocusEvent e){wake();}});
        }
        private void wake(){if(isShowing()&&!animation.isRunning()){lastFrame=System.nanoTime();animation.start();}}
        private void resetMotion(){animation.stop();hover=0;getModel().setRollover(false);}
        private void animate() {
            long now=System.nanoTime();double target=getModel().isRollover()||isFocusOwner()?1:0;
            hover=LauncherMotion.approach(hover,target,Math.min(64,(now-lastFrame)/1_000_000.0),100);lastFrame=now;
            repaint();if(hover==target)animation.stop();
        }
        @Override public void removeNotify(){animation.stop();super.removeNotify();}
        @Override public void setVisible(boolean value){if(!value){animation.stop();hover=0;}super.setVisible(value);}
        @Override protected void paintComponent(Graphics graphics) {
            var g=(Graphics2D)graphics.create();LauncherPanel.quality(g);
            int w=getWidth(),imageHeight=Math.max(1,getHeight()-52);
            var shape=new RoundRectangle2D.Double(1,1,w-2,imageHeight-2,22,22);
            g.setClip(shape);g.setColor(new Color(36,25,50));g.fillRect(0,0,w,imageHeight);
            if(artwork!=null) {
                double scale=Math.max(w/(double)artwork.getWidth(),imageHeight/(double)artwork.getHeight())*(1+.045*hover);
                int iw=(int)Math.ceil(artwork.getWidth()*scale),ih=(int)Math.ceil(artwork.getHeight()*scale);
                int ix=(int)Math.round(Math.clamp(w/2.0-iw*focalX,w-iw,0));
                g.drawImage(artwork,ix,(imageHeight-ih)/2,iw,ih,null);
            }
            g.setPaint(new GradientPaint(0,imageHeight*.45f,new Color(6,4,12,0),0,imageHeight,new Color(6,4,12,205)));
            g.fillRect(0,0,w,imageHeight);g.setClip(null);
            g.setColor(selected?BRAND:LauncherMotion.blend(new Color(73,60,91),BRAND,hover));
            g.setStroke(new BasicStroke(selected||isFocusOwner()?2:1));g.draw(shape);
            g.setFont(LauncherPanel.face(12,true));g.setColor(INK);g.drawString("MINECRAFT",18,imageHeight-54);
            g.setFont(LauncherPanel.face(36,true));g.drawString(family,16,imageHeight-16);
            if(active) {
                g.setColor(new Color(27,16,40));g.fillRoundRect(12,12,90,28,12,12);
                g.setColor(INK);g.setFont(LauncherPanel.face(12,true));g.drawString("SELECTED",23,31);
            }
            g.setFont(LauncherPanel.face(16,true));g.setColor(INK);g.drawString("Minecraft "+family,2,imageHeight+29);
            g.setFont(LauncherPanel.face(16,false));g.setColor(selected?BRAND:MUTED);g.drawString("→",w-24,imageHeight+29);
            g.dispose();
        }
    }
}
