package com.axial.cosmetics.client;

import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BossBarHudConfigTest {
 @TempDir Path dir;
 @Test void barsStartInVanillaRowsAndMoveIndependentlyAcrossRestarts(){
  var file=dir.resolve("bars.json");BossBarHudConfig.load(file);
  assertEquals(new HudSnap.Box(229,3,182,14),BossBarHudConfig.bounds(0,80,640,360));
  assertEquals(new HudSnap.Box(229,22,182,14),BossBarHudConfig.bounds(1,80,640,360));
  BossBarHudConfig.setPosition(0,30,80);BossBarHudConfig.setPosition(1,400,180);BossBarHudConfig.save(file);BossBarHudConfig.load(file);
  assertEquals(new HudSnap.Box(30,80,182,14),BossBarHudConfig.bounds(0,80,640,360));
  assertEquals(new HudSnap.Box(400,180,182,14),BossBarHudConfig.bounds(1,80,640,360));
  assertEquals(41,BossBarHudConfig.bounds(2,80,640,360).y());
 }
 @Test void longNamesAndResizingKeepTheBarAndTitleTogetherWithoutLosingSavedPosition(){
  BossBarHudConfig.load(dir.resolve("empty.json"));BossBarHudConfig.setPosition(0,450,280);
  var small=BossBarHudConfig.bounds(0,250,320,200);assertEquals(new HudSnap.Box(70,186,250,14),small);
  assertTrue(small.contains(100,190));assertFalse(small.contains(100,200));
  var large=BossBarHudConfig.bounds(0,250,1000,600);assertEquals(new HudSnap.Box(450,280,250,14),large);
 }
 @Test void malformedSettingsFallBackToDefaultRows()throws Exception {
  var file=dir.resolve("invalid.json");
  for(String json:new String[]{"null","{bad","{\"x\":{}}","{\"0\":{\"x\":-1,\"y\":50}}"}){
   Files.writeString(file,json);BossBarHudConfig.load(file);assertEquals(229,BossBarHudConfig.bounds(0,80,640,360).x());
  }
 }
 @Test void profilesIncludeTheBossBarPositionFile(){assertTrue(ProfileStore.FILES.contains("axial-cosmetics-boss-bars.json"));}
 @Test void oldPositionFilesMigrateWithoutHidingOrRecoloringBars()throws Exception {
  var file=dir.resolve("legacy.json");Files.writeString(file,"{\"0\":{\"x\":30,\"y\":80}}");
  BossBarHudConfig.load(file);assertTrue(BossBarHudConfig.enabled());assertTrue(BossBarHudConfig.visible(0));
  assertNull(BossBarHudConfig.color(0));BossBarHudConfig.save(file);BossBarHudConfig.load(file);
  assertEquals(new HudSnap.Box(30,80,182,14),BossBarHudConfig.bounds(0,80,640,360));
 }
 @Test void individualVisibilityColorsAndGlobalToggleSurviveReload(){
  var file=dir.resolve("preferences.json");BossBarHudConfig.load(file);
  BossBarHudConfig.setPosition(1,42,70);BossBarHudConfig.setVisible(1,false);
  int chroma=ChromaColor.withChroma(0xFF123456,true);BossBarHudConfig.setColor(1,chroma);
  BossBarHudConfig.setEnabled(false);BossBarHudConfig.save(file);BossBarHudConfig.load(file);
  assertFalse(BossBarHudConfig.enabled());assertFalse(BossBarHudConfig.visible(1));assertTrue(BossBarHudConfig.visible(0));
  assertEquals(chroma,BossBarHudConfig.color(1).intValue());assertNull(BossBarHudConfig.color(0));
  BossBarHudConfig.setEnabled(true);assertFalse(BossBarHudConfig.visible(1));
  assertEquals(42,BossBarHudConfig.bounds(1,80,640,360).x());
 }
 @Test void resettingPositionsPreservesPreferencesAndFullResetRestoresDefaults(){
  BossBarHudConfig.load(dir.resolve("reset.json"));BossBarHudConfig.setPosition(0,40,80);BossBarHudConfig.setPosition(1,80,120);
  BossBarHudConfig.setVisible(0,false);BossBarHudConfig.setColor(1,0xFF123456);BossBarHudConfig.setEnabled(false);
  BossBarHudConfig.resetPositions();
  assertEquals(3,BossBarHudConfig.bounds(0,80,640,360).y());assertEquals(22,BossBarHudConfig.bounds(1,80,640,360).y());
  assertFalse(BossBarHudConfig.enabled());assertFalse(BossBarHudConfig.visible(0));assertEquals(0xFF123456,BossBarHudConfig.color(1).intValue());
  BossBarHudConfig.clearColor(1);assertNull(BossBarHudConfig.color(1));
  BossBarHudConfig.reset();assertTrue(BossBarHudConfig.enabled());assertTrue(BossBarHudConfig.visible(0));assertNull(BossBarHudConfig.color(1));
 }
}
