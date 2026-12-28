package org.axial.axialutils.client;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import static org.junit.jupiter.api.Assertions.*;

class RequiredResourcePackTest {
    @Test void startupRegistersTheRequiredPack() throws Exception {
        boolean[] registered={false};
        try(var input=AxialUtilsClient.class.getResourceAsStream("AxialUtilsClient.class")) {
            assertNotNull(input);
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions) {
                    if(!name.equals("onInitializeClient"))return null;
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public void visitMethodInsn(int opcode,String owner,String name,String descriptor,boolean itf) {
                            if(owner.equals("org/axial/axialutils/client/AxialClientBootstrap")&&name.equals("registerLockedResourcePack"))registered[0]=true;
                        }
                    };
                }
            },0);
        }
        assertTrue(registered[0],"Bundling models is insufficient: startup must activate the required pack");
    }

    @Test void requiredPackIncludesModelsMissingInTheGameLog() throws Exception {
        for(String model:new String[]{"block/custom/pot_of_gold","block/custom/lockbox","block/custom/beachball","item/nebulafang","item/kryopickaxe"}) {
            try(var input=AxialUtilsClient.class.getResourceAsStream("/resourcepacks/nexo_required/assets/minecraft/models/"+model+".json")) {
                assertNotNull(input,model);
                assertTrue(JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).isJsonObject(),model);
            }
        }
    }
    @Test void minecraftAcceptsTheRequiredPackMetadataAndOverlay() throws Exception {
        try(var input=AxialUtilsClient.class.getResourceAsStream("/resourcepacks/nexo_required/pack.mcmeta")) {
            assertNotNull(input);
            var metadata=net.minecraft.server.packs.resources.ResourceMetadata.fromJsonStream(input);
            var overlays=metadata.getSection(net.minecraft.server.packs.OverlayMetadataSection.CLIENT_TYPE).orElseThrow();
            assertEquals(java.util.List.of("nexo_1_21_11"),overlays.overlaysForVersion(
                    net.minecraft.server.packs.metadata.pack.PackFormat.of(88)));
        }
    }
}
