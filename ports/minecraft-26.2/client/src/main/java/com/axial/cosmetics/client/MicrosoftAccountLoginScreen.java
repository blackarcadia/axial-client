package com.axial.cosmetics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;

public final class MicrosoftAccountLoginScreen extends Screen {
    private final Screen parent;
    private MicrosoftLoginProcess login;
    private boolean started;
    private boolean cancelled;
    private boolean busy;
    private String status = "Opening Microsoft sign-in...";
    private Button retryButton;

    public MicrosoftAccountLoginScreen(Screen parent) {
        super(UiTypography.text("MICROSOFT SIGN-IN",1,true));
        this.parent = parent;
    }

    @Override protected void init() {
        int centerY = height / 2;
        retryButton = addRenderableWidget(Button.builder(UiTypography.text("TRY AGAIN",1,false), button -> startLogin())
                .bounds(width / 2 - 126, centerY + 40, 120, 20).build());
        retryButton.active = !busy;
        addRenderableWidget(Button.builder(UiTypography.text("BACK",1,false), button -> onClose())
                .bounds(width / 2 + 6, centerY + 40, 120, 20).build());
        if (!started) startLogin();
    }

    private void startLogin() {
        if (busy || cancelled) return;
        final AccountSwitchFlow switching;
        try {switching=AccountServerSwitch.capture(Minecraft.getInstance());}
        catch(IllegalStateException ex){status=ex.getMessage();return;}
        started = true;
        busy = true;
        retryButton.active = false;
        status = "Complete sign-in in the Axial Microsoft window.";
        login = new MicrosoftLoginProcess();
        MicrosoftLoginProcess attempt = login;
        CompletableFuture.supplyAsync(() -> {
            try {
                var auth = JavaAuthManager.fromJson(MinecraftAuth.createHttpClient("AxialLauncher/1.0"), attempt.authenticate());
                return new LoginResult(auth, AccountSessions.prepare(auth));
            } catch (Exception ex) { throw new java.util.concurrent.CompletionException(ex); }
        }).whenComplete((result, error) -> Minecraft.getInstance().execute(() -> {
            if (cancelled || login != attempt) return;
            busy = false;
            retryButton.active = true;
            if (error != null) {
                Throwable cause = error.getCause();
                // Exception messages/stack traces can contain OAuth responses; log only the type.
                org.slf4j.LoggerFactory.getLogger(MicrosoftAccountLoginScreen.class)
                        .warn("Microsoft sign-in failed ({})", cause == null ? error.getClass().getName() : cause.getClass().getName());
                status = cause instanceof CancellationException ? "Sign-in cancelled. You can try again."
                        : cause instanceof LinkageError ? "Sign-in unavailable. Reinstall the latest client."
                        : "Sign-in could not complete. Please try again.";
                return;
            }
            if (Minecraft.getInstance().gui.screen() != this) return;
            try {
                String file = AccountStore.shared().save(result.auth());
                boolean[] startupSaved={true};
                switching.finish(result.session()::apply,()->{
                    try {AccountStore.shared().select(file);}
                    catch(java.io.IOException ex){startupSaved[0]=false;status="Signed in, but could not save the startup account.";}
                });
                if(!switching.reconnects()&&startupSaved[0])onClose();
            } catch (Exception ex) {
                status = "Could not finish sign-in. Please try again.";
                if(switching.disconnected())Minecraft.getInstance().gui.setScreen(new AccountsScreen(AccountServerSwitch.serverList()));
            }
        }));
    }

    @Override public void onClose() {
        cancelled = true;
        if (login != null) login.close();
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override public void removed() {
        cancelled = true;
        if (login != null) login.close();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        MenuBackgroundRenderer.draw(context, this);
        int panelWidth = Math.min(420, width - 20);
        int x = (width - panelWidth) / 2;
        int y = height / 2 - 72;
        context.fill(x, y, x + panelWidth, y + 148, 0xED101018);
        context.outline(x, y, panelWidth, 148, 0xD08F5DFF);
        MenuHeader.draw(context,font,x+12,y+3,panelWidth-24,30,"MICROSOFT SIGN-IN");
        drawCentered(context,UiTypography.text("Sign in securely with your Microsoft account.",.85f,false),y+38,0xFFC6D0F3);
        String message=font.substrByWidth(UiTypography.text(status,.85f,false),panelWidth-20).getString();
        drawCentered(context,UiTypography.text(message,.85f,false),y+62,0xFFFFFFFF);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    private void drawCentered(GuiGraphicsExtractor context,Component message,int y,int color) {
        context.text(font,message,(width-font.width(message))/2,y,color,false);
    }

    private record LoginResult(JavaAuthManager auth, AccountSessions.Prepared session) {}
}
