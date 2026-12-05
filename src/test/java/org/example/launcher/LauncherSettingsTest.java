package org.example.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class LauncherSettingsTest {
    @TempDir Path root;

    @Test void preparationSettingsWorkWithoutOptionalManagementModule() throws Exception {
        String classpath=String.join(java.io.File.pathSeparator,
                Path.of(LauncherSettingsTest.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(),
                Path.of(LauncherSettings.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(),
                Path.of(com.google.gson.Gson.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString());
        Path output=root.resolve("limited-runtime.log");
        var process=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                "--limit-modules","java.base,java.management", "-cp",classpath,
                LimitedRuntimeProbe.class.getName()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        boolean finished=process.waitFor(20,java.util.concurrent.TimeUnit.SECONDS);
        if(!finished)process.destroyForcibly();
        assertTrue(finished,"Limited-runtime settings probe timed out");
        assertEquals(0,process.exitValue(),Files.readString(output));
    }

    public static class LimitedRuntimeProbe {
        public static void main(String[] args) {
            if(ModuleLayer.boot().findModule("jdk.management").isPresent())throw new AssertionError("Probe must omit jdk.management");
            var request=LaunchRequest.builder().versionId("fixture").gameDir(Path.of(".")).build();
            if(request.settings().maximumMb()!=4096)throw new AssertionError("Expected safe default RAM");
            if(LauncherSettings.memoryLimitMb()!=6144)throw new AssertionError("Expected fallback memory limit");
        }
    }

    @Test void settingsPersistAndProduceSingleMemoryAndResolutionArguments() throws Exception {
        LauncherSettings store=new LauncherSettings(root.resolve("launcher-settings.json"));
        var value=new LauncherSettings.Value(1024,2048,1920,1080,Map.of("advent.music",0,"menu_music",35));
        store.save(value);
        var saved=store.load();assertEquals(1920,saved.width());assertEquals(1080,saved.height());
        assertEquals(0,saved.sounds().get("advent.music"));assertEquals(100,saved.sounds().get("advent.reveal"));
        var jvm=LauncherSettings.jvmArguments(saved);
        assertTrue(jvm.contains("-Xms1024M"));assertTrue(jvm.contains("-Xmx2048M"));
        assertTrue(jvm.contains("-Daxial.sound.menu_music=0.35"));
        var game=LauncherSettings.resolutionArguments(List.of("--username","Player","--width","854","--height=480"),saved);
        assertEquals(List.of("--username","Player","--width","1920","--height","1080"),game);
        assertEquals(saved,LaunchRequest.builder().versionId("fixture").gameDir(root).settings(saved).build().settings());
    }

    @Test void invalidAndMissingSettingsHaveSafeDefaultsAndBoundedMemory() throws Exception {
        LauncherSettings store=new LauncherSettings(root.resolve("settings.json"));
        assertEquals(LauncherSettings.defaults(),store.load());
        Files.writeString(root.resolve("settings.json"),"not-json");
        assertEquals(LauncherSettings.defaults(),store.load());
        var bounded=LauncherSettings.normalize(new LauncherSettings.Value(999999,999999,-1,999999,Map.of("menu_music",-100)));
        assertEquals(LauncherSettings.memoryLimitMb(),bounded.maximumMb());
        assertTrue(bounded.initialMb()<=bounded.maximumMb());assertEquals(640,bounded.width());
        assertEquals(4320,bounded.height());assertEquals(0,bounded.sounds().get("menu_music"));
    }

    @Test void selectedSettingsOverrideVersionProfileAtActualLaunchBoundary() throws Exception {
        var profile=com.google.gson.JsonParser.parseString("""
            {"id":"fixture","type":"release","assetIndex":{"id":"fixture"},"libraries":[],
             "arguments":{"jvm":["-Xms512M","-Xmx1G"],
                          "game":["--width","854","--height","480"]}}
            """).getAsJsonObject();
        var request=LaunchRequest.builder().versionId("fixture").gameDir(root)
                .settings(new LauncherSettings.Value(1536,2048,1600,900,Map.of("advent.music",0))).build();
        var launcher=new MinecraftLauncher();
        for(String methodName:List.of("buildJvmArgs","buildGameArgs")) {
            var method=MinecraftLauncher.class.getDeclaredMethod(methodName,FileLayout.class,LaunchRequest.class,com.google.gson.JsonObject.class,Map.class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked") var args=(List<String>)method.invoke(launcher,new FileLayout(root),request,profile,Map.of());
            if(methodName.equals("buildJvmArgs")) {
                assertEquals(List.of("-Xms1536M","-Xmx2048M"),args.stream().filter(s->s.startsWith("-Xm")).toList());
                assertTrue(args.contains("-Daxial.sound.advent.music=0.0"));
            } else assertEquals(List.of("--width","1600","--height","900"),args);
        }
    }

    @Test void allRegisteredCustomSoundEventsHaveLauncherControls() throws Exception {
        try(var stream=LauncherSettingsTest.class.getResourceAsStream("/assets/axial_cosmetics/sounds.json")) {
            var sounds=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream)).getAsJsonObject();
            assertEquals(sounds.keySet(),new HashSet<>(LauncherSettings.SOUNDS));
        }
    }

    @Test void settingsSlidersPersistAndTabDoesNotLaunchTheGame() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            LauncherSettings store=new LauncherSettings(root.resolve("ui/settings.json"));
            LauncherSettingsPanel settings=new LauncherSettingsPanel(store);
            try {
                LauncherPanel panel=new LauncherPanel(()->fail("Changing tabs must not launch Minecraft"),()->{});
                panel.setSize(1120,720);panel.showSettings(settings);layout(panel);
                assertTrue(((JButton)named(panel,"settings-tab")).isSelected());
                assertFalse(named(panel,"launch-dock").isVisible());
                ((JSlider)named(settings,"maximum-ram")).setValue(2048);
                ((JSlider)named(settings,"initial-ram")).setValue(1536);
                ((JSpinner)named(settings,"window-width")).setValue(1600);
                ((JSpinner)named(settings,"window-height")).setValue(900);
                ((JSlider)named(settings,"sound-advent.opening")).setValue(25);
                assertEquals(1536,settings.value().initialMb());assertEquals(25,settings.value().sounds().get("advent.opening"));
                BufferedImage image=new BufferedImage(1120,720,BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics=image.createGraphics();panel.printAll(graphics);graphics.dispose();
                Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);
                ImageIO.write(image,"png",directory.resolve("settings-preview.png").toFile());
                panel.setSize(860,600);layout(panel);
                image=new BufferedImage(860,600,BufferedImage.TYPE_INT_RGB);
                graphics=image.createGraphics();panel.printAll(graphics);graphics.dispose();
                ImageIO.write(image,"png",directory.resolve("settings-compact.png").toFile());
                assertEquals(0,settings.getHorizontalScrollBar().getMaximum()-settings.getHorizontalScrollBar().getVisibleAmount());
                settings.getVerticalScrollBar().setValue(settings.getVerticalScrollBar().getMaximum());layout(panel);
                image=new BufferedImage(860,600,BufferedImage.TYPE_INT_RGB);
                graphics=image.createGraphics();panel.printAll(graphics);graphics.dispose();
                ImageIO.write(image,"png",directory.resolve("settings-sounds.png").toFile());
                panel.showWebsite(new JPanel());assertFalse(settings.isVisible());
                panel.showPlay();assertTrue(named(panel,"launch-dock").isVisible());
            } catch(java.io.IOException error){throw new RuntimeException(error);} finally {settings.close();}
            assertEquals(1600,store.load().width());assertEquals(25,store.load().sounds().get("advent.opening"));
        });
    }
    private static Component named(Container parent,String name){for(Component child:parent.getComponents()){if(name.equals(child.getName()))return child;if(child instanceof Container container){Component found=named(container,name);if(found!=null)return found;}}return null;}
    private static void layout(Container parent){parent.doLayout();for(Component child:parent.getComponents())if(child instanceof Container container)layout(container);}
}
