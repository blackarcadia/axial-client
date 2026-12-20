package org.axial.axialutils.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public final class MiningHudDataTracker {
   private static final Pattern STREAK_PATTERN = Pattern.compile("(?i)(?:mining\\s+streak|streak)\\s*[:>-]?\\s*([0-9][0-9,]*)");
   private static final Pattern CHARGE_BONUS_PATTERN = Pattern.compile(
      "(?i)(?:pickaxe\\s+charge|charge)\\s+(?:bonus|multi(?:plier)?)\\s*[:>-]?\\s*\\+?([0-9]+(?:\\.[0-9]+)?)%"
   );
   private static final Pattern XP_BONUS_PATTERN = Pattern.compile(
      "(?i)(?:mining\\s*xp|xp)\\s+(?:bonus|multi(?:plier)?)\\s*[:>-]?\\s*\\+?([0-9]+(?:\\.[0-9]+)?)%"
   );
   private static final Pattern CHARGE_VALUE_PATTERN = Pattern.compile("(?i)(?:pickaxe\\s+charge|charge|energy)\\s*[:>-]?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)");
   private static final Pattern XP_VALUE_PATTERN = Pattern.compile("(?i)(?:mining\\s*xp|xp)\\s*[:>-]?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)");
   private static final Pattern GAIN_PATTERN = Pattern.compile("(?i)([+]?[0-9][0-9,]*(?:\\.[0-9]+)?)\\s*(pickaxe\\s+charge|charge|energy|mining\\s*xp|xp)");
   private static final Pattern NUMBER_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)");
   private static final Pattern MULTIPLIER_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)x");
   private static final Pattern METEOR_COORDINATE_PATTERN = Pattern.compile("(?<!\\d)(-?\\d{1,6})\\s*[, ]\\s*(-?\\d{1,6})\\s*[, ]\\s*(-?\\d{1,6})(?!\\d)");
   private static final long MINING_SAMPLE_WINDOW_MS = 60000L;
   private static final long METEOR_LANDING_WAYPOINT_TTL_MS = 1200000L;
   private static final Deque<Long> MINED_BLOCK_TIMESTAMPS = new ArrayDeque<>();
   private static final Deque<MiningHudDataTracker.ValueSample> CHARGE_TOTAL_SAMPLES = new ArrayDeque<>();
   private static final Deque<MiningHudDataTracker.ValueSample> XP_TOTAL_SAMPLES = new ArrayDeque<>();
   private static final Deque<MiningHudDataTracker.ValueSample> CHARGE_GAIN_SAMPLES = new ArrayDeque<>();
   private static final Deque<MiningHudDataTracker.ValueSample> XP_GAIN_SAMPLES = new ArrayDeque<>();
   private static MiningHudDataTracker.MeteorLandingWaypoint meteorLandingWaypoint;
   private static int currentMiningStreak;
   private static double chargeBonusMultiplier = 1.0;
   private static double miningXpBonusMultiplier = 1.0;
   private static long lastServerDataMillis;

   private MiningHudDataTracker() {
   }

   public static void tick(MinecraftClient client) {
      if (client.world != null && client.player != null) {
         long now = System.currentTimeMillis();
         pruneMiningSamples(now);
         parseLines(readSidebarLines(client), false);
         refreshHeldItemBonuses(client.player.getMainHandStack());
      } else {
         resetTransientData();
      }
   }

   public static void onChatMessage(Text message) {
      parseLines(List.of(message.getString()), true);
   }

   public static void onOverlayMessage(Text message) {
      parseLines(List.of(message.getString()), true);
   }

   public static void onLocalBlockMined() {
      long now = System.currentTimeMillis();
      MINED_BLOCK_TIMESTAMPS.addLast(now);
      pruneMiningSamples(now);
   }

   public static String getPickaxeChargePerMinuteText(MinecraftClient client) {
      double chargePerMinute = getObservedPerMinute(CHARGE_TOTAL_SAMPLES, CHARGE_GAIN_SAMPLES);
      return chargePerMinute <= 0.0 ? "Charge/min: 0" : "Charge/min: " + formatDecimal(chargePerMinute);
   }

   public static String getMiningXpPerMinuteText(MinecraftClient client) {
      double xpPerMinute = getObservedPerMinute(XP_TOTAL_SAMPLES, XP_GAIN_SAMPLES);
      return xpPerMinute <= 0.0 ? "Mining XP/min: 0" : "Mining XP/min: " + formatDecimal(xpPerMinute);
   }

   public static MiningHudDataTracker.MeteorLandingWaypoint getMeteorLandingWaypoint() {
      if (meteorLandingWaypoint == null) {
         return null;
      } else {
         long now = System.currentTimeMillis();
         if (now - meteorLandingWaypoint.createdAtMillis() > 1200000L) {
            meteorLandingWaypoint = null;
            return null;
         } else {
            return meteorLandingWaypoint;
         }
      }
   }

   private static void refreshHeldItemBonuses(ItemStack stack) {
      double customChargeBonus = findCustomDataDouble(stack, List.of("charge-bonus-percent", "pickaxe-charge-bonus-percent", "charge_bonus_percent"));
      double customXpBonus = findCustomDataDouble(stack, List.of("mining-xp-bonus-percent", "xp-bonus-percent", "mining_xp_bonus_percent"));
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
         String line = rawLine == null ? "" : rawLine.trim();
         if (!line.isEmpty()) {
            Matcher streakMatcher = STREAK_PATTERN.matcher(line);
            if (streakMatcher.find()) {
               currentMiningStreak = parseInt(streakMatcher.group(1));
               lastServerDataMillis = now;
            }

            Matcher chargeBonusMatcher;
            if ((chargeBonusMatcher = CHARGE_BONUS_PATTERN.matcher(line)).find()) {
               chargeBonusMultiplier = 1.0 + parseDouble(chargeBonusMatcher.group(1)) / 100.0;
               lastServerDataMillis = now;
            }

            String[] stringArray = new String[]{"charge", "pickaxe"};
            double genericChargeMultiplier = extractContextMultiplier(line, stringArray);
            if (genericChargeMultiplier > 0.0) {
               chargeBonusMultiplier = genericChargeMultiplier;
               lastServerDataMillis = now;
            }

            Matcher xpBonusMatcher;
            if ((xpBonusMatcher = XP_BONUS_PATTERN.matcher(line)).find()) {
               miningXpBonusMultiplier = 1.0 + parseDouble(xpBonusMatcher.group(1)) / 100.0;
               lastServerDataMillis = now;
            }

            String[] stringArray2 = new String[]{"mining xp", "xp"};
            double genericXpMultiplier = extractContextMultiplier(line, stringArray2);
            if (genericXpMultiplier > 0.0) {
               miningXpBonusMultiplier = genericXpMultiplier;
               lastServerDataMillis = now;
            }

            Matcher chargeValueMatcher;
            if ((chargeValueMatcher = CHARGE_VALUE_PATTERN.matcher(line)).find()) {
               CHARGE_TOTAL_SAMPLES.addLast(new MiningHudDataTracker.ValueSample(now, parseDouble(chargeValueMatcher.group(1))));
               lastServerDataMillis = now;
            }

            Matcher xpValueMatcher;
            if ((xpValueMatcher = XP_VALUE_PATTERN.matcher(line)).find()) {
               XP_TOTAL_SAMPLES.addLast(new MiningHudDataTracker.ValueSample(now, parseDouble(xpValueMatcher.group(1))));
               lastServerDataMillis = now;
            }

            Matcher gainMatcher = GAIN_PATTERN.matcher(line);

            while (gainMatcher.find()) {
               double gain = parseDouble(gainMatcher.group(1));
               if (!(gain <= 0.0)) {
                  String type = gainMatcher.group(2).toLowerCase(Locale.ROOT);
                  if (type.contains("xp")) {
                     XP_GAIN_SAMPLES.addLast(new MiningHudDataTracker.ValueSample(now, gain));
                  } else {
                     CHARGE_GAIN_SAMPLES.addLast(new MiningHudDataTracker.ValueSample(now, gain));
                  }

                  lastServerDataMillis = now;
               }
            }

            if (allowMeteorEventLearning) {
               captureMeteorLandingWaypoint(line, now);
            }
         }
      }

      pruneValueSamples(now);
   }

   private static List<String> readSidebarLines(MinecraftClient client) {
      if (client.world == null) {
         return List.of();
      } else {
         Scoreboard scoreboard = client.world.getScoreboard();
         ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
         if (objective == null) {
            return List.of();
         } else {
            ArrayList<MiningHudDataTracker.SidebarLine> lines = new ArrayList<>();

            for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
               Text display = entry.display() == null ? entry.name() : entry.display();
               lines.add(new MiningHudDataTracker.SidebarLine(entry.value(), display.getString()));
            }

            lines.sort(Comparator.comparingInt(MiningHudDataTracker.SidebarLine::score).reversed());
            ArrayList<String> parsed = new ArrayList<>();
            parsed.add(objective.getDisplayName().getString());

            for (MiningHudDataTracker.SidebarLine line : lines) {
               parsed.add(line.text());
            }

            return parsed;
         }
      }
   }

   private static double extractContextMultiplier(String line, String... keywords) {
      String lower = line.toLowerCase(Locale.ROOT);
      boolean matchesKeyword = false;

      for (String keyword : keywords) {
         if (lower.contains(keyword.toLowerCase(Locale.ROOT))) {
            matchesKeyword = true;
            break;
         }
      }

      if (!matchesKeyword) {
         return 0.0;
      } else {
         Matcher percentMatcher = NUMBER_PATTERN.matcher(lower.replace(",", ""));
         if (lower.contains("%") && percentMatcher.find()) {
            return 1.0 + parseDouble(percentMatcher.group(1)) / 100.0;
         } else {
            Matcher multiplierMatcher = MULTIPLIER_PATTERN.matcher(lower.replace(",", ""));
            return multiplierMatcher.find() ? parseDouble(multiplierMatcher.group(1)) : 0.0;
         }
      }
   }

   private static String normalizeForParsing(String line) {
      return line.replace(' ', ' ')
         .replaceAll("\\u00a7.", "")
         .replaceAll("(?i)hours?", "h")
         .replaceAll("(?i)minutes?", "m")
         .replaceAll("(?i)seconds?", "s")
         .replaceAll("(?i)mins?", "m")
         .replaceAll("(?i)secs?", "s");
   }

   private static double findCustomDataDouble(ItemStack stack, List<String> suffixes) {
      NbtComponent customData = (NbtComponent)stack.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      return customData != null && !customData.isEmpty() ? findDoubleBySuffix(customData.copyNbt(), suffixes) : 0.0;
   }

   private static double findDoubleBySuffix(NbtCompound compound, List<String> suffixes) {
      for (Entry entry : com.axial.compat.Nbt.entries(compound)) {
         String key = ((String)entry.getKey()).toLowerCase(Locale.ROOT);

         for (String string : suffixes) {
            if (key.endsWith(string.toLowerCase(Locale.ROOT))) {
               return parseDouble(nbtElementToString((NbtElement)entry.getValue()));
            }
         }

         Object v = entry.getValue();
         NbtCompound nested;
         double d;
         if (v instanceof NbtCompound && (d = findDoubleBySuffix(nested = (NbtCompound)v, suffixes)) > 0.0) {
            return d;
         }
      }

      return 0.0;
   }

   private static String nbtElementToString(NbtElement element) {
      NbtCompound compound;
      if (element instanceof NbtCompound && (compound = (NbtCompound)element).contains("value")) {
         return compound.getString("value");
      } else {
         String raw = element.toString();
         return raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"") ? raw.substring(1, raw.length() - 1) : raw;
      }
   }

   private static void pruneMiningSamples(long now) {
      while (!MINED_BLOCK_TIMESTAMPS.isEmpty() && now - MINED_BLOCK_TIMESTAMPS.peekFirst() > 60000L) {
         MINED_BLOCK_TIMESTAMPS.removeFirst();
      }
   }

   private static void pruneValueSamples(long now) {
      pruneDeque(CHARGE_TOTAL_SAMPLES, now);
      pruneDeque(XP_TOTAL_SAMPLES, now);
      pruneDeque(CHARGE_GAIN_SAMPLES, now);
      pruneDeque(XP_GAIN_SAMPLES, now);
   }

   private static void pruneDeque(Deque<MiningHudDataTracker.ValueSample> samples, long now) {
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
      if (raw != null && !raw.isBlank()) {
         try {
            return Integer.parseInt(raw.replace(",", "").trim());
         } catch (NumberFormatException var2) {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private static double parseDouble(String raw) {
      try {
         return Double.parseDouble(raw.replace(",", "").trim());
      } catch (NumberFormatException var2) {
         return 0.0;
      }
   }

   private static void captureMeteorLandingWaypoint(String line, long now) {
      String lower = normalizeForParsing(line).toLowerCase(Locale.ROOT);
      if (lower.contains("meteor")) {
         Matcher coordinateMatcher = METEOR_COORDINATE_PATTERN.matcher(lower);
         if (coordinateMatcher.find()) {
            int x = parseInt(coordinateMatcher.group(1));
            int y = parseInt(coordinateMatcher.group(2));
            int z = parseInt(coordinateMatcher.group(3));
            if (x != 0 || y != 0 || z != 0) {
               meteorLandingWaypoint = new MiningHudDataTracker.MeteorLandingWaypoint(new BlockPos(x, y, z), now);
            }
         }
      }
   }

   private static String formatDecimal(double value) {
      if (value >= 100.0) {
         return String.format(Locale.ROOT, "%.0f", value);
      } else {
         return value >= 10.0 ? String.format(Locale.ROOT, "%.1f", value) : String.format(Locale.ROOT, "%.2f", value);
      }
   }

   private static double getObservedPerMinute(Deque<MiningHudDataTracker.ValueSample> totalSamples, Deque<MiningHudDataTracker.ValueSample> gainSamples) {
      MiningHudDataTracker.ValueSample first = totalSamples.peekFirst();
      MiningHudDataTracker.ValueSample last = totalSamples.peekLast();
      double elapsedMinutes2;
      if (first != null
         && last != null
         && last.timestamp() > first.timestamp()
         && last.value() >= first.value()
         && (elapsedMinutes2 = (last.timestamp() - first.timestamp()) / 60000.0) > 0.0) {
         return (last.value() - first.value()) / elapsedMinutes2;
      } else {
         double summedGains = 0.0;
         MiningHudDataTracker.ValueSample firstGain = null;
         MiningHudDataTracker.ValueSample lastGain = null;

         for (MiningHudDataTracker.ValueSample sample : gainSamples) {
            summedGains += sample.value();
            if (firstGain == null) {
               firstGain = sample;
            }

            lastGain = sample;
         }

         if (summedGains <= 0.0) {
            return 0.0;
         } else {
            double elapsedMinutes;
            return firstGain != null
                  && lastGain != null
                  && lastGain.timestamp() > firstGain.timestamp()
                  && (elapsedMinutes = (lastGain.timestamp() - firstGain.timestamp()) / 60000.0) > 0.0
               ? summedGains / elapsedMinutes
               : summedGains;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public record MeteorLandingWaypoint(BlockPos pos, long createdAtMillis) {
   }

   @Environment(EnvType.CLIENT)
   private record SidebarLine(int score, String text) {
   }

   @Environment(EnvType.CLIENT)
   private record ValueSample(long timestamp, double value) {
   }
}
