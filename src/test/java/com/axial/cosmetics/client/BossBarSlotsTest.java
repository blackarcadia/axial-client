package com.axial.cosmetics.client;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossBarSlotsTest {
 @Test void removingOrReorderingBarsNeverMovesSurvivingBarsToAnotherSlot(){
  var first=UUID.randomUUID();var second=UUID.randomUUID();var third=UUID.randomUUID();var slots=new BossBarSlots();
  assertEquals(Map.of(first,0,second,1,third,2),slots.sync(List.of(first,second,third)));
  assertEquals(Map.of(second,1,third,2),slots.sync(List.of(third,second)));
  var replacement=UUID.randomUUID();assertEquals(Map.of(second,1,third,2,replacement,0),slots.sync(List.of(third,replacement,second)));
 }
 @Test void newConnectionsReuseNumberedSlotsAndDisconnectedBarsAreForgotten(){
  var slots=new BossBarSlots();var first=UUID.randomUUID();slots.sync(List.of(first));assertTrue(slots.sync(List.of()).isEmpty());
  var next=UUID.randomUUID();assertEquals(Map.of(next,0),slots.sync(List.of(next)));
 }
}
