package com.axial.cosmetics.client;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.client.renderer.item.ItemModels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import static org.junit.jupiter.api.Assertions.*;

class BedItemCompatibilityTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); ItemModels.bootstrap();
        net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties.bootstrap();
        net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties.bootstrap();
        net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties.bootstrap();
    }
    @Test void allBedDefinitionsDecodeWithTheActual262ItemModelCodec() throws Exception {
        for (String color : new String[]{"white","orange","magenta","light_blue","yellow","lime","pink","gray",
                "light_gray","cyan","purple","blue","brown","green","red","black"}) {
            try (var input = getClass().getResourceAsStream("/assets/minecraft/items/"+color+"_bed.json")) {
                assertNotNull(input,color);
                var model = JsonParser.parseReader(new InputStreamReader(input)).getAsJsonObject().get("model");
                var result = ItemModels.CODEC.parse(JsonOps.INSTANCE,model);
                assertTrue(result.result().isPresent(), () -> color+": "+result.error());
            }
        }
    }
}
