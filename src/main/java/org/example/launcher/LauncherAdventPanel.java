package org.example.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.*;

/** Native launcher calendar; all verification and claims run off the Swing thread. */
final class LauncherAdventPanel extends JPanel implements AutoCloseable {
    private static final Color FIR=new Color(16,37,31),GOLD=new Color(228,191,114),CREAM=new Color(255,241,214),MUTED=new Color(190,191,169);
    private static final BufferedImage[] GIFTS={LauncherPanel.image("/assets/axial_cosmetics/textures/gui/advent/present_layers.png"),LauncherPanel.image("/assets/axial_cosmetics/textures/gui/advent/present_purple_layers.png"),LauncherPanel.image("/assets/axial_cosmetics/textures/gui/advent/present_yellow_layers.png")};
    private final LauncherAdventService service;
    private final Callable<AuthResult> authenticate;
    private final Runnable hidden;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{var t=new Thread(r,"axial-launcher-advent");t.setDaemon(true);return t;});
    private final javax.swing.Timer clock=new javax.swing.Timer(1000,e->tick());
    private final JButton[] doors=new JButton[12];
    private final JLabel account=label("Select your account on the Play tab",12,MUTED),count=label("0 / 12 claimed",13,GOLD),title=label("Day 1 · Dec 14",19,CREAM),reward=label("",16,CREAM),art=new JLabel(),timing=label("Doors unlock at midnight UTC",12,MUTED);
    private final JTextArea message=new JTextArea();
    private final JButton claim=LauncherPanel.browserAction("Claim reward","Claim selected Advent reward",this::claim),retry=LauncherPanel.browserAction("Refresh","Refresh calendar",this::refresh);
    private AuthResult login;private LauncherAdventService.Status status;
    private boolean busy,closed,active;private int selected=1;private long generation,receivedAt,lastRefresh;
    LauncherAdventPanel(LauncherAdventService service,Callable<AuthResult> authenticate,Runnable hidden,Runnable back){
        this.service=service;this.authenticate=authenticate;this.hidden=hidden;
        setName("launcher-advent");setBackground(FIR);setLayout(new BorderLayout(22,16));setBorder(new EmptyBorder(20,24,20,24));
        var header=new JPanel(new BorderLayout());header.setOpaque(false);
        var heading=column();heading.add(label("12 Days of Axial",30,CREAM));heading.add(Box.createVerticalStrut(6));heading.add(account);
        header.add(heading,BorderLayout.CENTER);var backButton=LauncherPanel.browserAction("Back to Play","Return to Play",back);backButton.setPreferredSize(new Dimension(130,38));header.add(backButton,BorderLayout.EAST);add(header,BorderLayout.NORTH);
        var grid=new JPanel(new GridLayout(3,4,10,10));grid.setOpaque(false);
        for(int day=1;day<=12;day++){
            final int value=day;var door=new JButton();door.setName("advent-day-"+day);door.setFont(LauncherPanel.face(12,true));door.setForeground(CREAM);door.setBackground(new Color(28,57,44));door.setFocusPainted(true);
            door.setIcon(new GiftIcon(day,48));door.setVerticalTextPosition(SwingConstants.BOTTOM);door.setHorizontalTextPosition(SwingConstants.CENTER);door.addActionListener(e->{selected=value;render();});doors[day-1]=door;grid.add(door);
        }
        add(grid,BorderLayout.CENTER);
        var detail=new JPanel(new BorderLayout(0,10));detail.setOpaque(false);detail.setPreferredSize(new Dimension(242,0));
        var detailHeader=column();title.setMaximumSize(new Dimension(242,30));detailHeader.add(count);detailHeader.add(Box.createVerticalStrut(8));detailHeader.add(title);detail.add(detailHeader,BorderLayout.NORTH);
        var rewardView=column();art.setAlignmentX(0);art.setPreferredSize(new Dimension(160,110));art.setMinimumSize(new Dimension(160,24));art.setMaximumSize(new Dimension(220,128));rewardView.add(art);rewardView.add(Box.createVerticalStrut(6));rewardView.add(reward);detail.add(rewardView,BorderLayout.CENTER);
        var actions=column();claim.setName("advent-claim");claim.setAlignmentX(0);claim.setMaximumSize(new Dimension(240,38));actions.add(claim);actions.add(Box.createVerticalStrut(8));retry.setAlignmentX(0);retry.setMaximumSize(new Dimension(240,32));actions.add(retry);actions.add(Box.createVerticalStrut(8));
        message.setOpaque(false);message.setEditable(false);message.setFocusable(false);message.setForeground(MUTED);message.setFont(LauncherPanel.face(12,false));message.setLineWrap(true);message.setWrapStyleWord(true);message.setAlignmentX(0);message.setPreferredSize(new Dimension(240,44));message.setMaximumSize(new Dimension(240,44));actions.add(message);detail.add(actions,BorderLayout.SOUTH);add(detail,BorderLayout.EAST);
        var footer=column();footer.add(timing);footer.add(Box.createVerticalStrut(6));footer.add(label("Earlier unclaimed doors stay available. Claims also appear in Minecraft.",12,MUTED));add(footer,BorderLayout.SOUTH);render();
    }
    void resume(){if(closed)return;active=true;clock.start();refresh();}
    void pause(){active=false;clock.stop();generation++;busy=false;}
    void accountChanged(){pause();login=null;status=null;account.setText("Select your account on the Play tab");message.setText("");render();}
    private void tick(){if(!active)return;updateTiming();if(!busy&&System.nanoTime()-lastRefresh>=60_000_000_000L)refresh();else if(!busy&&status!=null&&status.nextUnlock()>0&&serverNow()>=status.nextUnlock()&&System.nanoTime()-lastRefresh>=5_000_000_000L)refresh();}
    private long serverNow(){return status==null?0:status.serverTime()+(System.nanoTime()-receivedAt)/1_000_000_000L;}
    private void updateTiming(){
        if(status==null||status.nextUnlock()==0){timing.setText(status!=null&&status.available()==12?"All twelve doors are now unlocked":"Doors unlock at midnight UTC");return;}
        long left=Math.max(0,status.nextUnlock()-serverNow());timing.setText(String.format(java.util.Locale.ROOT,"Next door in %02d:%02d:%02d · Midnight UTC",left/3600,left/60%60,left%60));
    }
    private void refresh(){run(false);}
    private void claim(){if(status!=null&&status.claimable(selected))run(true);}
    private void run(boolean claiming){
        if(busy||closed||!active)return;busy=true;long revision=generation;int day=selected;lastRefresh=System.nanoTime();message.setText(claiming?"Claiming your reward…":"Loading your calendar…");render();
        AuthResult existing=login;
        worker.execute(()->{
            AuthResult verified=null;LauncherAdventService.Status loaded=null;String awarded=null;Exception failure=null;
            try {verified=existing==null?authenticate.call():existing;if(claiming)awarded=service.claim(verified,day);loaded=service.status(verified);}
            catch(Exception ex){failure=ex;}
            AuthResult resultLogin=verified;LauncherAdventService.Status result=loaded;String prize=awarded;Exception error=failure;
            SwingUtilities.invokeLater(()->{
                if(closed||!active||generation!=revision)return;busy=false;
                if(error!=null){message.setText(prize!=null?"Reward claimed. Refresh to update your doors.":error instanceof java.io.IOException?error.getMessage():"Could not verify your account. Select it again on the Play tab.");if(error instanceof LauncherAdventService.Failure f&&f.status==403){pause();hidden.run();}render();return;}
                login=resultLogin;status=result;receivedAt=System.nanoTime();account.setText("Claiming as "+login.playerName);message.setText(prize==null?"Choose a door to view its reward.":"Unlocked "+name(prize)+"! Available in your Minecraft wardrobe.");render();
            });
        });
    }
    void display(LauncherAdventService.Status value,String player){status=value;account.setText("Claiming as "+player);receivedAt=System.nanoTime();render();}
    private void render(){
        for(int day=1;day<=12;day++){
            boolean done=status!=null&&status.claimed().contains(day),locked=status==null||day>status.available();
            var button=doors[day-1];button.setText("DAY "+day+" · "+(done?"CLAIMED":locked?"LOCKED":"OPEN"));button.setEnabled(!busy);button.setBorder(BorderFactory.createLineBorder(selected==day?GOLD:new Color(57,80,63),selected==day?2:1));button.setToolTipText("December "+(day+13)+" · "+(done?"Already claimed":locked?"Not unlocked yet":"Select this door"));
        }
        title.setText("Day "+selected+" · Dec "+(selected+13));count.setText((status==null?0:status.claimed().size())+" / 12 claimed");
        String id=status==null?"":status.rewards().get(selected-1);reward.setText(id.isEmpty()?"Surprise reward":name(id));reward.setToolTipText(reward.getText());
        BufferedImage preview=id.isEmpty()?null:LauncherPanel.image("/assets/axial_cosmetics/textures/gui/"+id+"_preview.png");
        art.setIcon(preview==null?new GiftIcon(selected,105):new ImageIcon(preview.getScaledInstance(Math.max(1,(int)(Math.min(128.0/preview.getWidth(),128.0/preview.getHeight())*preview.getWidth())),Math.max(1,(int)(Math.min(128.0/preview.getWidth(),128.0/preview.getHeight())*preview.getHeight())),Image.SCALE_SMOOTH)));
        claim.setText(busy?"Please wait…":status!=null&&status.claimed().contains(selected)?"Already claimed":status!=null&&selected>status.available()?"Door locked":"Claim reward");claim.setEnabled(!busy&&status!=null&&status.claimable(selected));retry.setEnabled(!busy);updateTiming();repaint();
    }
    private static String name(String id){var words=id.split("_");return java.util.Arrays.stream(words).map(w->w.equals("ufo")?"UFO":w.isEmpty()?w:Character.toUpperCase(w.charAt(0))+w.substring(1)).collect(java.util.stream.Collectors.joining(" "));}
    private static JPanel column(){var panel=new JPanel();panel.setOpaque(false);panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));return panel;}
    private static JLabel label(String text,int size,Color color){var value=new JLabel(text);value.setFont(LauncherPanel.face(size,size>=16));value.setForeground(color);value.setAlignmentX(0);return value;}
    @Override public void close(){closed=true;pause();worker.shutdownNow();}
    private record GiftIcon(int day,int size) implements Icon {
        public int getIconWidth(){return size;}public int getIconHeight(){return size;}
        public void paintIcon(Component c,Graphics graphics,int x,int y){
            var image=GIFTS[day==12?2:day%3==0?1:0];if(image==null)return;
            var g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int width=(int)(size*.8),height=(int)(width*848.0/928),left=x+(size-width)/2,top=y+(size-height)/2;
            g.drawImage(image,left,top,left+width,top+height,0,0,928,848,null);
            g.drawImage(image,left,top-height/4,left+width,top+height-height/4,928,0,image.getWidth(),848,null);g.dispose();
        }
    }
}
