package com.axial.cosmetics.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class MinecraftSkinServiceTest {
    @TempDir Path root;
    final UUID account=UUID.fromString("12345678-1234-4234-8234-123456789012");
    Path png(int width,int height)throws Exception{
        var file=root.resolve("skin-"+width+"x"+height+".png");
        ImageIO.write(new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB),"png",file.toFile());return file;
    }
    String profile(){return "{\"id\":\""+account.toString().replace("-","")+"\"}";}
    @Test void validatesPngDimensionsSizeAndContentsBeforeUpload()throws Exception{
        assertEquals(64,MinecraftSkinService.read(png(64,64)).height());
        assertEquals(32,MinecraftSkinService.read(png(64,32)).height());
        assertThrows(MinecraftSkinService.SkinError.class,()->MinecraftSkinService.read(png(128,128)));
        Path text=Files.writeString(root.resolve("fake.png"),"this is not a PNG");
        assertThrows(MinecraftSkinService.SkinError.class,()->MinecraftSkinService.read(text));
        Path big=Files.write(root.resolve("big.png"),new byte[MinecraftSkinService.MAX_PNG_BYTES+1]);
        assertThrows(MinecraftSkinService.SkinError.class,()->MinecraftSkinService.read(big));
    }
    @Test void uploadVerifiesSelectedAccountThenSendsExactPngAndVariantAsMultipart()throws Exception{
        var skin=MinecraftSkinService.read(png(64,64));var calls=new ArrayList<String>();
        var service=new MinecraftSkinService((token,method,path,type,body)->{
            assertEquals("test-token",token);calls.add(method+" "+path);
            if(method.equals("GET"))return new MinecraftSkinService.Reply(200,profile());
            assertTrue(type.startsWith("multipart/form-data; boundary="));
            String payload=new String(body,java.nio.charset.StandardCharsets.ISO_8859_1);
            assertTrue(payload.contains("name=\"variant\"\r\n\r\nslim\r\n"));
            assertTrue(payload.contains("name=\"file\"; filename=\"skin.png\"\r\nContent-Type: image/png\r\n\r\n"));
            assertTrue(payload.contains(new String(skin.png(),java.nio.charset.StandardCharsets.ISO_8859_1)));
            String boundary=type.substring(type.indexOf('=')+1);
            assertTrue(payload.startsWith("--"+boundary+"\r\n"));assertTrue(payload.endsWith("--"+boundary+"--\r\n"));
            return new MinecraftSkinService.Reply(200,"{}");
        });
        service.upload("test-token",account,skin,MinecraftSkinService.Variant.SLIM);
        assertEquals(List.of("GET /minecraft/profile","POST /minecraft/profile/skins"),calls);
    }
    @Test void wrongAccountAndExpiredSessionCannotMutateASkin()throws Exception{
        var calls=new ArrayList<String>();
        var wrong=new MinecraftSkinService((t,m,p,c,b)->{calls.add(m);return new MinecraftSkinService.Reply(200,"{\"id\":\"00000000000000000000000000000001\"}");});
        assertThrows(MinecraftSkinService.SkinError.class,()->wrong.reset("test-token",account));assertEquals(List.of("GET"),calls);
        calls.clear();
        var expired=new MinecraftSkinService((t,m,p,c,b)->{calls.add(m);return new MinecraftSkinService.Reply(401,"private response must not reach UI");});
        var error=assertThrows(MinecraftSkinService.SkinError.class,()->expired.reset("test-token",account));
        assertTrue(error.getMessage().contains("expired"));assertFalse(error.getMessage().contains("private"));assertEquals(List.of("GET"),calls);
        calls.clear();assertThrows(MinecraftSkinService.SkinError.class,()->expired.reset("",account));assertTrue(calls.isEmpty());
    }
    @Test void resetUsesActiveSkinDeleteAndRateLimitsHaveActionableMessages()throws Exception{
        var calls=new ArrayList<String>();
        var service=new MinecraftSkinService((t,m,p,c,b)->{calls.add(m+" "+p);return new MinecraftSkinService.Reply(200,m.equals("GET")?profile():"{}");});
        service.reset("test-token",account);assertEquals(List.of("GET /minecraft/profile","DELETE /minecraft/profile/skins/active"),calls);
        var limited=new MinecraftSkinService((t,m,p,c,b)->new MinecraftSkinService.Reply(m.equals("GET")?200:429,m.equals("GET")?profile():"private"));
        assertTrue(assertThrows(MinecraftSkinService.SkinError.class,()->limited.reset("test-token",account)).getMessage().contains("Wait"));
    }
    @Test void currentSkinReadsOnlyTheVerifiedProfileAndRejectsUntrustedTextureHosts()throws Exception{
        var defaults=new MinecraftSkinService((t,m,p,c,b)->new MinecraftSkinService.Reply(200,profile().replace("}",",\"skins\":[]}")));
        assertNull(defaults.current("test-token",account));
        var unexpected=new MinecraftSkinService((t,m,p,c,b)->new MinecraftSkinService.Reply(200,profile().replace("}",",\"skins\":[{\"state\":\"ACTIVE\",\"variant\":\"CLASSIC\",\"url\":\"https://example.com/private.png\"}]}")));
        assertThrows(MinecraftSkinService.SkinError.class,()->unexpected.current("test-token",account));
    }
    @Test void legacySkinUsesClassicAndExpandsBothMirroredLimbs()throws Exception{
        var image=new BufferedImage(64,32,BufferedImage.TYPE_INT_ARGB);
        image.setRGB(4,20,0xff123456);image.setRGB(44,20,0xffabcdef);
        var file=root.resolve("legacy.png");ImageIO.write(image,"png",file.toFile());
        var skin=MinecraftSkinService.read(file);var pixels=SkinPreviewPixels.decode(skin);
        assertEquals(4096,pixels.length);assertEquals(0xff123456,pixels[52*64+23]);assertEquals(0xffabcdef,pixels[52*64+39]);
        var service=new MinecraftSkinService((t,m,p,c,b)->{fail("Invalid legacy model must fail before network access");return null;});
        assertThrows(MinecraftSkinService.SkinError.class,()->service.upload("test-token",account,skin,MinecraftSkinService.Variant.SLIM));
    }
}
