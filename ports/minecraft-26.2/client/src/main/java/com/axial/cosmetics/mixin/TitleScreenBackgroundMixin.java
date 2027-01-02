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
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenBackgroundMixin {
    private static final Identifier AXIAL_TITLE_BACKGROUND = AxialCosmetics.id("textures/gui/title/spaceship_background.png");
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
    private void axial_cosmetics$syncBulletinClock(CallbackInfo ci) {
        axial_cosmetics$bulletins.synchronizeClock();
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/TitleScreen;extractPanorama(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V"
            )
    )
    private void axial_cosmetics$renderCustomBackground(TitleScreen screen, GuiGraphicsExtractor context, float deltaTicks) {
        context.blit(
                RenderPipelines.GUI_TEXTURED,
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
        context.blit(RenderPipelines.GUI_TEXTURED,AxialCosmetics.id("textures/gui/title/launcher_logo.png"),
                (screen.width-logoWidth)/2,screen.height*62/916,0,0,logoWidth,logoHeight,1221,1157,1221,1157);

        // This redirect runs before TitleScreen renders its children, placing the
        // flames over the artwork but beneath the Singleplayer/menu buttons.
        axial_cosmetics$drawTitleFlames(context, screen.width, screen.height);
    }

    private static void axial_cosmetics$drawTitleFlames(GuiGraphicsExtractor context, int screenWidth, int screenHeight) {
        double seconds = System.currentTimeMillis() / 1000.0;
        double scale = Math.max(0.75, Math.min(1.5, screenHeight / 916.0));

        for (int index = 0; index < TITLE_FLAME_PARTICLE_COUNT; index++) {
            double lifetime = 4.2 + axial_cosmetics$noise(index, 1) * 2.8;
            double age = (seconds + axial_cosmetics$noise(index, 2) * lifetime) % lifetime / lifetime;
            double xFraction = axial_cosmetics$noise(index, 3);
            double drift = Math.sin((seconds * (1.7 + axial_cosmetics$noise(index, 4)) + index * 1.91))
                    * (14.0 + axial_cosmetics$noise(index, 5) * 26.0) * scale;
            int x = (int) Math.round(xFraction * screenWidth + drift);
            int y = (int) Math.round(screenHeight + 12 * scale - age * (screenHeight * 0.54 + 96 * scale));
            int size = Math.max(2, (int) Math.round((2.0 + axial_cosmetics$noise(index, 6) * 3.5) * scale * (1.0 - age * 0.45)));
            int height = Math.max(size + 1, (int) Math.round(size * (1.6 + age * 1.4)));
            int alpha = Math.max(0, (int) Math.round(108 * Math.sin(age * Math.PI)));

            // A wide orange glow and a smaller yellow core make each blocky
            // particle read as a rising flame rather than a plain square.
            context.fill(x - size, y, x + size + 1, y + height, axial_cosmetics$withAlpha(0xFF7A1600, alpha / 5));
            context.fill(x - Math.max(1, size / 2), y + Math.max(1, height / 3),
                    x + Math.max(1, size / 2) + 1, y + height, axial_cosmetics$withAlpha(0xFFFF5A00, alpha));
            if (age < 0.72) {
                context.fill(x, y + Math.max(2, height / 2), x + 2, y + height,
                        axial_cosmetics$withAlpha(0xFFFFD36B, alpha));
            }
        }
    }

    private static double axial_cosmetics$noise(int index, int salt) {
        long value = (long) index * 0x9E3779B97F4A7C15L + (long) salt * 0xC2B2AE3D27D4EB4FL;
        value ^= value >>> 33;
        value *= 0xFF51AFD7ED558CCDL;
        value ^= value >>> 33;
        return (value & 0x7FFFFFFFL) / (double) 0x7FFFFFFF;
    }

    private static int axial_cosmetics$withAlpha(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0x00FFFFFF);
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/LogoRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IF)V"
            )
    )
    private void axial_cosmetics$skipLogo(LogoRenderer logoDrawer, GuiGraphicsExtractor context, int width, float alpha) {
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/SplashRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/client/gui/Font;F)V"
            )
    )
    private void axial_cosmetics$skipSplash(SplashRenderer splashTextRenderer, GuiGraphicsExtractor context, int width, Font textRenderer, float alpha) {
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"
            )
    )
    private void axial_cosmetics$moveCopyrightText(GuiGraphicsExtractor context, Font textRenderer, String text, int x, int y, int color) {
        if (text.contains("Copyright Mojang AB") || text.contains("Fabric") || text.contains("Mods")) {
            return;
        }
        TitleScreen screen = (TitleScreen) (Object) this;
        int rightX = Math.max(2, screen.width - textRenderer.width(text) - 2);
        context.text(textRenderer, text, rightX, y, color);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$drawOfficialGamemodes(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        axial_cosmetics$ensureServerCount();

        TitleScreen screen = (TitleScreen) (Object) this;
        axial_cosmetics$bulletins.extractRenderState(context,screen.width,screen.height,mouseX,mouseY,
                Minecraft.getInstance().gui.screen()==screen,axial_cosmetics$serverCountText);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$drawClientPresence(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        // The title screen can also be rendered behind Accounts; show this only
        // when the custom main menu itself is the active screen.
        if (client.gui.screen() != (Object) this) return;
        var label = com.axial.cosmetics.client.ClientMenuText.literal(com.axial.cosmetics.client.ClientPresence.label())
                .withStyle(style -> style.withFont(new net.minecraft.network.chat.FontDescription.Resource(
                        Identifier.fromNamespaceAndPath("axialutils", "ui_clean"))));
        context.text(client.font, label, 12, 12, 0xFFEEDCF9);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void axial_cosmetics$drawAccountsDropdown(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TitleScreenAccountsDropdown.render(context, (TitleScreen) (Object) this, Minecraft.getInstance().font, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void axial_cosmetics$connectOfficialGamemodes(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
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
            ConnectScreen.startConnecting(
                    screen,
                    Minecraft.getInstance(),
                    ServerAddress.parseString(AXIAL_SKY_ADDRESS),
                    new ServerData(AXIAL_SKY_NAME, AXIAL_SKY_ADDRESS, ServerData.Type.OTHER),
                    false,
                    (net.minecraft.client.multiplayer.TransferState) null
            );
            cir.setReturnValue(true);
            cir.cancel();
            return;
        }
        if(!layout.prisons.contains(click.x(),click.y()))return;
        org.axial.axialutils.client.AxialUiTheme.playButtonClickSound();

        ConnectScreen.startConnecting(
                screen,
                Minecraft.getInstance(),
                ServerAddress.parseString(AXIAL_SERVER_ADDRESS),
                new ServerData(AXIAL_SERVER_NAME, AXIAL_SERVER_ADDRESS, ServerData.Type.OTHER),
                false,
                (net.minecraft.client.multiplayer.TransferState) null
        );
        cir.setReturnValue(true);
        cir.cancel();
    }

    private void axial_cosmetics$ensureServerCount() {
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
                countText = axial_cosmetics$fetchServerCount();
            } catch (IOException ignored) {
                countText = "Offline";
            } finally {
                axial_cosmetics$serverCountText = countText;
                axial_cosmetics$serverCountLoading = false;
            }
        });
    }

    private String axial_cosmetics$fetchServerCount() throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(AXIAL_SERVER_HOST, AXIAL_SERVER_PORT), 2500);
            socket.setSoTimeout(2500);

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            ByteArrayOutputStream handshakeBytes = new ByteArrayOutputStream();
            DataOutputStream handshakeOut = new DataOutputStream(handshakeBytes);
            axial_cosmetics$writeVarInt(handshakeOut, 0);
            axial_cosmetics$writeVarInt(handshakeOut, axial_cosmetics$getProtocolVersion());
            axial_cosmetics$writeString(handshakeOut, AXIAL_SERVER_HOST);
            handshakeOut.writeShort(AXIAL_SERVER_PORT);
            axial_cosmetics$writeVarInt(handshakeOut, 1);
            axial_cosmetics$writePacket(out, handshakeBytes.toByteArray());
            axial_cosmetics$writePacket(out, new byte[] {0});
            out.flush();

            DataInputStream in = new DataInputStream(socket.getInputStream());
            int packetLength = axial_cosmetics$readVarInt(in);
            byte[] packet = in.readNBytes(packetLength);
            DataInputStream packetIn = new DataInputStream(new ByteArrayInputStream(packet));
            if (axial_cosmetics$readVarInt(packetIn) != 0) {
                return "Offline";
            }

            String response = axial_cosmetics$readString(packetIn);
            Matcher matcher = OFFICIAL_GAMEMODES_ONLINE_PATTERN.matcher(response);
            if (matcher.find()) {
                return matcher.group(1) + " online";
            }
            return "Online";
        }
    }

    private static void axial_cosmetics$writePacket(DataOutputStream out, byte[] payload) throws IOException {
        axial_cosmetics$writeVarInt(out, payload.length);
        out.write(payload);
    }

    private static void axial_cosmetics$writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        axial_cosmetics$writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    private static int axial_cosmetics$readVarInt(DataInputStream in) throws IOException {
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

    private static void axial_cosmetics$writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            int temp = value & 0x7F;
            value >>>= 7;
            if (value != 0) {
                temp |= 0x80;
            }
            out.writeByte(temp);
        } while (value != 0);
    }

    private static String axial_cosmetics$readString(DataInputStream in) throws IOException {
        int length = axial_cosmetics$readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int axial_cosmetics$getProtocolVersion() {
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
