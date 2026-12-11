package com.axial.cosmetics.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

/** Independent cosmetic selections per account; vanilla cape settings remain untouched. */
public final class WardrobePreferences {
    private static final Properties selections=new Properties();
    private static boolean loaded;
    private WardrobePreferences() { }

    private static void load() {
        if(loaded)return;
        loaded=true;
        var directory=FabricLoader.getInstance().getConfigDir();
        var path=directory.resolve("axial-wardrobe.properties");
        try {
            if(Files.exists(path))try(var reader=Files.newBufferedReader(path)){selections.load(reader);}
            // Preserve the owner's previous on/off preference during migration.
            String owner=CreatorCosmetics.OWNER.toString();
            var legacy=directory.resolve("axial-wardrobe-cape.txt");
            if(!selections.containsKey(owner)&&Files.exists(legacy))
                selections.setProperty(owner,Files.readString(legacy).trim().equals("hidden")?"minecraft":"gold_owner");
        } catch(IOException|IllegalArgumentException ex) {
            org.slf4j.LoggerFactory.getLogger(WardrobePreferences.class).warn("Could not read wardrobe preferences",ex);
        }
    }
    static WardrobeCape selection(Properties values,UUID uuid) {
        if(uuid==null)return null;
        String id=values.getProperty(uuid.toString());
        if("minecraft".equals(id))return null;
        WardrobeCape selected=WardrobeCape.fromId(id);
        return selected!=null&&selected.ownedBy(uuid)?selected:WardrobeCape.defaultFor(uuid);
    }
    static WardrobeCape current() {
        load();return selection(selections,MinecraftClient.getInstance().getSession().getUuidOrNull());
    }
    static WardrobeCape nextSelection(WardrobeCape equipped,WardrobeCape clicked) {
        return equipped==clicked?null:clicked;
    }
    static void toggle(WardrobeCape cape) throws IOException {
        if(!WardrobeAccess.allowed())return;
        UUID account=MinecraftClient.getInstance().getSession().getUuidOrNull();
        if(!cape.ownedBy(account))return;
        load();persist(capeToggle(selections,account,cape));
    }
    static Properties capeToggle(Properties values,UUID uuid,WardrobeCape clicked) {
        var updated=new Properties();updated.putAll(values);
        if(uuid==null||clicked==null||!clicked.ownedBy(uuid))return updated;
        var accessories=accessorySelections(values,uuid);
        var compatible=accessories.stream().filter(item->!CapeObstruction.wardrobeBlocks(java.util.List.of(item))).toList();
        boolean blocked=compatible.size()!=accessories.size();
        // Clicking the currently selected but hidden cape restores it instead of toggling it off.
        var selected=blocked?clicked:nextSelection(selection(values,uuid),clicked);
        updated.setProperty(uuid.toString(),selected==null?"minecraft":selected.id);
        if(selected!=null&&blocked)writeAccessories(updated,uuid,compatible);
        return updated;
    }
    static WardrobeAura auraSelection(Properties values,UUID uuid) {
        if(uuid==null)return null;
        String id=values.getProperty(uuid+".aura");
        if("none".equals(id))return null;
        WardrobeAura aura=WardrobeAura.fromId(id);
        return aura!=null&&aura.ownedBy(uuid)?aura:WardrobeAura.defaultFor(uuid);
    }
    static WardrobeAura currentAura() {
        load();return auraSelection(selections,MinecraftClient.getInstance().getSession().getUuidOrNull());
    }
    static void toggle(WardrobeAura aura) throws IOException {
        if(!WardrobeAccess.allowed())return;
        UUID account=MinecraftClient.getInstance().getSession().getUuidOrNull();
        if(!aura.ownedBy(account))return;
        var updated=new Properties();updated.putAll(selections);
        updated.setProperty(account+".aura",currentAura()==aura?"none":aura.id);
        persist(updated);
    }
    static WardrobeAura auraFor(UUID player) {
        var recorded=CosmeticReplay.loadout(player);if(recorded!=null)return WardrobeAura.fromId(recorded.aura());
        UUID account=MinecraftClient.getInstance().getSession().getUuidOrNull();
        WardrobeAura aura=player.equals(account)?currentAura():EmoteRelay.remoteAura(player,WardrobeAura.defaultFor(player));
        return aura!=null&&aura.ownedBy(player)?aura:null;
    }
    static java.util.List<WardrobeAccessory> accessorySelections(Properties values,UUID uuid){
        if(uuid==null)return java.util.List.of();
        String stored=values.getProperty(uuid+".accessories",values.getProperty(uuid+".accessory","none"));
        return grantedAccessories(java.util.Arrays.asList(stored.split(",",-1)),uuid);
    }
    static java.util.List<WardrobeAccessory> grantedAccessories(java.util.List<String> ids,UUID uuid){
        if(uuid==null||ids.size()>16)return java.util.List.of();
        var items=ids.stream().map(WardrobeAccessory::fromId).filter(java.util.Objects::nonNull).filter(item->item.ownedBy(uuid)).toList();
        return CosmeticLoadout.compatible(items,item->item.slots);
    }
    static WardrobeAccessory accessorySelection(Properties values,UUID uuid){return accessorySelections(values,uuid).stream().findFirst().orElse(null);}
    static java.util.List<WardrobeAccessory> currentAccessories(){load();return accessorySelections(selections,MinecraftClient.getInstance().getSession().getUuidOrNull());}
    static Properties accessoryToggle(Properties values,UUID uuid,WardrobeAccessory accessory){
        var updated=new Properties();updated.putAll(values);
        if(uuid==null||!accessory.ownedBy(uuid))return updated;
        var items=CosmeticLoadout.toggle(accessorySelections(values,uuid),accessory,item->item.slots);
        writeAccessories(updated,uuid,items);
        return updated;
    }
    private static void writeAccessories(Properties updated,UUID uuid,java.util.List<WardrobeAccessory> items) {
        updated.setProperty(uuid+".accessories",items.isEmpty()?"none":items.stream().map(item->item.id).collect(java.util.stream.Collectors.joining(",")));
        // Retain a single-item hint for older versions without letting it override the new loadout.
        updated.setProperty(uuid+".accessory",items.isEmpty()?"none":items.getFirst().id);
    }
    static void toggle(WardrobeAccessory accessory)throws IOException{
        if(!WardrobeAccess.allowed())return;
        var uuid=MinecraftClient.getInstance().getSession().getUuidOrNull();if(!accessory.ownedBy(uuid))return;
        load();persist(accessoryToggle(selections,uuid,accessory));
    }
    static java.util.List<WardrobeAccessory> accessoriesFor(UUID uuid){
        if(uuid==null)return java.util.List.of();
        var recorded=CosmeticReplay.loadout(uuid);
        if(recorded!=null)return CosmeticReplay.accessories(recorded);
        var account=MinecraftClient.getInstance().getSession().getUuidOrNull();
        return uuid.equals(account)?currentAccessories():grantedAccessories(EmoteRelay.remoteAccessories(uuid),uuid);
    }
    private static void persist(Properties updated) throws IOException {
        var directory=FabricLoader.getInstance().getConfigDir();Files.createDirectories(directory);
        var temporary=Files.createTempFile(directory,"axial-wardrobe-",".tmp");
        try {
            try(var writer=Files.newBufferedWriter(temporary)){updated.store(writer,"Equipped Axial cosmetics by Minecraft UUID");}
            Files.move(temporary,directory.resolve("axial-wardrobe.properties"),StandardCopyOption.REPLACE_EXISTING);
            selections.clear();selections.putAll(updated);
            CosmeticReplay.captureNow();
        } finally {Files.deleteIfExists(temporary);}
    }
    public static net.minecraft.entity.player.SkinTextures applyCape(UUID uuid,net.minecraft.entity.player.SkinTextures original,float age) {
        var recorded=CosmeticReplay.loadout(uuid);
        if(recorded!=null)return CosmeticReplay.cape(recorded,original,age);
        UUID account=MinecraftClient.getInstance().getSession().getUuidOrNull();
        WardrobeCape cape=uuid.equals(account)&&WardrobeAccess.allowed()?current():WardrobeCape.defaultFor(uuid);
        return cape==null?original:cape.apply(uuid,original,age);
    }
}
