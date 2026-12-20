package com.axial.cosmetics.client;

import com.google.gson.JsonObject;
import java.util.*;
import java.util.concurrent.CompletableFuture;

final class AdventService {
    record Status(UUID account,boolean preview,int available,Set<Integer> claimed,List<String> rewards,long nextUnlock,long serverTime) {}
    static CompletableFuture<Status> status(){return FeedbackService.authenticatedRequest("advent_status",new JsonObject()).thenApply(response->{
        var claimed=new HashSet<Integer>();response.getAsJsonArray("claimed").forEach(v->claimed.add(v.getAsInt()));
        var rewards=new ArrayList<String>();response.getAsJsonArray("rewards").forEach(v->rewards.add(v.isJsonNull()?"":v.getAsString()));
        if(rewards.size()!=12)throw new IllegalArgumentException("Invalid advent calendar");
        return new Status(UUID.fromString(response.get("uuid").getAsString()),response.get("preview").getAsBoolean(),Math.clamp(response.get("available").getAsInt(),0,12),Set.copyOf(claimed),List.copyOf(rewards),response.get("nextUnlock").isJsonNull()?0:response.get("nextUnlock").getAsLong(),response.get("serverTime").getAsLong());
    });}
    static CompletableFuture<CosmeticRedemptionService.Result> claim(int day){var body=new JsonObject();body.addProperty("day",day);return FeedbackService.authenticatedRequest("advent_claim",body).thenApply(CosmeticRedemptionService::parse);}
}
