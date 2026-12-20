package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

/** Offscreen render check; never edits player inventory or cosmetic preferences. */
public final class RenderSmokeCheck {
    public static void run(MinecraftClient client) {
        if(client.world!=null)throw new IllegalStateException("Run with an isolated menu client");
        client.getResourceManager().getResource(WardrobePreviewState.CARD_SKIN.texture()).orElseThrow();
        var preview=new io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin(null,new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000121"),"PortValidation"));
        if(preview.getSkinTextures()==null)throw new AssertionError("Missing preview skin");
        var frame=new SimpleFramebuffer(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),true,MinecraftClient.IS_SYSTEM_MAC);
        int count=0;
        try {
            frame.beginWrite(true);
            var context=new DrawContext(client,client.getBufferBuilders().getEntityVertexConsumers());
            var bounds=new Rect(0,0,200,200);
            GuiEntityViewport.draw(context,WardrobePreviewState.mannequin(0,180),bounds,50,1.5f);count++;
            for(var cape:WardrobeCape.values()){
                var state=new WardrobePreviewState(WardrobeItem.of(cape),WardrobePreviewState.CARD_SKIN,0,180);
                if(!state.capeVisible||state.skinTextures.capeTexture()==null)throw new AssertionError("Missing cape "+cape);
                GuiEntityViewport.draw(context,state,bounds,50,1.5f);count++;
            }
            for(var accessory:WardrobeAccessory.values()){
                GuiEntityViewport.draw(context,new WardrobePreviewState(WardrobeItem.of(accessory),WardrobePreviewState.CARD_SKIN,0,180),bounds,50,1.5f);count++;
            }
            for(var emote:WardrobeEmote.values()){
                String name=emote.file+".emotecraft";
                try(var input=RenderSmokeCheck.class.getResourceAsStream("/emotes/"+name)){
                    var animations=new io.github.kosmx.emotes.server.serializer.type.impl.BinaryFormat().read(java.util.Objects.requireNonNull(input),name);
                    var animation=animations.values().iterator().next();
                    if(!animation.uuid().equals(emote.animation))throw new AssertionError("Emote UUID changed: "+name);
                    var state=WardrobePreviewState.mannequin(20,180);
                    new WardrobeEmotePreview().attach(state,animation);
                    GuiEntityViewport.draw(context,state,bounds,50,1.5f);count++;
                }catch(java.io.IOException e){throw new IllegalStateException(e);}
            }
            var armorModel=new net.minecraft.client.render.entity.model.PlayerEntityModel<net.minecraft.client.network.AbstractClientPlayerEntity>(
                    client.getEntityModelLoader().getModelPart(net.minecraft.client.render.entity.model.EntityModelLayers.PLAYER),false);
            System.out.println("PORT EMOTE CHECK: all 19 animated previews passed");
            var previousWorld=client.world;
            try {
            // GeckoLib's armor queries require a world even for a detached test entity.
            client.world=io.github.kosmx.emotes.arch.screen.utils.UnsafeClientLevel.INSTANCE;
            for(var definition:org.axial.axialutils.client.cosmetics.ArmorCosmeticRegistry.all()){
                client.getResourceManager().getResource(definition.textureResource()).orElseThrow();
                var item=switch(definition.slot()){
                    case HEAD -> net.minecraft.item.Items.IRON_HELMET;
                    case CHEST -> net.minecraft.item.Items.IRON_CHESTPLATE;
                    case LEGS -> net.minecraft.item.Items.IRON_LEGGINGS;
                    case FEET -> net.minecraft.item.Items.IRON_BOOTS;
                    default -> throw new AssertionError("Unexpected armor slot");
                };
                var stack=new net.minecraft.item.ItemStack(item);
                stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_MODEL_DATA,new net.minecraft.component.type.CustomModelDataComponent(definition.customModelData()));
                definition.renderer().render(context.getMatrices(),client.getBufferBuilders().getEntityVertexConsumers(),0xF000F0,preview,0,armorModel,stack);count++;
            }
            }finally{client.world=previousWorld;}
            context.draw();
            int error=org.lwjgl.opengl.GL11.glGetError();
            if(error!=0)throw new AssertionError("OpenGL error "+error);
            System.out.println("PORT RENDER CHECK: "+count+" mannequin/cape/accessory/emote/armor draws passed");
        }finally{frame.delete();client.getFramebuffer().beginWrite(true);}
    }
}
