package com.axial.cosmetics.client;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.fabricmc.fabric.api.client.model.loading.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/** Evaluates the shared custom-item dispatch definitions on 1.21's baked-model path. */
public final class LegacyItemModels {
    private static final JsonObject DEFINITIONS=definitions();
    private LegacyItemModels() {}
    private static JsonObject definitions() {
        try(var in=LegacyItemModels.class.getResourceAsStream("/assets/axial_cosmetics/compat/item-models.json")) {
            if(in==null) throw new IllegalStateException("Missing 1.21 item model definitions");
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
    public static void register() {
        var models=new LinkedHashSet<Identifier>();
        collect(DEFINITIONS,models);
        ModelLoadingPlugin.register(context->context.addModels(models));
    }
    private static void collect(JsonElement value,Set<Identifier> models) {
        if(value.isJsonObject()) {
            var object=value.getAsJsonObject();
            if(object.has("type")&&object.get("type").getAsString().equals("minecraft:model")&&object.has("model")) models.add(Identifier.of(object.get("model").getAsString()));
            for(var entry:object.entrySet())collect(entry.getValue(),models);
        }else if(value.isJsonArray())for(var element:value.getAsJsonArray())collect(element,models);
        else if(value.isJsonPrimitive()&&value.getAsJsonPrimitive().isString()&&value.getAsString().contains(":item/"))models.add(Identifier.of(value.getAsString()));
    }
    public static BakedModel resolve(ItemStack stack) {
        Identifier id=identifier(stack);
        if(id==null)return null;
        return ((FabricBakedModelManager)MinecraftClient.getInstance().getBakedModelManager()).getModel(id);
    }
    static Identifier identifier(ItemStack stack) {
        var custom=stack.get(DataComponentTypes.CUSTOM_DATA);
        var nbt=custom==null?new NbtCompound():custom.copyNbt();
        if("MONEY_NOTE_PACK".equals(nbt.getString("PrisonsCore:money-note-pack")))return Identifier.ofVanilla("item/money_note_pack");
        var cmd=stack.get(DataComponentTypes.CUSTOM_MODEL_DATA);
        if(cmd!=null) {
            var direct=DEFINITIONS.getAsJsonObject("universal").get(Integer.toString(cmd.value()));
            if(direct!=null)return Identifier.of(direct.getAsString());
        }
        var item=Registries.ITEM.getId(stack.getItem());
        var node=DEFINITIONS.getAsJsonObject("items").get(item.toString());
        Identifier selected=node==null?null:evaluate(node.getAsJsonObject(),cmd==null?0:cmd.value(),nbt);
        return selected!=null&&selected.equals(Identifier.of(item.getNamespace(),"item/"+item.getPath()))?null:selected;
    }
    private static Identifier evaluate(JsonObject node,int cmd,NbtCompound data) {
        String type=node.get("type").getAsString();
        return switch(type) {
            case "minecraft:model" -> Identifier.of(node.get("model").getAsString());
            case "minecraft:range_dispatch" -> {
                if(!"minecraft:custom_model_data".equals(node.get("property").getAsString()))yield null;
                JsonObject selected=node.has("fallback")?node.getAsJsonObject("fallback"):null;
                double threshold=Double.NEGATIVE_INFINITY;
                for(var entry:node.getAsJsonArray("entries")) {
                    var value=entry.getAsJsonObject();double next=value.get("threshold").getAsDouble();
                    if(next<=cmd&&next>=threshold){threshold=next;selected=value.getAsJsonObject("model");}
                }
                yield selected==null?null:evaluate(selected,cmd,data);
            }
            case "minecraft:condition" -> {
                boolean match=false;
                if(node.has("predicate")&&"minecraft:custom_data".equals(node.get("predicate").getAsString())) {
                    try {match=NbtHelper.matches(StringNbtReader.parse(node.get("value").getAsString()),data,true);}
                    catch(com.mojang.brigadier.exceptions.CommandSyntaxException e){throw new IllegalStateException("Invalid bundled item condition",e);}
                }
                var branch=node.getAsJsonObject(match?"on_true":"on_false");
                yield branch==null?null:evaluate(branch,cmd,data);
            }
            default -> null; // Native special, animated and composite vanilla models retain the game renderer.
        };
    }
}
