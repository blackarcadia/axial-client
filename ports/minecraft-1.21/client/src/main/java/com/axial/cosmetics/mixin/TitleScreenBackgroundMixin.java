package com.axial.cosmetics.mixin;

import com.axial.cosmetics.AxialCosmetics;
import com.axial.cosmetics.client.TitleScreenAccountsDropdown;
import com.axial.cosmetics.client.ServerBulletinBoards;
import com.axial.cosmetics.client.ServerBoardLayout;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.CompletableFuture;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

import net.minecraft.client.gui.DrawContext;
import com.axial.compat.Click;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.util.Identifier;
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenBackgroundMixin {
    private static final Identifier AXIAL_TITLE_BACKGROUND = AxialCosmetics.id("textures/gui/title/main_menu_background.png");
    private static final int AXIAL_TITLE_BACKGROUND_WIDTH = 1672;
    private static final int AXIAL_TITLE_BACKGROUND_HEIGHT = 941;
    private static final int TITLE_FLAME_PARTICLE_COUNT = 44;
    private static final String AXIAL_SERVER_HOST = "mc.axialprisons.com";
    private static final int AXIAL_SERVER_PORT = 25565;
    private static final String AXIAL_SERVER_ADDRESS = AXIAL_SERVER_HOST + ":" + AXIAL_SERVER_PORT;
    private static final String AXIAL_SERVER_NAME = "Axial Prisons";
    private static final String AXIAL_SKY_HOST = com.axial.cosmetics.client.DualWieldVisualPolicy.SKY_HOST;
    private static final int AXIAL_SKY_PORT = com.axial.cosmetics.client.DualWieldVisualPolicy.SKY_PORT;
    private static final String AXIAL_SKY_ADDRESS = AXIAL_SKY_HOST + ":" + AXIAL_SKY_PORT;
    private static final String AXIAL_SKY_NAME = "Axial Sky";
    private static final long OFFICIAL_GAMEMODES_REFRESH_INTERVAL_MS = 30_000L;
    private static final Pattern OFFICIAL_GAMEMODES_ONLINE_PATTERN = Pattern.compile("\"online\"\\s*:\\s*(\\d+)");
    private volatile String axial_cosmetics$serverCountText = "Loading";
    private volatile boolean axial_cosmetics$serverCountLoading;
    private volatile long axial_cosmetics$serverCountLastRefresh;
    @Unique private final ServerBulletinBoards axial_cosmetics$bulletins = new ServerBulletinBoards();

    @Inject(method = "init", at = @At("TAIL"))
    private void axial$TitleScreenBackgroundMixin$syncBulletinClock(CallbackInfo ci) {
        axial_cosmetics$bulletins.synchronizeClock();
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/TitleScreen;renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V"
            )
    )
    private void axial$TitleScreenBackgroundMixin$renderCustomBackground(TitleScreen screen, DrawContext context, float deltaTicks) {
        com.axial.compat.GuiTextures.draw(context,

                AXIAL_TITLE_BACKGROUND,
                0,
                0,
                0.0f,
                0.0f,
                screen.width,
                screen.height,
                AXIAL_TITLE_BACKGROUND_WIDTH,
                AXIAL_TITLE_BACKGROUND_HEIGHT,
                AXIAL_TITLE_BACKGROUND_WIDTH,
                AXIAL_TITLE_BACKGROUND_HEIGHT
        );

        int logoHeight=Math.max(1,screen.height*250/916);
        int logoWidth=Math.max(1,logoHeight*1221/1157);
        com.axial.compat.GuiTextures.draw(context,AxialCosmetics.id("textures/gui/title/launcher_logo.png"),
                (screen.width-logoWidth)/2,screen.height*62/916,0,0,logoWidth,logoHeight,1221,1157,1221,1157);

        // This redirect runs before TitleScreen renders its children, placing the
        // flames over the artwork but beneath the Singleplayer/menu buttons.
        axial$TitleScreenBackgroundMixin$drawTitleFlames(context, screen.width, screen.height);
    }

    private static void axial$TitleScreenBackgroundMixin$drawTitleFlames(DrawContext context, int screenWidth, int screenHeight) {
        double seconds = System.currentTimeMillis() / 1000.0;
        double scale = Math.max(0.75, Math.min(1.5, screenHeight / 916.0));

        for (int index = 0; index < TITLE_FLAME_PARTICLE_COUNT; index++) {
            double lifetime = 4.2 + axial$TitleScreenBackgroundMixin$noise(index, 1) * 2.8;
            double age = (seconds + axial$TitleScreenBackgroundMixin$noise(index, 2) * lifetime) % lifetime / lifetime;
            double xFraction = axial$TitleScreenBackgroundMixin$noise(index, 3);
            double drift = Math.sin((seconds * (1.7 + axial$TitleScreenBackgroundMixin$noise(index, 4)) + index * 1.91))
                    * (14.0 + axial$TitleScreenBackgroundMixin$noise(index, 5) * 26.0) * scale;
            int x = (int) Math.round(xFraction * screenWidth + drift);
            int y = (int) Math.round(screenHeight + 12 * scale - age * (screenHeight * 0.54 + 96 * scale));
            int size = Math.max(2, (int) Math.round((2.0 + axial$TitleScreenBackgroundMixin$noise(index, 6) * 3.5) * scale * (1.0 - age * 0.45)));
            int height = Math.max(size + 1, (int) Math.round(size * (1.6 + age * 1.4)));
            int alpha = Math.max(0, (int) Math.round(108 * Math.sin(age * Math.PI)));

            // A wide orange glow and a smaller yellow core make each blocky
            // particle read as a rising flame rather than a plain square.
            context.fill(x - size, y, x + size + 1, y + height, axial$TitleScreenBackgroundMixin$withAlpha(0xFF7A1600, alpha / 5));
            context.fill(x - Math.max(1, size / 2), y + Math.max(1, height / 3),
                    x + Math.max(1, size / 2) + 1, y + height, axial$TitleScreenBackgroundMixin$withAlpha(0xFFFF5A00, alpha));
            if (age < 0.72) {
                context.fill(x, y + Math.max(2, height / 2), x + 2, y + height,
                        axial$TitleScreenBackgroundMixin$withAlpha(0xFFFFD36B, alpha));
            }
        }
    }

    private static double axial$TitleScreenBackgroundMixin$noise(int index, int salt) {
        long value = (long) index * 0x9E3779B97F4A7C15L + (long) salt * 0xC2B2AE3D27D4EB4FL;
        value ^= value >>> 33;
        value *= 0xFF51AFD7ED558CCDL;
        value ^= value >>> 33;
        return (value & 0x7FFFFFFFL) / (double) 0x7FFFFFFF;
    }

    private static int axial$TitleScreenBackgroundMixin$withAlpha(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0x00FFFFFF);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/LogoDrawer;draw(Lnet/minecraft/client/gui/DrawContext;IF)V"
            )
    )
    private void axial$TitleScreenBackgroundMixin$skipLogo(LogoDrawer logoDrawer, DrawContext context, int width, float alpha) {
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V"
            )
    )
    private void axial$TitleScreenBackgroundMixin$skipSplash(SplashTextRenderer splashTextRenderer, DrawContext context, int width, TextRenderer textRenderer, int alpha) {
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I"
            )
    )
    private int axial$TitleScreenBackgroundMixin$moveCopyrightText(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color) {
        if (text.contains("Copyright Mojang AB") || text.contains("Fabric") || text.contains("Mods")) {
            return 0;
        }
        TitleScreen screen = (TitleScreen) (Object) this;
        int rightX = Math.max(2, screen.width - textRenderer.getWidth(text) - 2);
        return context.drawTextWithShadow(textRenderer, text, rightX, y, color);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void axial$TitleScreenBackgroundMixin$drawOfficialGamemodes(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        axial$TitleScreenBackgroundMixin$ensureServerCount();

        TitleScreen screen = (TitleScreen) (Object) this;
        axial_cosmetics$bulletins.render(context,screen.width,screen.height,mouseX,mouseY,
                MinecraftClient.getInstance().currentScreen==screen,axial_cosmetics$serverCountText);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void axial$TitleScreenBackgroundMixin$drawClientPresence(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        // The title screen can also be rendered behind Accounts; show this only
        // when the custom main menu itself is the active screen.
        if (client.currentScreen != (Object) this) return;
        var label = com.axial.cosmetics.client.ClientMenuText.literal(com.axial.cosmetics.client.ClientPresence.label())
                .styled(style -> style.withFont(
                        Identifier.of("axialutils", "ui_clean")));
        context.drawTextWithShadow(client.textRenderer, label, 12, 12, 0xFFEEDCF9);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void axial$TitleScreenBackgroundMixin$drawAccountsDropdown(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TitleScreenAccountsDropdown.render(context, (TitleScreen) (Object) this, MinecraftClient.getInstance().textRenderer, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void axial$TitleScreenBackgroundMixin$connectOfficialGamemodes(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        Click click = new Click(mouseX,mouseY,button);
        if (TitleScreenAccountsDropdown.clickToggleButton(click)) {
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }

        if (TitleScreenAccountsDropdown.mouseClicked(click)) {
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }

        TitleScreen screen = (TitleScreen) (Object) this;
        if(click.button()!=0)return;
        var layout=new ServerBoardLayout(screen.width,screen.height);
        if(axial_cosmetics$bulletins.mouseClicked(click,screen.width,screen.height)){
            cir.setReturnValue(true);return;
        }
        if(layout.sky.contains(click.x(),click.y())){
            org.axial.axialutils.client.AxialUiTheme.playButtonClickSound();
            ConnectScreen.connect(
                    screen,
                    MinecraftClient.getInstance(),
                    ServerAddress.parse(AXIAL_SKY_ADDRESS),
                    new ServerInfo(AXIAL_SKY_NAME, AXIAL_SKY_ADDRESS, ServerInfo.ServerType.OTHER),
                    false,
                    (net.minecraft.client.network.CookieStorage) null
            );
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }
        if(!layout.prisons.contains(click.x(),click.y()))return;
        org.axial.axialutils.client.AxialUiTheme.playButtonClickSound();

        ConnectScreen.connect(
                screen,
                MinecraftClient.getInstance(),
                ServerAddress.parse(AXIAL_SERVER_ADDRESS),
                new ServerInfo(AXIAL_SERVER_NAME, AXIAL_SERVER_ADDRESS, ServerInfo.ServerType.OTHER),
                false,
                (net.minecraft.client.network.CookieStorage) null
        );
        cir.setReturnValue(true);
        cir.cancel();
    }

    private void axial$TitleScreenBackgroundMixin$ensureServerCount() {
        long now = System.currentTimeMillis();
        if (axial_cosmetics$serverCountLoading) {
            return;
        }
        if (now - axial_cosmetics$serverCountLastRefresh < OFFICIAL_GAMEMODES_REFRESH_INTERVAL_MS && !"Loading".equals(axial_cosmetics$serverCountText)) {
            return;
        }

        axial_cosmetics$serverCountLoading = true;
        axial_cosmetics$serverCountLastRefresh = now;
        CompletableFuture.runAsync(() -> {
            String countText = "Offline";
            try {
                countText = axial$TitleScreenBackgroundMixin$fetchServerCount();
            } catch (IOException ignored) {
                countText = "Offline";
            } finally {
                axial_cosmetics$serverCountText = countText;
                axial_cosmetics$serverCountLoading = false;
            }
        });
    }

    private String axial$TitleScreenBackgroundMixin$fetchServerCount() throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(AXIAL_SERVER_HOST, AXIAL_SERVER_PORT), 2500);
            socket.setSoTimeout(2500);

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            ByteArrayOutputStream handshakeBytes = new ByteArrayOutputStream();
            DataOutputStream handshakeOut = new DataOutputStream(handshakeBytes);
            axial$TitleScreenBackgroundMixin$writeVarInt(handshakeOut, 0);
            axial$TitleScreenBackgroundMixin$writeVarInt(handshakeOut, axial$TitleScreenBackgroundMixin$getProtocolVersion());
            axial$TitleScreenBackgroundMixin$writeString(handshakeOut, AXIAL_SERVER_HOST);
            handshakeOut.writeShort(AXIAL_SERVER_PORT);
            axial$TitleScreenBackgroundMixin$writeVarInt(handshakeOut, 1);
            axial$TitleScreenBackgroundMixin$writePacket(out, handshakeBytes.toByteArray());
            axial$TitleScreenBackgroundMixin$writePacket(out, new byte[] {0});
            out.flush();

            DataInputStream in = new DataInputStream(socket.getInputStream());
            int packetLength = axial$TitleScreenBackgroundMixin$readVarInt(in);
            byte[] packet = in.readNBytes(packetLength);
            DataInputStream packetIn = new DataInputStream(new ByteArrayInputStream(packet));
            if (axial$TitleScreenBackgroundMixin$readVarInt(packetIn) != 0) {
                return "Offline";
            }

            String response = axial$TitleScreenBackgroundMixin$readString(packetIn);
            Matcher matcher = OFFICIAL_GAMEMODES_ONLINE_PATTERN.matcher(response);
            if (matcher.find()) {
                return matcher.group(1) + " online";
            }
            return "Online";
        }
    }

    private static void axial$TitleScreenBackgroundMixin$writePacket(DataOutputStream out, byte[] payload) throws IOException {
        axial$TitleScreenBackgroundMixin$writeVarInt(out, payload.length);
        out.write(payload);
    }

    private static void axial$TitleScreenBackgroundMixin$writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        axial$TitleScreenBackgroundMixin$writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    private static int axial$TitleScreenBackgroundMixin$readVarInt(DataInputStream in) throws IOException {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0x7F);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 5) {
                throw new IOException("VarInt too big");
            }
        } while ((read & 0x80) != 0);
        return result;
    }

    private static void axial$TitleScreenBackgroundMixin$writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            int temp = value & 0x7F;
            value >>>= 7;
            if (value != 0) {
                temp |= 0x80;
            }
            out.writeByte(temp);
        } while (value != 0);
    }

    private static String axial$TitleScreenBackgroundMixin$readString(DataInputStream in) throws IOException {
        int length = axial$TitleScreenBackgroundMixin$readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int axial$TitleScreenBackgroundMixin$getProtocolVersion() {
        try {
            var versionMethod = SharedConstants.class.getDeclaredMethod("getCurrentVersion");
            versionMethod.setAccessible(true);
            Object version = versionMethod.invoke(null);
            if (version == null) {
                return 0;
            }

            var protocolMethod = version.getClass().getDeclaredMethod("getProtocolVersion");
            protocolMethod.setAccessible(true);
            Object value = protocolMethod.invoke(version);
            if (value instanceof Integer integer) {
                return integer;
            }
        } catch (ReflectiveOperationException ignored) {
        }

        return 0;
    }

}
