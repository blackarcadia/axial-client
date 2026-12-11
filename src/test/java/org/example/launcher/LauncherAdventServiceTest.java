package org.example.launcher;

import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LauncherAdventServiceTest {
    static final String ID="00000000-0000-4000-8000-000000000001",SECOND="00000000-0000-4000-8000-000000000002";
    static final AuthResult LOGIN=new AuthResult("Player",ID,"minecraft-test-token","0");
    static JsonObject status(String id){var o=new JsonObject();o.addProperty("uuid",id);o.addProperty("available",3);o.addProperty("serverTime",1797206400L);o.addProperty("nextUnlock",1797292800L);o.add("claimed",JsonParser.parseString("[1]"));var rewards=new JsonArray();for(int i=0;i<12;i++)rewards.add("snow_feathers");o.add("rewards",rewards);return o;}
    static final class Fake implements LauncherAdventService.Transport {
        final List<URI> calls=new ArrayList<>();String current=ID;boolean expire;
        public JsonObject send(URI uri,JsonObject body,String bearer)throws IOException {
            calls.add(uri);String route=uri.getPath();
            if(uri.equals(LauncherAdventService.JOIN)){
                assertEquals("minecraft-test-token",body.get("accessToken").getAsString());assertEquals(current.replace("-",""),body.get("selectedProfile").getAsString());assertEquals("",bearer);return new JsonObject();
            }
            assertFalse(body!=null&&body.has("accessToken"),"Minecraft token must never reach the Axial API");
            if(route.endsWith("challenge")){assertEquals("",bearer);return JsonParser.parseString("{\"challenge\":\""+"a".repeat(40)+"\"}").getAsJsonObject();}
            if(route.endsWith("authenticate")){assertFalse(body.has("uuid"));return JsonParser.parseString("{\"token\":\""+"b".repeat(64)+"\"}").getAsJsonObject();}
            if(route.endsWith("advent_status")){assertEquals("b".repeat(64),bearer);if(expire){expire=false;throw new LauncherAdventService.Failure("Expired",401);}return status(current);}
            if(route.endsWith("advent_claim")){assertEquals(2,body.get("day").getAsInt());assertFalse(body.has("uuid"));var r=new JsonObject();r.addProperty("uuid",current);r.addProperty("cosmetic","snow_feathers");return r;}
            return JsonParser.parseString("{\"adventVisible\":true}").getAsJsonObject();
        }
    }
    @Test void verifiesMojangAccountAndSharesExistingStatusAndClaims()throws Exception {
        var fake=new Fake();var service=new LauncherAdventService(fake);assertTrue(service.visible());
        var state=service.status(LOGIN);assertFalse(state.claimable(1));assertTrue(state.claimable(2));assertFalse(state.claimable(4));assertFalse(state.claimable(0));
        assertEquals("snow_feathers",service.claim(LOGIN,2));service.status(LOGIN);
        assertEquals(1,fake.calls.stream().filter(LauncherAdventService.JOIN::equals).count());
    }
    @Test void expiredSessionIsReverifiedOnceAndSwitchingAccountCannotReuseIt()throws Exception {
        var fake=new Fake();var service=new LauncherAdventService(fake);service.status(LOGIN);fake.expire=true;service.status(LOGIN);
        assertEquals(2,fake.calls.stream().filter(LauncherAdventService.JOIN::equals).count());
        fake.current=SECOND;service.status(new AuthResult("Other",SECOND,"minecraft-test-token","0"));assertEquals(3,fake.calls.stream().filter(LauncherAdventService.JOIN::equals).count());
    }
    @Test void offlineAccountsAndInvalidChallengesCannotClaim() {
        var fake=new Fake();var service=new LauncherAdventService(fake);assertThrows(IOException.class,()->service.claim(new AuthResult("Offline",ID,"0","0"),2));assertTrue(fake.calls.isEmpty());
        var invalid=new LauncherAdventService((uri,body,bearer)->JsonParser.parseString("{\"challenge\":\"invalid\"}").getAsJsonObject());assertThrows(IOException.class,()->invalid.status(LOGIN));
    }
    @Test void staleAccountResponsesAndMalformedCalendarsAreRejected() {
        assertThrows(IOException.class,()->LauncherAdventService.parseStatus(status(SECOND),UUID.fromString(ID)));
        var tooMany=status(ID);tooMany.addProperty("available",13);assertThrows(IOException.class,()->LauncherAdventService.parseStatus(tooMany,UUID.fromString(ID)));
        var response=status(ID);response.getAsJsonArray("rewards").set(0,new JsonPrimitive("../secret"));var invalid=response;assertThrows(IOException.class,()->LauncherAdventService.parseStatus(invalid,UUID.fromString(ID)));
    }
    @Test void failedMinecraftVerificationDoesNotMasqueradeAsGlobalCalendarHiding() {
        var fake=new Fake();var service=new LauncherAdventService((uri,body,bearer)->{
            if(uri.equals(LauncherAdventService.JOIN))throw new LauncherAdventService.Failure("Rejected",403);
            return fake.send(uri,body,bearer);
        });
        var failure=assertThrows(IOException.class,()->service.status(LOGIN));assertFalse(failure instanceof LauncherAdventService.Failure);
        assertTrue(fake.calls.stream().noneMatch(uri->uri.getPath().endsWith("authenticate")));
    }
    @Test void visibilityDefaultsToHiddenWhenMissingOrFalse()throws Exception {
        for(String json:List.of("{}","{\"adventVisible\":false}")){var service=new LauncherAdventService((uri,body,bearer)->JsonParser.parseString(json).getAsJsonObject());assertFalse(service.visible());}
    }
}
