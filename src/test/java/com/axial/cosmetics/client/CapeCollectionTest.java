package com.axial.cosmetics.client;
import java.nio.file.Path;
import java.util.UUID;
import java.util.jar.JarFile;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CapeCollectionTest {
    private static final String[] IDS = {"toxic_circuit", "sunforge_scarab", "spectral_dragon", "ocean_leap", "coral_turtle", "sunset_breach", "midnight_jelly", "midnight_moggy", "ginger_snooze", "blossom_paws", "cosmic_tuxedo", "frost_whiskers"};
    @Test void collectionRequiresExplicitGrantsAndPackagesOriginalFaces() throws Exception {
        try (var jar = new JarFile(Path.of(System.getProperty("axial.test.modJar")).toFile())) {
            for (var id : IDS) {
                var cape = WardrobeCape.fromId(id);
                assertNotNull(cape, id);
                assertFalse(cape.ownedBy(CreatorCosmetics.OWNER), id);
                assertFalse(cape.ownedBy(new UUID(0,1)), id);
                assertEquals(cape.texture(0),cape.texture(200),id);
                var entry = jar.getJarEntry("assets/axial_cosmetics/textures/entity/"+id+"_cape.png");
                assertNotNull(entry,id);
                try(var in = jar.getInputStream(entry)) {
                    var image = ImageIO.read(in);
                    var face = ImageIO.read(Path.of("assets/cape_collection_20261221",id,"face.png").toFile());
                    assertEquals(2048,image.getWidth()); assertEquals(1024,image.getHeight());
                    for(int x : new int[]{32,384}) assertArrayEquals(face.getRGB(0,0,320,512,null,0,320),image.getRGB(x,32,320,512,null,0,320),id);
                    assertArrayEquals(image.getRGB(0,32,32,512,null,0,32),image.getRGB(352,32,32,512,null,0,32),id);
                    for(int[] r : new int[][]{{0,32,704,512},{32,0,640,32}})
                        for(int y=r[1];y<r[1]+r[3];y++) for(int x=r[0];x<r[0]+r[2];x++) assertEquals(255,image.getRGB(x,y)>>>24,id);
                    assertEquals(0,image.getRGB(1000,800));
                }
                var grants = CosmeticAssignments.parse("{\"version\":1,\"players\":{\"12345678-1234-4234-8234-123456789012\":[\""+id+"\"]}}");
                assertTrue(grants.get(UUID.fromString("12345678-1234-4234-8234-123456789012")).contains(id));
            }
        }
    }
}
