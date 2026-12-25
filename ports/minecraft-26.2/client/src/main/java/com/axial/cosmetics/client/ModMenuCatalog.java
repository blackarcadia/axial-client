package com.axial.cosmetics.client;

import org.axial.axialutils.client.AxialConfigManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Bridges the bundled menu and its injected entries without replacing their settings actions. */
final class ModMenuCatalog {
    private ModMenuCatalog() {}

    static boolean isMain(Screen screen) throws ReflectiveOperationException {
        return "MAIN".equals(field(screen, "mode").toString());
    }
    static boolean isOptions(Screen screen) throws ReflectiveOperationException {
        return "OPTIONS".equals(field(screen,"mode").toString());
    }

    static Screen parent(Screen screen) throws ReflectiveOperationException { return (Screen)field(screen,"parent"); }

    static Screen child(Screen backend,Screen parent,String name) {
        try {
            Class<?> modeClass=field(backend,"mode").getClass();
            Field value=modeClass.getDeclaredField(name);
            value.setAccessible(true);
            var constructor=backend.getClass().getDeclaredConstructor(Screen.class,modeClass);
            constructor.setAccessible(true);
            return (Screen)constructor.newInstance(parent,value.get(null));
        } catch(ReflectiveOperationException ex) { throw new IllegalStateException("Could not open "+name,ex); }
    }

    static List<ModMenuEntry> read(Screen backend) throws ReflectiveOperationException {
        List<ModMenuEntry> entries = new ArrayList<>();
        for (Object tile : (List<?>) field(backend, "tiles")) {
            String label = (String) field(tile, "label");
            Runnable action = (Runnable) field(tile, "action");
            if (action == null) continue; // Upstream placeholders are not usable mods.
            String title = title(label);
            String flag = switch (label) {
                case "HUD" -> "hudEnabled";
                case "SATCHEL HELPER" -> "showSatchelsHud";
                case "CPS" -> "showCps";
                case "ARMOR HUD" -> "showArmorHud";
                case "TITLE OVERLAY" -> "titleOverlayEnabled";
                default -> null;
            };
            BooleanSupplier enabled = null;
            Runnable toggle = null, configure = action;
            if (flag != null) {
                Field configFlag = AxialConfigManager.get().getClass().getField(flag);
                enabled = () -> readFlag(configFlag);
                toggle = () -> {
                    try { configFlag.set(AxialConfigManager.get(), !readFlag(configFlag)); }
                    catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
                    AxialConfigManager.save();
                };
            } else if (List.of("FULL BRIGHT", "SMART MINING", "CONTRABAND", "SCOREBOARD", "WORLD BORDER").contains(label)) {
                Object supplier = field(tile, "accentGetter");
                if (supplier != null) {
                    Method get = supplier.getClass().getDeclaredMethod("getAsBoolean");
                    get.setAccessible(true);
                    enabled = () -> invokeBoolean(get, supplier);
                    toggle = action; // Retain the original toggle's side effects and persistence.
                    configure = null;
                }
            } else {
                switch (label) {
                    case "CROSSHAIR" -> {
                        enabled = () -> CrosshairConfigManager.get().enabled;
                        toggle = () -> { CrosshairConfigManager.get().enabled = !CrosshairConfigManager.get().enabled; CrosshairConfigManager.save(); };
                    }
                    case "CHUNK BORDERS" -> {
                        enabled = ChunkBordersConfig::enabled;
                        toggle = () -> ChunkBordersConfig.setEnabled(!ChunkBordersConfig.enabled(), Minecraft.getInstance());
                    }
                    case "COMPASS" -> { enabled = CompassConfig::isEnabled; toggle = CompassConfig::toggle; }
                    case "MINIMAP" -> { enabled = MinimapConfig::isEnabled; toggle = MinimapConfig::toggle; }
                    case "POTIONS HUD" -> { enabled = PotionsHudConfig::isEnabled; toggle = PotionsHudConfig::toggle; }
                    default -> { /* Configuration tools have a gear, without a fictional on/off state. */ }
                }
            }
            entries.add(new ModMenuEntry(title, description(label), category(label), icon(label), enabled, toggle, configure));
        }
        addMapEntriesIfMissing(entries,backend);
        addCrosshairEntryIfMissing(entries,backend);
        addVisualSettingsEntriesIfMissing(entries,backend);
        entries.add(new ModMenuEntry("Hit Vignette", "Show a coloured screen vignette after damage below half health",ModMenuEntry.Category.VISUALS,
                "hit_vignette",HitVignetteConfig::enabled,HitVignetteConfig::toggle,
                () -> ModFeatureSettings.open("HIT VIGNETTE",Minecraft.getInstance().gui.screen(),backend)));
        entries.add(new ModMenuEntry("Block Outliner", "Customize the targeted block outline colour and thickness",ModMenuEntry.Category.VISUALS,
                "block_outliner",BlockOutlinerConfig::enabled,BlockOutlinerConfig::toggle,
                () -> ModFeatureSettings.open("BLOCK OUTLINER",Minecraft.getInstance().gui.screen(),backend)));
        entries.add(new ModMenuEntry("Boss Bars", "Show, hide and customize individual boss bars",ModMenuEntry.Category.HUD,
                "boss_bars",BossBarHudConfig::enabled,BossBarHudConfig::toggle,
                () -> ModFeatureSettings.open("BOSS BARS",Minecraft.getInstance().gui.screen(),backend)));
        entries.add(new ModMenuEntry("Keystrokes", "Keyboard and mouse inputs",ModMenuEntry.Category.HUD,
                "keystrokes",KeystrokesConfig::enabled,KeystrokesConfig::toggle,
                () -> ModFeatureSettings.open("KEYSTROKES",Minecraft.getInstance().gui.screen(),backend)));
        entries.add(new ModMenuEntry("Cooldowns", "Pet and combat timers", ModMenuEntry.Category.HUD,
                "cooldowns", CooldownsConfig::enabled, CooldownsConfig::toggle,
                () -> ModFeatureSettings.open("COOLDOWNS",Minecraft.getInstance().gui.screen(),backend)));
        entries.add(new ModMenuEntry("Gangs", "Server gangs and rankings",ModMenuEntry.Category.WORLD,"gangs",null,null,()->{
            var client=Minecraft.getInstance();client.gui.setScreen(new GangsScreen(client.gui.screen()));
        }));
        entries.add(new ModMenuEntry("Enchantments", "Server enchantment guide", ModMenuEntry.Category.MINING,
                "enchantments", null, null, () -> {
                    var client=Minecraft.getInstance();client.gui.setScreen(new EnchantmentsScreen(client.gui.screen()));
                }));
        entries.add(new ModMenuEntry("Litematica", "Load schematics and manage placements", ModMenuEntry.Category.WORLD,
                "chunk_borders", null, null,
                () -> LitematicaMenu.open(Minecraft.getInstance().gui.screen())));
        if(DeveloperAccess.allowed()) {
        entries.add(new ModMenuEntry("NPC Emotes", "Assign emotes to NPC actors and record them in replays",ModMenuEntry.Category.WORLD,
                "emotes",null,null,()->{var client=Minecraft.getInstance();client.gui.setScreen(new NpcEmoteDirectorScreen(client.gui.screen()));}));
        entries.add(new ModMenuEntry("Replay Mod", ReplayRecordingConfig.description(), ModMenuEntry.Category.WORLD,
                "replay_mod", ReplayRecordingConfig::enabled, ReplayRecordingConfig::toggle, () -> ReplayMenu.open(Minecraft.getInstance().gui.screen())));
        }
        entries.add(new ModMenuEntry("Hit Indicators", "Animated red markers for your confirmed hits", ModMenuEntry.Category.VISUALS,
                "crosshair", HitIndicatorsConfig::enabled, () -> HitIndicatorsConfig.setEnabled(!HitIndicatorsConfig.enabled()), null));
        entries.add(new ModMenuEntry("Polls", "Community votes and a movable countdown HUD", ModMenuEntry.Category.HUD,
                "quick_forums", PollsConfig::enabled, PollsConfig::toggle,
                () -> {var client=Minecraft.getInstance();client.gui.setScreen(new PollsScreen(client.gui.screen()));}));
        return List.copyOf(entries);
    }

