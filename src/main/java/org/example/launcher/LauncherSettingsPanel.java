package org.example.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

final class LauncherSettingsPanel extends JScrollPane implements AutoCloseable {
    private static final Color INK=new Color(244,241,250), MUTED=new Color(170,160,190), BRAND=new Color(192,139,255);
    private final LauncherSettings store;
    private volatile LauncherSettings.Value current;
    private final JSlider initial, maximum;
    private final JSpinner width, height;
    private final Map<String,JSlider> sounds=new LinkedHashMap<>();
    private final JLabel saved=label("Changes save automatically",11,MUTED);
    private final ScheduledExecutorService writer=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"axial-settings-save");t.setDaemon(true);return t;});
    private final javax.swing.Timer debounce=new javax.swing.Timer(300,e->persist());
    private boolean changing, closed;

    LauncherSettingsPanel(LauncherSettings store) { this(store, ClientPaths.clientRoot()); }

    LauncherSettingsPanel(LauncherSettings store, Path gameDirectory) {
        this.store=store; current=store.load(); setName("launcher-settings");
        setOpaque(false); getViewport().setOpaque(false); setBorder(null);
        getVerticalScrollBar().setUnitIncrement(24);
        getVerticalScrollBar().setPreferredSize(new Dimension(8,0));
        getVerticalScrollBar().setUI(new BasicScrollBarUI(){
            @Override protected void configureScrollBarColors(){thumbColor=new Color(89,65,116);trackColor=new Color(18,14,26);}
            @Override protected JButton createDecreaseButton(int orientation){return hiddenArrow();}
            @Override protected JButton createIncreaseButton(int orientation){return hiddenArrow();}
            private JButton hiddenArrow(){JButton button=new JButton();button.setPreferredSize(new Dimension(0,0));return button;}
        });
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        JPanel body=vertical(); body.setBorder(new EmptyBorder(15,18,24,18));
        body.add(label("Settings",30,INK)); body.add(Box.createVerticalStrut(6));
        body.add(label("Tune your next Minecraft launch. Your settings stay on this computer.",12,MUTED));
        body.add(Box.createVerticalStrut(18));
        initial=slider(512,LauncherSettings.memoryLimitMb(),current.initialMb(),"initial-ram");
        maximum=slider(2048,LauncherSettings.memoryLimitMb(),current.maximumMb(),"maximum-ram");
        initial.setSnapToTicks(true); initial.setMinorTickSpacing(256);
        maximum.setSnapToTicks(true); maximum.setMinorTickSpacing(256);
        JPanel memory=card("Memory","RAM allocated to Minecraft, in MB.");
        memory.add(sliderRow("Initial RAM",initial," MB")); memory.add(sliderRow("Maximum RAM",maximum," MB"));
        width=new JSpinner(new SpinnerNumberModel(current.width(),640,7680,16)); width.setName("window-width");
        height=new JSpinner(new SpinnerNumberModel(current.height(),480,4320,16)); height.setName("window-height");
        styleResolution(width); styleResolution(height);
        JPanel display=card("Display","Window size when Minecraft starts.");
        width.setToolTipText("Window width in pixels");height.setToolTipText("Window height in pixels");
        JPanel dimensions=new JPanel(new BorderLayout(8,0)); dimensions.setOpaque(false);dimensions.setAlignmentX(0);
        JPanel values=new JPanel(new GridLayout(1,2,24,0));values.setOpaque(false);values.add(width);values.add(height);
        dimensions.add(values,BorderLayout.CENTER);display.add(dimensions);
        display.add(Box.createVerticalStrut(12));
        JPanel presets=new JPanel(new GridLayout(1,4,5,0)); presets.setOpaque(false);presets.setAlignmentX(0);
        int[][] sizes={{1280,720},{1600,900},{1920,1080},{2560,1440}};
        for(int[] size:sizes) {
            JButton button=LauncherPanel.browserAction(size[1]+"p","Set "+size[0]+" × "+size[1],()->{changing=true;width.setValue(size[0]);height.setValue(size[1]);changing=false;changed();});
            presets.add(button);
        }
        display.add(presets); display.add(Box.createVerticalStrut(8));
        display.add(label("Width × height in pixels. Both are editable.",11,MUTED));
        body.add(pair(memory,display)); body.add(Box.createVerticalStrut(16));
        JPanel files=card("Game files","Open the folders used by this installation.");
        files.add(folder("Minecraft files",gameDirectory)); files.add(Box.createVerticalStrut(8));
        files.add(folder("Launcher files",ClientPaths.appRoot()));
        body.add(files); body.add(Box.createVerticalStrut(16));
        JPanel audio=card("Client sounds","Custom sound levels. Minecraft’s own volume controls still apply.");
        JPanel grid=new JPanel(new GridLayout(3,2,18,8)); grid.setOpaque(false);grid.setAlignmentX(0);
        for(int i=0;i<LauncherSettings.SOUNDS.size();i++) {
            String key=LauncherSettings.SOUNDS.get(i);
            JSlider slider=slider(0,100,current.sounds().get(key),"sound-"+key); sounds.put(key,slider);
            grid.add(sliderRow(LauncherSettings.SOUND_NAMES.get(i),slider,"%"));
            slider.addChangeListener(e->changed());
        }
        audio.add(grid); body.add(audio); body.add(Box.createVerticalStrut(12)); body.add(saved);
        getViewport().setView(body); debounce.setRepeats(false);
        initial.addChangeListener(e->{if(changing)return;changing=true;if(initial.getValue()>maximum.getValue())maximum.setValue(initial.getValue());changing=false;changed();});
        maximum.addChangeListener(e->{if(changing)return;changing=true;if(maximum.getValue()<initial.getValue())initial.setValue(maximum.getValue());changing=false;changed();});
        width.addChangeListener(e->changed()); height.addChangeListener(e->changed());
    }
    LauncherSettings.Value value(){return current;}
    private void changed() {
        if(changing || closed)return;
        var levels=new LinkedHashMap<String,Integer>(); sounds.forEach((key,slider)->levels.put(key,slider.getValue()));
        current=LauncherSettings.normalize(new LauncherSettings.Value(initial.getValue(),maximum.getValue(),(int)width.getValue(),(int)height.getValue(),levels));
        saved.setText("Saving…"); debounce.restart();
    }
    private void persist() {
        if(closed)return;
        LauncherSettings.Value snapshot=current;
        writer.execute(()->{
            try {store.save(snapshot);SwingUtilities.invokeLater(()->saved.setText("Saved · applies on your next game launch"));}
            catch(java.io.IOException error){SwingUtilities.invokeLater(()->saved.setText("Could not save settings. Check that your launcher folder is writable."));}
        });
    }
    @Override public void close() {
        if(closed)return;closed=true;
        debounce.stop();
        try {writer.submit(()->{try{store.save(current);}catch(java.io.IOException ignored){}}).get(2,TimeUnit.SECONDS);}
        catch(Exception ignored){} finally {writer.shutdown();}
    }
    private static JPanel vertical(){JPanel panel=new JPanel();panel.setOpaque(false);panel.setAlignmentX(0);panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));return panel;}
    private static JLabel label(String text,int size,Color color){JLabel label=new JLabel(text);label.putClientProperty("html.disable",true);label.setFont(LauncherPanel.face(size,size>=18));label.setForeground(color);label.setAlignmentX(0);return label;}
    private static JPanel card(String title,String detail){
        JPanel card=new JPanel(){@Override protected void paintComponent(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(new Color(18,14,26,245));g.fillRoundRect(0,0,getWidth(),getHeight(),22,22);g.setColor(new Color(65,48,84));g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,22,22);g.dispose();}};
        card.setOpaque(false);card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));card.setBorder(new EmptyBorder(18,18,18,18));card.setAlignmentX(0);
        card.add(label(title,20,INK));card.add(Box.createVerticalStrut(4));card.add(label(detail,11,MUTED));card.add(Box.createVerticalStrut(16));return card;
    }
    private static JPanel pair(JComponent left,JComponent right){JPanel row=new JPanel(new GridLayout(1,2,16,0));row.setOpaque(false);row.setAlignmentX(0);row.add(left);row.add(right);return row;}
    private JPanel folder(String title,Path path){
        JPanel row=new JPanel(new BorderLayout(12,4));row.setOpaque(false);row.setAlignmentX(0);row.add(label(title,12,INK),BorderLayout.NORTH);
        JTextField location=new JTextField(path.toAbsolutePath().toString());location.setEditable(false);style(location);row.add(location,BorderLayout.CENTER);
        row.add(LauncherPanel.browserAction("Open folder","Open "+title,()->{
            new Thread(()->{try{Files.createDirectories(path);Desktop.getDesktop().open(path.toFile());}catch(Exception error){SwingUtilities.invokeLater(()->saved.setText("Could not open folder: "+path));}},"axial-open-folder").start();
        }),BorderLayout.EAST);return row;
    }
    private static JPanel sliderRow(String title,JSlider slider,String unit){
        JPanel panel=vertical();JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);
        header.add(label(title,12,INK),BorderLayout.WEST);JLabel value=label(slider.getValue()+unit,12,BRAND);header.add(value,BorderLayout.EAST);
        panel.add(header);panel.add(slider);slider.addChangeListener(e->value.setText(slider.getValue()+unit));slider.getAccessibleContext().setAccessibleName(title);return panel;
    }
    private static void style(JComponent component){component.setFont(LauncherPanel.face(13,true));component.setBackground(new Color(34,27,45));component.setForeground(INK);}
    private static void styleResolution(JSpinner spinner){
        style(spinner);
        spinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65,48,84)),new EmptyBorder(4,8,4,4)));
        spinner.setUI(new BasicSpinnerUI(){
            @Override protected Component createNextButton(){
                JButton button=arrow(true);installNextButtonListeners(button);return button;
            }
            @Override protected Component createPreviousButton(){
                JButton button=arrow(false);installPreviousButtonListeners(button);return button;
            }
            private JButton arrow(boolean up){
                JButton button=new JButton(){
                    @Override protected void paintComponent(Graphics graphics){
                        Graphics2D g=(Graphics2D)graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(getModel().isPressed()?new Color(89,65,116):getModel().isRollover()?new Color(60,44,80):new Color(34,27,45));
                        g.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                        g.setColor(isEnabled()?INK:MUTED);g.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                        int x=getWidth()/2,y=getHeight()/2;
                        int direction=up?-1:1;
                        g.drawLine(x-3,y-direction,x,y+direction*2);g.drawLine(x,y+direction*2,x+3,y-direction);
                        g.dispose();
                    }
                };
                button.setName(up?"Spinner.nextButton":"Spinner.previousButton");
                button.getAccessibleContext().setAccessibleName(up?"Increase resolution":"Decrease resolution");
                button.setPreferredSize(new Dimension(26,16));button.setBorder(new EmptyBorder(0,0,0,0));
                button.setContentAreaFilled(false);button.setOpaque(false);button.setFocusable(false);button.setRolloverEnabled(true);
                return button;
            }
        });
        JFormattedTextField field=((JSpinner.DefaultEditor)spinner.getEditor()).getTextField();
        style(field);field.setBorder(new EmptyBorder(2,2,2,8));field.setCaretColor(INK);
    }
    private static JSlider slider(int min,int max,int value,String name){
        JSlider slider=new JSlider(min,max,value);slider.setName(name);slider.setOpaque(false);slider.setPreferredSize(new Dimension(200,34));
        slider.setUI(new BasicSliderUI(slider){
            // BasicSliderUI only repaints the old/new thumb bounds during a drag.
            // Include the entire halo so no pixels are left outside that region.
            @Override protected Dimension getThumbSize(){return new Dimension(24,24);}
            @Override public void paintFocus(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();
                g.setColor(BRAND);g.drawRoundRect(1,1,slider.getWidth()-3,slider.getHeight()-3,8,8);g.dispose();
            }
            @Override public void paintTrack(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int y=trackRect.y+trackRect.height/2;g.setColor(new Color(60,48,76));g.fillRoundRect(trackRect.x,y-3,trackRect.width,6,6,6);g.setColor(BRAND);g.fillRoundRect(trackRect.x,y-3,Math.max(0,xPositionForValue(slider.getValue())-trackRect.x),6,6,6);g.dispose();}
            @Override public void paintThumb(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int x=thumbRect.x+thumbRect.width/2,y=thumbRect.y+thumbRect.height/2;g.setColor(new Color(192,139,255,45));g.fillOval(x-11,y-11,22,22);g.setColor(BRAND);g.fillOval(x-7,y-7,14,14);g.setColor(Color.WHITE);g.fillOval(x-3,y-3,6,6);g.dispose();}
        });return slider;
    }
}
