/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;

@Environment(value=EnvType.CLIENT)
public final class MiningHudDataTracker {
    private static final Pattern STREAK_PATTERN = Pattern.compile("(?i)(?:mining\\s+streak|streak)\\s*[:>-]?\\s*([0-9][0-9,]*)");
    private static final Pattern CHARGE_BONUS_PATTERN = Pattern.compile("(?i)(?:pickaxe\\s+charge|charge)\\s+(?:bonus|multi(?:plier)?)\\s*[:>-]?\\s*\\+?([0-9]+(?:\\.[0-9]+)?)%");
    private static final Pattern XP_BONUS_PATTERN = Pattern.compile("(?i)(?:mining\\s*xp|xp)\\s+(?:bonus|multi(?:plier)?)\\s*[:>-]?\\s*\\+?([0-9]+(?:\\.[0-9]+)?)%");
    private static final Pattern CHARGE_VALUE_PATTERN = Pattern.compile("(?i)(?:pickaxe\\s+charge|charge|energy)\\s*[:>-]?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)");
    private static final Pattern XP_VALUE_PATTERN = Pattern.compile("(?i)(?:mining\\s*xp|xp)\\s*[:>-]?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)");
    private static final Pattern GAIN_PATTERN = Pattern.compile("(?i)([+]?[0-9][0-9,]*(?:\\.[0-9]+)?)\\s*(pickaxe\\s+charge|charge|energy|mining\\s*xp|xp)");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern MULTIPLIER_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)x");
    private static final Pattern METEOR_COORDINATE_PATTERN = Pattern.compile("(?<!\\d)(-?\\d{1,6})\\s*[, ]\\s*(-?\\d{1,6})\\s*[, ]\\s*(-?\\d{1,6})(?!\\d)");
    private static final long MINING_SAMPLE_WINDOW_MS = 60000L;
    private static final long METEOR_LANDING_WAYPOINT_TTL_MS = 1200000L;
    private static final Deque<Long> MINED_BLOCK_TIMESTAMPS = new ArrayDeque<Long>();
    private static final Deque<ValueSample> CHARGE_TOTAL_SAMPLES = new ArrayDeque<ValueSample>();
    private static final Deque<ValueSample> XP_TOTAL_SAMPLES = new ArrayDeque<ValueSample>();
    private static final Deque<ValueSample> CHARGE_GAIN_SAMPLES = new ArrayDeque<ValueSample>();
    private static final Deque<ValueSample> XP_GAIN_SAMPLES = new ArrayDeque<ValueSample>();
    private static MeteorLandingWaypoint meteorLandingWaypoint;
    private static int currentMiningStreak;
    private static double chargeBonusMultiplier;
    private static double miningXpBonusMultiplier;
    private static long lastServerDataMillis;

    private MiningHudDataTracker() {
    }

    public static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            MiningHudDataTracker.resetTransientData();
            return;
        }
        long now = System.currentTimeMillis();
        MiningHudDataTracker.pruneMiningSamples(now);
        MiningHudDataTracker.parseLines(MiningHudDataTracker.readSidebarLines(client), false);
        MiningHudDataTracker.refreshHeldItemBonuses(client.player.getMainHandItem());
    }

    public static void onChatMessage(Component message) {
        MiningHudDataTracker.parseLines(List.of(message.getString()), true);
    }

    public static void onOverlayMessage(Component message) {
        MiningHudDataTracker.parseLines(List.of(message.getString()), true);
    }

    public static void onLocalBlockMined() {
        long now = System.currentTimeMillis();
        MINED_BLOCK_TIMESTAMPS.addLast(now);
        MiningHudDataTracker.pruneMiningSamples(now);
    }

    public static String getPickaxeChargePerMinuteText(Minecraft client) {
        double chargePerMinute = MiningHudDataTracker.getObservedPerMinute(CHARGE_TOTAL_SAMPLES, CHARGE_GAIN_SAMPLES);
        if (chargePerMinute <= 0.0) {
            return "Charge/min: 0";
        }
        return "Charge/min: " + MiningHudDataTracker.formatDecimal(chargePerMinute);
    }

    public static String getMiningXpPerMinuteText(Minecraft client) {
        double xpPerMinute = MiningHudDataTracker.getObservedPerMinute(XP_TOTAL_SAMPLES, XP_GAIN_SAMPLES);
        if (xpPerMinute <= 0.0) {
            return "Mining XP/min: 0";
        }
        return "Mining XP/min: " + MiningHudDataTracker.formatDecimal(xpPerMinute);
    }

    public static MeteorLandingWaypoint getMeteorLandingWaypoint() {
        if (meteorLandingWaypoint == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        if (now - meteorLandingWaypoint.createdAtMillis() > 1200000L) {
            meteorLandingWaypoint = null;
            return null;
        }
        return meteorLandingWaypoint;
    }

    private static void refreshHeldItemBonuses(ItemStack stack) {
        double customChargeBonus = MiningHudDataTracker.findCustomDataDouble(stack, List.of("charge-bonus-percent", "pickaxe-charge-bonus-percent", "charge_bonus_percent"));
        double customXpBonus = MiningHudDataTracker.findCustomDataDouble(stack, List.of("mining-xp-bonus-percent", "xp-bonus-percent", "mining_xp_bonus_percent"));
        if (customChargeBonus > 0.0) {
            chargeBonusMultiplier = 1.0 + customChargeBonus / 100.0;
        }
        if (customXpBonus > 0.0) {
            miningXpBonusMultiplier = 1.0 + customXpBonus / 100.0;
        }
    }

    private static void parseLines(Collection<String> lines, boolean allowMeteorEventLearning) {
        long now = System.currentTimeMillis();
        for (String rawLine : lines) {
            Matcher xpValueMatcher;
            Matcher chargeValueMatcher;
            Matcher xpBonusMatcher;
            Matcher chargeBonusMatcher;
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isEmpty()) continue;
            Matcher streakMatcher = STREAK_PATTERN.matcher(line);
            if (streakMatcher.find()) {
                currentMiningStreak = MiningHudDataTracker.parseInt(streakMatcher.group(1));
                lastServerDataMillis = now;
            }
            if ((chargeBonusMatcher = CHARGE_BONUS_PATTERN.matcher(line)).find()) {
                chargeBonusMultiplier = 1.0 + MiningHudDataTracker.parseDouble(chargeBonusMatcher.group(1)) / 100.0;
                lastServerDataMillis = now;
            }
            String[] stringArray = new String[]{"charge", "pickaxe"};
            double genericChargeMultiplier = MiningHudDataTracker.extractContextMultiplier(line, stringArray);
            if (genericChargeMultiplier > 0.0) {
                chargeBonusMultiplier = genericChargeMultiplier;
                lastServerDataMillis = now;
            }
            if ((xpBonusMatcher = XP_BONUS_PATTERN.matcher(line)).find()) {
                miningXpBonusMultiplier = 1.0 + MiningHudDataTracker.parseDouble(xpBonusMatcher.group(1)) / 100.0;
                lastServerDataMillis = now;
            }
            String[] stringArray2 = new String[]{"mining xp", "xp"};
            double genericXpMultiplier = MiningHudDataTracker.extractContextMultiplier(line, stringArray2);
            if (genericXpMultiplier > 0.0) {
                miningXpBonusMultiplier = genericXpMultiplier;
                lastServerDataMillis = now;
            }
            if ((chargeValueMatcher = CHARGE_VALUE_PATTERN.matcher(line)).find()) {
                CHARGE_TOTAL_SAMPLES.addLast(new ValueSample(now, MiningHudDataTracker.parseDouble(chargeValueMatcher.group(1))));
                lastServerDataMillis = now;
            }
            if ((xpValueMatcher = XP_VALUE_PATTERN.matcher(line)).find()) {
                XP_TOTAL_SAMPLES.addLast(new ValueSample(now, MiningHudDataTracker.parseDouble(xpValueMatcher.group(1))));
                lastServerDataMillis = now;
            }
            Matcher gainMatcher = GAIN_PATTERN.matcher(line);
            while (gainMatcher.find()) {
                double gain = MiningHudDataTracker.parseDouble(gainMatcher.group(1));
                if (gain <= 0.0) continue;
                String type = gainMatcher.group(2).toLowerCase(Locale.ROOT);
                if (type.contains("xp")) {
                    XP_GAIN_SAMPLES.addLast(new ValueSample(now, gain));
                } else {
                    CHARGE_GAIN_SAMPLES.addLast(new ValueSample(now, gain));
                }
                lastServerDataMillis = now;
            }
            if (!allowMeteorEventLearning) continue;
            MiningHudDataTracker.captureMeteorLandingWaypoint(line, now);
        }
        MiningHudDataTracker.pruneValueSamples(now);
    }

    private static List<String> readSidebarLines(Minecraft client) {
        if (client.level == null) {
            return List.of();
        }
        Scoreboard scoreboard = client.level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            return List.of();
        }
        ArrayList<SidebarLine> lines = new ArrayList<SidebarLine>();
        for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
            Component display = entry.display() == null ? entry.ownerName() : entry.display();
            lines.add(new SidebarLine(entry.value(), display.getString()));
        }
        lines.sort(Comparator.comparingInt(SidebarLine::score).reversed());
        ArrayList<String> parsed = new ArrayList<String>();
        parsed.add(objective.getDisplayName().getString());
        for (SidebarLine line : lines) {
            parsed.add(line.text());
        }
        return parsed;
    }

    private static double extractContextMultiplier(String line, String ... keywords) {
        String lower = line.toLowerCase(Locale.ROOT);
        boolean matchesKeyword = false;
        for (String keyword : keywords) {
            if (!lower.contains(keyword.toLowerCase(Locale.ROOT))) continue;
            matchesKeyword = true;
            break;
        }
        if (!matchesKeyword) {
            return 0.0;
        }
        Matcher percentMatcher = NUMBER_PATTERN.matcher(lower.replace(",", ""));
        if (lower.contains("%") && percentMatcher.find()) {
            return 1.0 + MiningHudDataTracker.parseDouble(percentMatcher.group(1)) / 100.0;
        }
        Matcher multiplierMatcher = MULTIPLIER_PATTERN.matcher(lower.replace(",", ""));
        if (multiplierMatcher.find()) {
            return MiningHudDataTracker.parseDouble(multiplierMatcher.group(1));
        }
        return 0.0;
    }

    private static String normalizeForParsing(String line) {
        return line.replace('\u00a0', ' ').replaceAll("\\u00a7.", "").replaceAll("(?i)hours?", "h").replaceAll("(?i)minutes?", "m").replaceAll("(?i)seconds?", "s").replaceAll("(?i)mins?", "m").replaceAll("(?i)secs?", "s");
    }

    private static double findCustomDataDouble(ItemStack stack, List<String> suffixes) {
        CustomData customData = (CustomData)stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return 0.0;
        }
        return MiningHudDataTracker.findDoubleBySuffix(customData.copyTag(), suffixes);
    }

    private static double findDoubleBySuffix(CompoundTag compound, List<String> suffixes) {
        for (Map.Entry entry : compound.entrySet()) {
            CompoundTag nested;
            double d;
            String key = ((String)entry.getKey()).toLowerCase(Locale.ROOT);
            for (String string : suffixes) {
                if (!key.endsWith(string.toLowerCase(Locale.ROOT))) continue;
                return MiningHudDataTracker.parseDouble(MiningHudDataTracker.nbtElementToString((Tag)entry.getValue()));
            }
            Object v = entry.getValue();
            if (!(v instanceof CompoundTag) || !((d = MiningHudDataTracker.findDoubleBySuffix(nested = (CompoundTag)v, suffixes)) > 0.0)) continue;
            return d;
        }
        return 0.0;
    }

    private static String nbtElementToString(Tag element) {
        CompoundTag compound;
        if (element instanceof CompoundTag && (compound = (CompoundTag)element).contains("value")) {
            return compound.getStringOr("value", "");
        }
        String raw = element.toString();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }

    private static void pruneMiningSamples(long now) {
        while (!MINED_BLOCK_TIMESTAMPS.isEmpty() && now - MINED_BLOCK_TIMESTAMPS.peekFirst() > 60000L) {
            MINED_BLOCK_TIMESTAMPS.removeFirst();
        }
    }

    private static void pruneValueSamples(long now) {
        MiningHudDataTracker.pruneDeque(CHARGE_TOTAL_SAMPLES, now);
        MiningHudDataTracker.pruneDeque(XP_TOTAL_SAMPLES, now);
        MiningHudDataTracker.pruneDeque(CHARGE_GAIN_SAMPLES, now);
        MiningHudDataTracker.pruneDeque(XP_GAIN_SAMPLES, now);
    }

    private static void pruneDeque(Deque<ValueSample> samples, long now) {
        while (!samples.isEmpty() && now - samples.peekFirst().timestamp() > 60000L) {
            samples.removeFirst();
        }
    }

    private static void resetTransientData() {
        meteorLandingWaypoint = null;
        currentMiningStreak = 0;
        chargeBonusMultiplier = 1.0;
        miningXpBonusMultiplier = 1.0;
        MINED_BLOCK_TIMESTAMPS.clear();
        CHARGE_TOTAL_SAMPLES.clear();
        XP_TOTAL_SAMPLES.clear();
        CHARGE_GAIN_SAMPLES.clear();
        XP_GAIN_SAMPLES.clear();
    }

    private static int parseInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.replace(",", "").trim());
        }
        catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static double parseDouble(String raw) {
        try {
            return Double.parseDouble(raw.replace(",", "").trim());
        }
        catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    private static void captureMeteorLandingWaypoint(String line, long now) {
        String lower = MiningHudDataTracker.normalizeForParsing(line).toLowerCase(Locale.ROOT);
        if (!lower.contains("meteor")) {
            return;
        }
        Matcher coordinateMatcher = METEOR_COORDINATE_PATTERN.matcher(lower);
        if (!coordinateMatcher.find()) {
            return;
        }
        int x = MiningHudDataTracker.parseInt(coordinateMatcher.group(1));
        int y = MiningHudDataTracker.parseInt(coordinateMatcher.group(2));
        int z = MiningHudDataTracker.parseInt(coordinateMatcher.group(3));
        if (x == 0 && y == 0 && z == 0) {
            return;
        }
        meteorLandingWaypoint = new MeteorLandingWaypoint(new BlockPos(x, y, z), now);
    }

    private static String formatDecimal(double value) {
        if (value >= 100.0) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        if (value >= 10.0) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static double getObservedPerMinute(Deque<ValueSample> totalSamples, Deque<ValueSample> gainSamples) {
        double elapsedMinutes;
        double elapsedMinutes2;
        ValueSample first = totalSamples.peekFirst();
        ValueSample last = totalSamples.peekLast();
        if (first != null && last != null && last.timestamp() > first.timestamp() && last.value() >= first.value() && (elapsedMinutes2 = (double)(last.timestamp() - first.timestamp()) / 60000.0) > 0.0) {
            return (last.value() - first.value()) / elapsedMinutes2;
        }
        double summedGains = 0.0;
        ValueSample firstGain = null;
        ValueSample lastGain = null;
        for (ValueSample sample : gainSamples) {
            summedGains += sample.value();
            if (firstGain == null) {
                firstGain = sample;
            }
            lastGain = sample;
        }
        if (summedGains <= 0.0) {
            return 0.0;
        }
        if (firstGain != null && lastGain != null && lastGain.timestamp() > firstGain.timestamp() && (elapsedMinutes = (double)(lastGain.timestamp() - firstGain.timestamp()) / 60000.0) > 0.0) {
            return summedGains / elapsedMinutes;
        }
        return summedGains;
    }

    static {
        chargeBonusMultiplier = 1.0;
        miningXpBonusMultiplier = 1.0;
    }

    @Environment(value=EnvType.CLIENT)
    public record MeteorLandingWaypoint(BlockPos pos, long createdAtMillis) {
    }

    @Environment(value=EnvType.CLIENT)
    private record ValueSample(long timestamp, double value) {
    }

    @Environment(value=EnvType.CLIENT)
    private record SidebarLine(int score, String text) {
    }
}

