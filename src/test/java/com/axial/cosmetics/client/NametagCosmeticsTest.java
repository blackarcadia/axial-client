package com.axial.cosmetics.client;

import com.axial.cosmetics.data.CosmeticSlot;
import java.util.*;
import net.minecraft.text.Text;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NametagCosmeticsTest {
    @Test void suffixDoesNotMutateTheOriginalNameOrServerFormatting() {
        var original=Text.literal("[VIP] Player").styled(s->s.withColor(0xFFAA00).withBold(true));
        var decorated=NametagCosmetics.append(original);
        assertEquals("[VIP] Player",original.getString());
        assertEquals("[VIP] Player \ue100",decorated.getString());
        assertEquals(original.getStyle(),decorated.getStyle());
        var glyph=decorated.getSiblings().getLast();
        assertEquals(0xFFFFFF,glyph.getStyle().getColor().getRgb());
        assertFalse(glyph.getStyle().isBold());
        assertFalse(glyph.getStyle().isObfuscated());
    }
    @Test void bitmapGlyphFitsTheMinecraftFontAtlas() throws Exception {
        try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/nametags/christmas_tree.png")) {
            assertNotNull(stream);
            var image=javax.imageio.ImageIO.read(stream);
            assertTrue(image.getWidth()<=256 && image.getHeight()<=256);
            assertTrue(image.getColorModel().hasAlpha());
        }
        try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/font/nametags.json")) {
            assertNotNull(stream);
            var font=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream)).getAsJsonObject();
            var bitmap=font.getAsJsonArray("providers").get(0).getAsJsonObject();
            assertEquals("axial_cosmetics:nametags/christmas_tree.png",bitmap.get("file").getAsString());
            assertEquals("\ue100",bitmap.getAsJsonArray("chars").get(0).getAsString());
            assertEquals(10,bitmap.get("height").getAsInt());
        }
    }
    @Test void allNametagsUseDistinctGlyphsAndReplaceOnlyTheNametagSlot() throws Exception {
        var tags=List.of(WardrobeAccessory.CHRISTMAS_TREE,WardrobeAccessory.SNOWBALL,WardrobeAccessory.ARCADE,WardrobeAccessory.HEART,WardrobeAccessory.SHERIF);
        var glyphs=new HashSet<String>();
        var uuid=UUID.fromString("12345678-1234-4234-8234-123456789012");
        var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
        try {
            var owned=new HashSet<String>();tags.forEach(tag->owned.add(tag.id));owned.add("ufo");
            field.set(null,Map.of(uuid,owned));
            var values=new Properties();values.setProperty(uuid+".accessories","ufo,christmas_tree");
            for(var tag:tags) {
                assertTrue(glyphs.add(NametagCosmetics.glyph(tag)));
                assertEquals("Player "+NametagCosmetics.glyph(tag),NametagCosmetics.append(Text.literal("Player"),tag).getString());
                assertEquals(Set.of(CosmeticSlot.NAMETAG),tag.slots);
                values.setProperty(uuid+".accessories","ufo");
                values=WardrobePreferences.accessoryToggle(values,uuid,tag);
                assertEquals(List.of(WardrobeAccessory.UFO,tag),WardrobePreferences.accessorySelections(values,uuid));
                var next=tags.get((tags.indexOf(tag)+1)%tags.size());
                var replaced=WardrobePreferences.accessoryToggle(values,uuid,next);
                assertEquals(List.of(WardrobeAccessory.UFO,next),WardrobePreferences.accessorySelections(replaced,uuid));
                try(var stream=getClass().getResourceAsStream("/assets/axial_cosmetics/textures/nametags/"+tag.id+".png")) {
                    assertNotNull(stream);var image=javax.imageio.ImageIO.read(stream);
                    assertTrue(image.getWidth()<=256&&image.getHeight()<=256);
                    assertTrue(image.getColorModel().hasAlpha());
                    assertEquals(0,image.getRGB(0,0)>>>24);
                }
            }
            assertEquals(5,WardrobeItem.owned(uuid,WardrobeCategory.NAMETAGS).size());
        } finally {field.set(null,previous);}
    }
    @Test void grantSelectionAndNametagSlotRemainIndependentOfPetAndHat() throws Exception {
        var uuid=UUID.fromString("12345678-1234-4234-8234-123456789012");
        var field=CosmeticAssignments.class.getDeclaredField("grants");field.setAccessible(true);var previous=field.get(null);
        try {
            field.set(null,Map.of(uuid,Set.of("christmas_tree","ufo","cowboy_hat")));
            var values=new Properties();values.setProperty(uuid+".accessories","ufo,cowboy_hat");
            var updated=WardrobePreferences.accessoryToggle(values,uuid,WardrobeAccessory.CHRISTMAS_TREE);
            assertEquals(List.of(WardrobeAccessory.UFO,WardrobeAccessory.COWBOY_HAT,WardrobeAccessory.CHRISTMAS_TREE),WardrobePreferences.accessorySelections(updated,uuid));
            assertEquals(Set.of(CosmeticSlot.NAMETAG),WardrobeAccessory.CHRISTMAS_TREE.slots);
            assertEquals(List.of(WardrobeItem.of(WardrobeAccessory.CHRISTMAS_TREE)),WardrobeItem.owned(uuid,WardrobeCategory.NAMETAGS));
            assertFalse(WardrobeItem.owned(uuid,WardrobeCategory.OUTFITS).contains(WardrobeItem.of(WardrobeAccessory.CHRISTMAS_TREE)));
            field.set(null,Map.of(uuid,Set.of("ufo","cowboy_hat")));
            assertEquals(List.of(WardrobeAccessory.UFO,WardrobeAccessory.COWBOY_HAT),WardrobePreferences.accessorySelections(updated,uuid));
        } finally {field.set(null,previous);}
    }
}
