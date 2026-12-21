package org.axial.axialutils.client;

import io.netty.buffer.Unpooled;
import java.lang.reflect.Field;
import java.util.HexFormat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.axial.axialutils.AxialProtocol.PRISON_SCORE_HANDSHAKE_VERSION;
import net.minecraft.network.RegistryFriendlyByteBuf;

class AxialHandshakeCompatibilityTest {
    // PrisonsCore 1.0-SNAPSHOT's Version 1.2 string (VarInt UTF-8) and big-endian long.
    private static final byte[] SERVER_CHALLENGE=HexFormat.of().parseHex("0b56657273696f6e20312e320102030405060708");
    @BeforeEach @AfterEach void reset()throws Exception {
        var clear=AxialModVerification.class.getDeclaredMethod("clear");clear.setAccessible(true);clear.invoke(null);
    }
    private static void state(String name,long value)throws Exception {
        Field field=AxialModVerification.class.getDeclaredField(name);field.setAccessible(true);field.setLong(null,value);
    }
    @Test void actualPayloadCodecReadsAndRepliesInPrisonsCoreFormat(){
        var bytes=Unpooled.wrappedBuffer(SERVER_CHALLENGE);
        try {
            var buffer=new RegistryFriendlyByteBuf(bytes,null);
            var challenge=AxialModVerification.HandshakePayload.CODEC.decode(buffer);
            assertEquals(PRISON_SCORE_HANDSHAKE_VERSION,challenge.version());
            assertEquals(0x0102030405060708L,challenge.nonce());
            assertFalse(bytes.isReadable());
            assertEquals("axialutils:mod_verification",AxialModVerification.HandshakePayload.ID.id().toString());
            var output=Unpooled.buffer();
            try {
                AxialModVerification.HandshakePayload.CODEC.encode(new RegistryFriendlyByteBuf(output,null),
                        new AxialModVerification.HandshakePayload(PRISON_SCORE_HANDSHAKE_VERSION,challenge.nonce()));
                byte[] encoded=new byte[output.readableBytes()];output.readBytes(encoded);
                assertArrayEquals(SERVER_CHALLENGE,encoded);
            } finally {output.release();}
        } finally {bytes.release();}
    }
    @Test void initialReplyRetriesImmediatelyAndRepeatedChallengesDoNotPostponeIt()throws Exception {
        assertFalse(AxialModVerification.heartbeatDue(1000));
        state("activeNonce",123);state("lastHandshakeAt",1000);
        assertTrue(AxialModVerification.heartbeatDue(1001));
        // A channel not ready on receipt leaves lastHeartbeatSentAt untouched.
        state("lastHandshakeAt",6000);
        assertTrue(AxialModVerification.heartbeatDue(6001));
        state("lastHeartbeatSentAt",7000);
        assertFalse(AxialModVerification.heartbeatDue(36999));
        assertTrue(AxialModVerification.heartbeatDue(37000));
        reset();assertFalse(AxialModVerification.heartbeatDue(40000));
    }
    @Test void shippedClientEntrypointRegistersTheHandshakeReceiver()throws Exception {
        boolean[] registered={false};
        try(var input=AxialUtilsClient.class.getResourceAsStream("AxialUtilsClient.class")) {
            assertNotNull(input);
            new ClassReader(input).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions) {
                    if(!name.equals("onInitializeClient"))return null;
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public void visitMethodInsn(int opcode,String owner,String name,String descriptor,boolean itf) {
                            if(owner.equals("org/axial/axialutils/client/AxialModVerification")&&name.equals("register")&&descriptor.equals("()V"))registered[0]=true;
                        }
                    };
                }
            },0);
        }
        assertTrue(registered[0],"The client must register its handshake during initialization");
    }
}
