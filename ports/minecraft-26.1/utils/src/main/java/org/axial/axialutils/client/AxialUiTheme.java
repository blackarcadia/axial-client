/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

@Environment(value=EnvType.CLIENT)
public final class AxialUiTheme {
    private static final String BUTTON_CLICK_SOUND_RESOURCE = "/assets/axialutils/sounds/ui/button_pressed_confirm_fm.wav";
    private static final String MENU_OPEN_SOUND_RESOURCE = "/assets/axialutils/sounds/ui/menu_open.wav";
    private static volatile byte[] buttonClickSoundBytes;
    private static volatile byte[] menuOpenSoundBytes;
    public static final int PANEL_BG = -1341126632;
    public static final int PANEL_BORDER = -796176897;
    public static final int PANEL_TOP = -1335742486;
    public static final int BUTTON_BG = -1609233884;
    public static final int BUTTON_BG_HOVER = -1138749382;
    public static final int BUTTON_BORDER = -796105729;
    public static final int BUTTON_BORDER_HOVER = -1583361;
    public static final int TITLE_COLOR = -525313;
    public static final int SUBTITLE_COLOR = -3745550;
    public static final int TOGGLE_ON = -11216998;
    public static final int TOGGLE_OFF = -36224;
    public static final int ACTION_ACCENT = -4625409;
    public static final int MENU_BACKDROP = 436733705;
    public static final int GUIDE_LINE_COLOR = -16777216;

    private AxialUiTheme() {
    }

