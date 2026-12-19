package com.axial.cosmetics.client;

import com.axial.cosmetics.mixin.ItemCooldownEntryAccessor;
import com.axial.cosmetics.mixin.ItemCooldownManagerAccessor;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Visible items only: no inventory scans, background polling or server requests. */
public final class PetCooldownOverlay {
    private record CachedPet(PetCooldown.Pet pet,Identifier group){}
    private static final Map<CustomData,CachedPet> ITEMS=new IdentityHashMap<>();
    private static final PetCooldownClock CLOCK=new PetCooldownClock();
    private static final FontDescription.Resource FONT=new FontDescription.Resource(UiTypography.font(.75f,true));
    private PetCooldownOverlay(){}
    public static void reset(){ITEMS.clear();CLOCK.reset();}
    public static void render(GuiGraphicsExtractor context,ItemStack stack,int x,int y){
        if(!CooldownsConfig.petsVisible()||!stack.is(Items.PLAYER_HEAD))return;
        var client=Minecraft.getInstance();if(client.player==null)return;
        var data=stack.get(DataComponents.CUSTOM_DATA);if(data==null)return;
        CachedPet cached;
        if(ITEMS.containsKey(data))cached=ITEMS.get(data);
        else{
            var pet=PetCooldown.read(data.copyTag());
            cached=pet==null?null:new CachedPet(pet,Identifier.fromNamespaceAndPath("prisonscore","pet_"+pet.instance().replace("-","")));
            if(ITEMS.size()>=512)ITEMS.clear();ITEMS.put(data,cached);
        }
        if(cached==null)return;
        var pet=cached.pet();long now=System.currentTimeMillis();
        var manager=(ItemCooldownManagerAccessor)client.player.getCooldowns();
        Object entry=manager.axial$entries().get(cached.group());
        Long nativeRemaining=entry instanceof ItemCooldownEntryAccessor active
                ?Math.max(0L,(long)active.axial$endTick()-manager.axial$tick())*50L:null;
        long remaining=CLOCK.remaining(pet,now,nativeRemaining);
        String label=PetCooldown.label(remaining);if(label.isEmpty())return;
        Component text=Component.literal(label).withStyle(s->s.withFont(FONT));
        int width=client.font.width(text);
        float scale=Math.min(1f,14f/Math.max(1,width));
        context.pose().pushMatrix();
        try{
            context.pose().translate(x+8f,y+8f);context.pose().scale(scale,scale);
            int left=-width/2,top=-4;
            for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)if(dx!=0||dy!=0)context.text(client.font,text,left+dx,top+dy,0xFF000000,false);
            context.text(client.font,text,left,top,0xFFFF3030,false);
        }finally{context.pose().popMatrix();}
    }
}
