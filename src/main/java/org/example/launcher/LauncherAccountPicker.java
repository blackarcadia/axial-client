package org.example.launcher;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.plaf.basic.BasicMenuItemUI;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

/** The dock's player name opens a keyboard-accessible menu above the button. */
final class LauncherAccountPicker extends JButton {
    private static final Color INK=new Color(244,241,250), MUTED=new Color(158,153,174), BRAND=new Color(192,139,255);
    private LauncherAccounts.Snapshot accounts=new LauncherAccounts.Snapshot(List.of(),null);
    private Consumer<LauncherAccounts.Entry> choose=entry->{};
    private Runnable add=()->{};
    private final BiConsumer<String,Consumer<BufferedImage>> faces;
    private BufferedImage face;
    private long faceRequest;
    private final JPopupMenu popup=new JPopupMenu(){
        @Override protected void paintComponent(Graphics graphics){
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(20,16,29));g.fillRoundRect(0,0,getWidth(),getHeight(),20,20);g.dispose();
        }
    };

    LauncherAccountPicker() {
        this(LauncherSkinFaces::loadPlayer);
    }
    LauncherAccountPicker(BiConsumer<String,Consumer<BufferedImage>> faces) {
        super("No accounts");setName("account-switcher");
        this.faces=faces;
        setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        popup.setName("account-popup");popup.setOpaque(false);
        popup.setBorder(new EmptyBorder(11,11,11,11){
            @Override public void paintBorder(Component component,Graphics graphics,int x,int y,int width,int height){
                Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(68,52,87));g.drawRoundRect(x,y,width-1,height-1,20,20);g.dispose();
            }
        });
        popup.addPopupMenuListener(new PopupMenuListener(){
            public void popupMenuWillBecomeVisible(PopupMenuEvent e){repaint();}
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e){repaint();}
            public void popupMenuCanceled(PopupMenuEvent e){repaint();}
        });
        addActionListener(event->{
            if(popup.isVisible()){dismiss();return;}
            if(!isShowing())return;
            menu();Point offset=popupOffset();popup.show(this,offset.x,offset.y);
        });
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("UP"),"open-accounts");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("DOWN"),"open-accounts");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"),"open-accounts");
        getActionMap().put("open-accounts",new AbstractAction(){public void actionPerformed(java.awt.event.ActionEvent e){doClick(0);}});
        updateAccessibility();
    }
    void accounts(LauncherAccounts.Snapshot snapshot,Consumer<LauncherAccounts.Entry> choose,Runnable add){
        String previous=accounts.selected()==null?null:accounts.selected().uuid();
        dismiss();this.accounts=snapshot;this.choose=choose;this.add=add;
        String selected=snapshot.selected()==null?null:snapshot.selected().uuid();
        if(!java.util.Objects.equals(previous,selected)){
            face=null;faceRequest++;
            if(isDisplayable())requestFace();
        }
        setText(snapshot.selected()==null?"No accounts":snapshot.selected().name());updateAccessibility();repaint();
    }
    @Override public void addNotify(){super.addNotify();requestFace();}
    void requestFace(){
        if(accounts.selected()==null)return;
        long request=++faceRequest;
        faces.accept(accounts.selected().uuid(),loaded->SwingUtilities.invokeLater(()->{
            if(request==faceRequest){face=loaded;repaint();}
        }));
    }
    void dismiss(){popup.setVisible(false);}
    @Override public void removeNotify(){faceRequest++;dismiss();super.removeNotify();}
    @Override public void setEnabled(boolean enabled){super.setEnabled(enabled);if(!enabled&&popup!=null)dismiss();repaint();}
    private void updateAccessibility(){getAccessibleContext().setAccessibleName("Switch account. Playing as "+getText());setToolTipText("Switch account or add a Microsoft account");}

    JPopupMenu menu(){
        popup.removeAll();
        JLabel heading=new JLabel(accounts.entries().isEmpty()?"No accounts yet. Add one to play online.":"Choose an account");
        heading.setFont(LauncherPanel.face(12,false));heading.setForeground(MUTED);heading.setBorder(new EmptyBorder(5,8,12,8));popup.add(heading);
        // Direct menu items retain Swing's arrow-key navigation and Escape/outside-click dismissal.
        for(var entry:accounts.entries()){
            boolean active=entry.equals(accounts.selected());
            JMenuItem item=item((active?"✓  ":"    ")+entry.name()+(active?"   · Active":""));
            item.setName("account-"+entry.fileName());item.getAccessibleContext().setAccessibleName(entry.name()+(active?", active account":""));
            item.addActionListener(event->{dismiss();choose.accept(entry);});popup.add(item);
        }
        JSeparator separator=new JSeparator();separator.setForeground(new Color(64,51,78));separator.setBackground(new Color(20,16,29));popup.add(separator);
        JMenuItem addItem=item("+  Add Microsoft account");addItem.setForeground(BRAND);addItem.setName("add-microsoft-account");
        addItem.addActionListener(event->{dismiss();add.run();});popup.add(addItem);
        return popup;
    }
    Point popupOffset(){return new Point(0,-popup.getPreferredSize().height-10);}
    private static JMenuItem item(String text){
        JMenuItem item=new JMenuItem(text);item.setFont(LauncherPanel.face(13,true));item.setForeground(INK);item.setBackground(new Color(20,16,29));
        item.setPreferredSize(new Dimension(326,42));
        item.setUI(new BasicMenuItemUI(){@Override protected void installDefaults(){super.installDefaults();selectionBackground=new Color(63,40,87);selectionForeground=Color.WHITE;}});
        return item;
    }
    @Override protected void paintComponent(Graphics graphics){
        Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean hover=getModel().isRollover()||isFocusOwner()||popup.isVisible();
        g.setColor(hover?new Color(51,34,70):new Color(30,23,41));g.fillRoundRect(0,0,getWidth(),getHeight(),15,15);
        g.setColor(hover?BRAND:new Color(61,46,79));g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,15,15);
        int avatar=38,ay=(getHeight()-avatar)/2;
        g.setColor(new Color(114,67,163));g.fillRoundRect(10,ay,avatar,avatar,12,12);
        if(face!=null){
            Graphics2D head=(Graphics2D)g.create();
            head.clip(new java.awt.geom.RoundRectangle2D.Double(10,ay,avatar,avatar,12,12));
            head.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            head.drawImage(face,10,ay,avatar,avatar,null);head.dispose();
        }else{
            g.setFont(LauncherPanel.face(21,true));g.setColor(INK);
            String initial=accounts.selected()==null?"?":accounts.selected().name().substring(0,1).toUpperCase(java.util.Locale.ROOT);
            g.drawString(initial,10+(avatar-g.getFontMetrics().stringWidth(initial))/2,ay+27);
        }
        g.setFont(LauncherPanel.face(9,true));g.setColor(MUTED);g.drawString("PLAYING AS",59,25);
        g.setFont(LauncherPanel.face(15,true));g.setColor(isEnabled()?INK:MUTED);
        String name=getText();int available=Math.max(0,getWidth()-87);
        while(name.length()>1&&g.getFontMetrics().stringWidth(name)>available)name=name.substring(0,name.length()-2)+"…";
        g.drawString(name,59,46);
        int x=getWidth()-19,y=getHeight()/2;g.setStroke(new BasicStroke(1.8f));g.setColor(MUTED);
        g.drawLine(x-4,y+2,x,y-2);g.drawLine(x,y-2,x+4,y+2);g.dispose();
    }
}