    public static void drawPanel(GuiGraphicsExtractor context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, -1341126632);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, -1335742486);
        context.fill(x + 2, y + 3, x + width - 2, y + 4, 0x1EFFFFFF);
        context.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 403180827);
        context.outline(x + 1, y + 1, width - 2, height - 2, 1550485174);
        context.outline(x, y, width, height, -796176897);
        AxialUiTheme.drawCorner(context, x, y, true, true, -796176897);
        AxialUiTheme.drawCorner(context, x + width - 1, y, false, true, -796176897);
        AxialUiTheme.drawCorner(context, x, y + height - 1, true, false, -796176897);
        AxialUiTheme.drawCorner(context, x + width - 1, y + height - 1, false, false, -796176897);
    }

    public static void drawMenuBackdrop(GuiGraphicsExtractor context, int width, int height) {
        context.fill(0, 0, width, height, 436733705);
    }

    public static void drawIconButton(GuiGraphicsExtractor context, int x, int y, int size, boolean hovered, boolean pressed, int accent) {
        AxialUiTheme.drawIconButton(context, x, y, size, size, hovered, pressed, accent);
    }

    public static void drawIconButton(GuiGraphicsExtractor context, int x, int y, int width, int height, boolean hovered, boolean pressed, int accent) {
        int background = AxialUiTheme.backgroundForAccent(accent, hovered, pressed);
        int border = AxialUiTheme.borderForAccent(accent, hovered, pressed);
        context.fill(x, y, x + width, y + height, background);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, hovered ? 0x33FFFFFF : 0x16FFFFFF);
        context.outline(x, y, width, height, border);
    }

    public static Component uiText(String value) {
        return Component.literal((String)value);
    }

    public static Component uiBoldText(String value) {
        return Component.literal((String)value).withStyle(ChatFormatting.BOLD);
    }

    public static void drawButton(GuiGraphicsExtractor context, Font textRenderer, int x, int y, int width, int height, String title, String subtitle, boolean hovered, boolean pressed, int accent) {
        int background = AxialUiTheme.backgroundForAccent(accent, hovered, pressed);
        int border = AxialUiTheme.borderForAccent(accent, hovered, pressed);
        int contentOffset = pressed ? 1 : 0;
        context.fill(x, y, x + width, y + height, background);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, hovered ? 0x33FFFFFF : 0x16FFFFFF);
        context.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, pressed ? 369626395 : 268963099);
        context.fill(x + 1, y + 2, x + 2, y + height - 2, AxialUiTheme.accentHighlight(accent, hovered, pressed));
        context.fill(x + width - 2, y + 2, x + width - 1, y + height - 2, 403180827);
        context.outline(x, y, width, height, border);
        AxialUiTheme.drawCorner(context, x, y, true, true, border);
        AxialUiTheme.drawCorner(context, x + width - 1, y, false, true, border);
        AxialUiTheme.drawCorner(context, x, y + height - 1, true, false, border);
        AxialUiTheme.drawCorner(context, x + width - 1, y + height - 1, false, false, border);
        String uppercaseTitle = title == null ? "" : title.toUpperCase(Locale.ROOT);
        int centerX = x + width / 2;
        int centerY = y + (height - 9) / 2;
        context.centeredText(textRenderer, AxialUiTheme.uiText(uppercaseTitle), centerX + contentOffset, centerY + contentOffset, -525313);
    }

    public static void playButtonClickSound() {
        AxialUiTheme.playSound(BUTTON_CLICK_SOUND_RESOURCE, "Axial-ButtonClickSound", -38.0f, true);
    }

    public static void playMenuOpenSound() {
        AxialUiTheme.playSound(MENU_OPEN_SOUND_RESOURCE, "Axial-MenuOpenSound", -18.0f, false);
    }

    private static void playSound(String resourcePath, String threadName, float desiredGain, boolean cacheButtonSound) {
        byte[] soundBytes = AxialUiTheme.loadSoundBytes(resourcePath, cacheButtonSound);
        if (soundBytes == null || soundBytes.length == 0) {
            return;
        }
        Thread playbackThread = new Thread(() -> AxialUiTheme.playSoundBytes(soundBytes, desiredGain), threadName);
        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static byte[] loadSoundBytes(String resourcePath, boolean cacheButtonSound) {
        byte[] cachedBytes;
        byte[] byArray = cachedBytes = cacheButtonSound ? buttonClickSoundBytes : menuOpenSoundBytes;
        if (cachedBytes != null) {
            return cachedBytes;
        }
        Class<AxialUiTheme> clazz = AxialUiTheme.class;
        synchronized (AxialUiTheme.class) {
            byte[] currentBytes;
            byte[] byArray2 = currentBytes = cacheButtonSound ? buttonClickSoundBytes : menuOpenSoundBytes;
            if (currentBytes != null) {
                // ** MonitorExit[clazz] (shouldn't be in output)
                return currentBytes;
            }
            try (InputStream inputStream = AxialUiTheme.class.getResourceAsStream(resourcePath);){
                if (inputStream == null) {
                    byte[] byArray3 = null;
                    // ** MonitorExit[clazz] (shouldn't be in output)
                    return byArray3;
                }
                byte[] loadedBytes = inputStream.readAllBytes();
                if (cacheButtonSound) {
                    buttonClickSoundBytes = loadedBytes;
                } else {
                    menuOpenSoundBytes = loadedBytes;
                }
                byte[] byArray22 = loadedBytes;
                // ** MonitorExit[clazz] (shouldn't be in output)
                return byArray22;
            }
            catch (IOException exception) {
                // ** MonitorExit[clazz] (shouldn't be in output)
                return null;
            }
        }
    }

    private static void playSoundBytes(byte[] soundBytes, float desiredGain) {
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(soundBytes));){
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    event.getLine().close();
                }
            });
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
                float clampedGain = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), desiredGain));
                gainControl.setValue(clampedGain);
            }
            clip.start();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static int backgroundForAccent(int accent, boolean hovered, boolean pressed) {
        if (accent == -11216998) {
            return pressed ? 1142188620 : (hovered ? 924879457 : 739790393);
        }
        if (accent == -36224) {
            return pressed ? 1151548229 : (hovered ? 936662367 : 744236336);
        }
        return pressed ? -686289110 : (hovered ? -1138749382 : -1609233884);
    }

    private static int borderForAccent(int accent, boolean hovered, boolean pressed) {
        if (accent == -11216998) {
            return pressed ? -1064310077 : (hovered ? -791478294 : -1332811594);
        }
        if (accent == -36224) {
            return pressed ? -1056985160 : (hovered ? -788543024 : -1325426525);
        }
        return pressed ? -1593089 : (hovered ? -1583361 : -796105729);
    }

    private static int accentHighlight(int accent, boolean hovered, boolean pressed) {
        if (accent == -11216998) {
            return pressed ? 858692730 : (hovered ? 1144441240 : 673548907);
        }
        if (accent == -36224) {
            return pressed ? 869882727 : (hovered ? 1157592707 : 684411479);
        }
        return pressed ? 952404991 : (hovered ? 1220840447 : 615804159);
    }

    private static void drawCorner(GuiGraphicsExtractor context, int x, int y, boolean left, boolean top, int color) {
        if (left) {
            context.fill(x, y, x + 5, y + 1, color);
        } else {
            context.fill(x - 4, y, x + 1, y + 1, color);
        }
        if (top) {
            context.fill(x, y, x + 1, y + 5, color);
        } else {
            context.fill(x, y - 4, x + 1, y + 1, color);
        }
        if (left && top) {
            context.fill(x + 1, y + 1, x + 2, y + 2, -1);
        } else if (!left && top) {
            context.fill(x - 1, y + 1, x, y + 2, -1);
        } else if (left) {
            context.fill(x + 1, y - 1, x + 2, y, -1);
        } else {
            context.fill(x - 1, y - 1, x, y, -1);
        }
    }
}

