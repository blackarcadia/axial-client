package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ChromaColor;

import com.axial.cosmetics.client.HudColorDefaults;
import com.axial.cosmetics.client.InformationHudExtrasConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.axial.axialutils.client.AxialConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "org.axial.axialutils.client.AxialHudRenderer", remap = false)
public abstract class InformationHudExtrasRendererMixin {
    @ModifyArg(method = "getLines", at = @At(value = "INVOKE",
            target = "Lorg/axial/axialutils/client/AxialUiTheme;uiText(Ljava/lang/String;)Lnet/minecraft/text/Text;",
            remap = false), index = 0)
    private static String axial$InformationHudExtrasRendererMixin$rateLabels(String line) {
        if (line.startsWith("CHARGE/MIN:")) return "Charge / Min:" + line.substring("CHARGE/MIN:".length());
        if (line.startsWith("MINING XP/MIN:")) return "XP / Min:" + line.substring("MINING XP/MIN:".length());
        return line;
    }

    @Inject(method = "stripPrefix", at = @At("RETURN"), cancellable = true, remap = false)
    private static void axial$InformationHudExtrasRendererMixin$groupRateDigits(String value, String prefix, CallbackInfoReturnable<String> cir) {
        String rate = cir.getReturnValue();
        if (!rate.matches("-?\\d+(?:\\.\\d+)?")) return;
        int decimal = rate.indexOf('.');
        String whole = decimal < 0 ? rate : rate.substring(0, decimal);
        cir.setReturnValue(whole.replaceAll("(?<=\\d)(?=(\\d{3})+$)", ",")
                + (decimal < 0 ? "" : rate.substring(decimal)));
    }

    @Inject(method = "renderBox", at = @At("RETURN"), remap = false)
    private static void axial$InformationHudExtrasRendererMixin$renderExtraLines(DrawContext context, MinecraftClient client, int x, int y,
                                                           boolean preview, CallbackInfo ci) {
        int extras = InformationHudExtrasConfig.enabledCount();
        if (extras == 0) return;

        int baseLines = 1 + (AxialConfigManager.get().showPickaxeChargePerMinute ? 1 : 0)
                + (AxialConfigManager.get().showMiningXpPerMinute ? 1 : 0);
        int lineY = y + 5 + baseLines * 11 + 4;
        if (InformationHudExtrasConfig.showServer()) lineY = draw(context, client, x, lineY, "Server: " + server(client, preview), InformationHudExtrasConfig.serverColor());
        if (InformationHudExtrasConfig.showFacing()) lineY = draw(context, client, x, lineY, "Facing: " + facing(client, preview), InformationHudExtrasConfig.facingColor());
        if (InformationHudExtrasConfig.showCoordinates()) lineY = draw(context, client, x, lineY, "Coordinates: " + coordinates(client, preview), InformationHudExtrasConfig.coordinatesColor());
        if (InformationHudExtrasConfig.showPing()) draw(context, client, x, lineY, "Ping: " + ping(client, preview) + " ms", InformationHudExtrasConfig.pingColor());
    }

    @Inject(method = "getHeight", at = @At("RETURN"), cancellable = true, remap = false)
    private static void axial$InformationHudExtrasRendererMixin$includeExtraLineHeight(MinecraftClient client, CallbackInfoReturnable<Integer> cir) {
        int extras = InformationHudExtrasConfig.enabledCount();
        if (extras == 0) return;
        int baseLines = 1 + (AxialConfigManager.get().showPickaxeChargePerMinute ? 1 : 0)
                + (AxialConfigManager.get().showMiningXpPerMinute ? 1 : 0);
        cir.setReturnValue(cir.getReturnValue() + extras * 11 + (baseLines == 1 ? 4 : 0));
    }

    private static int draw(DrawContext context, MinecraftClient client, int x, int y, String line, int color) {
        context.drawTextWithShadow(client.textRenderer, Text.literal(line), x + 5, y, ChromaColor.resolve(color));
        return y + 11;
    }

    private static String server(MinecraftClient client, boolean preview) {
        if (preview) return "play.example.net";
        return client.getCurrentServerEntry() == null ? "Singleplayer" : client.getCurrentServerEntry().address;
    }

    private static String facing(MinecraftClient client, boolean preview) {
        if (preview || client.player == null) return "North";
        return client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT);
    }

    private static String coordinates(MinecraftClient client, boolean preview) {
        if (preview || client.player == null) return "0, 64, 0";
        return client.player.getBlockX() + ", " + client.player.getBlockY() + ", " + client.player.getBlockZ();
    }

    private static int ping(MinecraftClient client, boolean preview) {
        if (preview || client.player == null || client.getNetworkHandler() == null) return 42;
        var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }
}