    // The bundled tile anchors differ from 1.21.11; map tools must not depend on them.
    static void addMapEntriesIfMissing(List<ModMenuEntry> entries, Screen backend) {
        entries.removeIf(entry -> entry.title().equalsIgnoreCase("Waypoint Settings"));
        if(entries.stream().noneMatch(entry -> entry.title().equalsIgnoreCase("Minimap"))) {
            entries.add(new ModMenuEntry("Minimap",description("MINIMAP"),category("MINIMAP"),icon("MINIMAP"),
                    MinimapConfig::isEnabled,MinimapConfig::toggle,
                    () -> ModFeatureSettings.open("MINIMAP",Minecraft.getInstance().gui.screen(),backend)));
        }
        if(entries.stream().noneMatch(entry -> entry.title().equalsIgnoreCase("Waypoints"))) {
            entries.add(new ModMenuEntry("Waypoints",description("WAYPOINTS"),category("WAYPOINTS"),icon("WAYPOINTS"),
                    null,null,() -> ModFeatureSettings.open("WAYPOINTS",Minecraft.getInstance().gui.screen(),backend)));
        }
    }

    // These settings must remain reachable even when the legacy tile layout lacks its anchor.
    static void addVisualSettingsEntriesIfMissing(List<ModMenuEntry> entries, Screen backend) {
        if (entries.stream().noneMatch(entry -> entry.title().equalsIgnoreCase("Item Scaler"))) {
            entries.add(new ModMenuEntry("Item Scaler", description("ITEM SCALER"), category("ITEM SCALER"), icon("ITEM SCALER"),
                    null, null, () -> ModFeatureSettings.open("ITEM SCALER", Minecraft.getInstance().gui.screen(), backend)));
        }
        if (entries.stream().noneMatch(entry -> entry.title().equalsIgnoreCase("Title Overlay"))) {
            entries.add(new ModMenuEntry("Title Overlay", description("TITLE OVERLAY"), category("TITLE OVERLAY"), icon("TITLE OVERLAY"),
                    () -> AxialConfigManager.get().titleOverlayEnabled,
                    () -> {
                        var config = AxialConfigManager.get();
                        config.titleOverlayEnabled = !config.titleOverlayEnabled;
                        AxialConfigManager.save();
                    },
                    () -> ModFeatureSettings.open("TITLE OVERLAY", Minecraft.getInstance().gui.screen(), backend)));
        }
    }

