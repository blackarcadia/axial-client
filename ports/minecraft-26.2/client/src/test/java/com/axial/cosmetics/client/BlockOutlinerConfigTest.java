package com.axial.cosmetics.client;

import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BlockOutlinerConfigTest {
    @TempDir Path directory;
    @AfterEach void restoreDefaults(){BlockOutlinerConfig.load(directory.resolve("missing.json"));}
    @Test void disabledPreservesMinecraftColorAndThicknessExactly() throws Exception {
        Path file=directory.resolve("settings.json");
        Files.writeString(file,"{\"enabled\":false,\"color\":-65536,\"thickness\":8}");
        BlockOutlinerConfig.load(file);
        for(int color:new int[]{0,0x66000000,0xFFFFFFFF,0xFF123456})assertEquals(color,BlockOutlinerConfig.renderColor(color));
        for(float width:new float[]{0,1,2.5f,9})assertEquals(width,BlockOutlinerConfig.renderThickness(width));
    }
    @Test void enabledSettingsPersistAndDriveRendering() throws Exception {
        Path file=directory.resolve("settings.json");
        Files.writeString(file,"{\"enabled\":true,\"color\":-65536,\"thickness\":4.5}");
        BlockOutlinerConfig.load(file);
        assertTrue(BlockOutlinerConfig.enabled());
        assertEquals(0xFFFF0000,BlockOutlinerConfig.renderColor(0));
        assertEquals(4.5f,BlockOutlinerConfig.renderThickness(1));
        Path saved=directory.resolve("nested/saved.json");
        BlockOutlinerConfig.save(saved);
        BlockOutlinerConfig.load(directory.resolve("missing.json"));
        assertFalse(BlockOutlinerConfig.enabled());
        BlockOutlinerConfig.load(saved);
        assertTrue(BlockOutlinerConfig.enabled());
        assertEquals(4.5f,BlockOutlinerConfig.thickness());
        assertEquals(0xFFFF0000,BlockOutlinerConfig.color());
    }
    @Test void invalidAndMissingFilesRecoverToDisabledDefaults() throws Exception {
        Path file=directory.resolve("broken.json");Files.writeString(file,"not json");
        BlockOutlinerConfig.load(file);assertFalse(BlockOutlinerConfig.enabled());
        assertEquals(2f,BlockOutlinerConfig.thickness());
        assertEquals(new BlockOutlinerConfig.Settings(false,BlockOutlinerConfig.DEFAULT_COLOR,2),BlockOutlinerConfig.parse("{}"));
    }
    @Test void boundsRejectNonFiniteValuesAndPreserveChroma() {
        assertEquals(1,new BlockOutlinerConfig.Settings(true,0,-1).thickness());
        assertEquals(8,new BlockOutlinerConfig.Settings(true,0,100).thickness());
        for(float value:new float[]{Float.NaN,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY})assertEquals(2,new BlockOutlinerConfig.Settings(true,0,value).thickness());
        int chroma=ChromaColor.withChroma(0xFF123456,true);
        assertEquals(chroma,new BlockOutlinerConfig.Settings(true,chroma,3).color());
    }
}