    // The legacy button injection can skip insertion when its layout anchor is absent.
    // Keep the native editor reachable independently of the upstream tile layout.
    static void addCrosshairEntryIfMissing(List<ModMenuEntry> entries,Screen backend) {
        if (entries.stream().anyMatch(entry -> entry.title().equalsIgnoreCase("Crosshair"))) return;
        entries.add(new ModMenuEntry("Crosshair",description("CROSSHAIR"),category("CROSSHAIR"),icon("CROSSHAIR"),
                () -> CrosshairConfigManager.get().enabled,
                () -> { CrosshairConfigManager.get().enabled = !CrosshairConfigManager.get().enabled; CrosshairConfigManager.save(); },
                () -> ModFeatureSettings.open("CROSSHAIR",Minecraft.getInstance().gui.screen(),backend)));
    }

    static void openMode(Screen backend, String name) {
        try {
            Class<?> modeClass = field(backend, "mode").getClass();
            Field value = modeClass.getDeclaredField(name);
            value.setAccessible(true);
            Object mode = value.get(null);
            Method open = backend.getClass().getDeclaredMethod("openMode", modeClass);
            open.setAccessible(true);
            open.invoke(backend, mode);
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException("Could not open " + name, ex); }
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static boolean readFlag(Field field) {
        try { return Boolean.TRUE.equals(field.get(AxialConfigManager.get())); }
        catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
    }

    private static boolean invokeBoolean(Method method, Object target) {
        try { return Boolean.TRUE.equals(method.invoke(target)); }
        catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }

    private static String title(String label) {
        return switch (label) {
            case "HUD", "CPS", "ARMOR HUD", "POTIONS HUD" -> label.equals("HUD") || label.equals("CPS") ? label
                    : label.equals("ARMOR HUD") ? "Armor HUD" : "Potions HUD";
            default -> {
                var words = label.toLowerCase(Locale.ROOT).split(" ");
                for (int i = 0; i < words.length; i++) if (!words[i].isEmpty()) words[i] = Character.toUpperCase(words[i].charAt(0)) + words[i].substring(1);
                yield String.join(" ", words);
            }
        };
    }

    private static ModMenuEntry.Category category(String label) {
        return switch (label) {
            case "HUD", "SATCHEL HELPER", "CPS", "ARMOR HUD", "POTIONS HUD", "SCOREBOARD", "COMPASS" -> ModMenuEntry.Category.HUD;
            case "SMART MINING", "CONTRABAND" -> ModMenuEntry.Category.MINING;
            case "FULL BRIGHT", "TITLE OVERLAY", "ITEM SCALER", "CROSSHAIR" -> ModMenuEntry.Category.VISUALS;
            default -> ModMenuEntry.Category.WORLD;
        };
    }

    private static String icon(String label) {
        return switch (label) {
            case "HUD" -> "monitor"; case "SATCHEL HELPER" -> "backpack";
            case "FULL BRIGHT" -> "sun"; case "SMART MINING" -> "pickaxe";
            case "CPS" -> "cps"; case "ARMOR HUD" -> "shirt";
            case "CONTRABAND" -> "contraband"; case "SCOREBOARD" -> "chart";
            case "CROSSHAIR" -> "crosshair"; case "COMPASS" -> "compass";
            case "POTIONS HUD" -> "potion"; case "MINIMAP" -> "map"; case "WAYPOINTS" -> "waypoints";
            case "ITEM SCALER" -> "scale"; case "TITLE OVERLAY" -> "title_overlay";
            case "WORLD BORDER" -> "world_border";
            case "CHUNK BORDERS" -> "chunk_borders";
            default -> "globe";
        };
    }

    private static String description(String label) {
        return switch (label) {
            case "HUD" -> "On-screen information"; case "SATCHEL HELPER" -> "Ore satchel information";
            case "FULL BRIGHT" -> "Brighten dark areas"; case "SMART MINING" -> "Hide players when mining";
            case "CPS" -> "Clicks per second"; case "ARMOR HUD" -> "Armor and durability";
            case "CONTRABAND" -> "Contraband highlights"; case "SCOREBOARD" -> "Scoreboard display";
            case "WORLD BORDER" -> "World boundary display"; case "CHUNK BORDERS" -> "Show chunk boundaries";
            case "CROSSHAIR" -> "Aim style and appearance"; case "ITEM SCALER" -> "Held item scale";
            case "COMPASS" -> "Direction at a glance"; case "MINIMAP" -> "Your surroundings";
            case "WAYPOINTS" -> "Saved world locations"; case "POTIONS HUD" -> "Active potion effects";
            case "TITLE OVERLAY" -> "Overlay appearance"; default -> "Open mod settings";
        };
    }
}
