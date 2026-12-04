package org.example.launcher;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class LauncherPromotionTest {
    @Test void seasonalStyleRequiresAnExplicitBoolean() {
        assertTrue(LauncherPromotion.parseChristmas("{\"christmas\":true}"));
        assertFalse(LauncherPromotion.parseChristmas("{\"christmas\":false}"));
        for (String json : new String[]{"{}", "{\"christmas\":\"true\"}", "{\"christmas\":1}"})
            assertThrows(RuntimeException.class, () -> LauncherPromotion.parseChristmas(json));
    }
    @Test void onlyEnabledSlidesRotateInConfiguredOrderAndLegacyFeedStillWorks() {
        var slides = LauncherPromotion.parseSlides("""
                {"slides":[
                  {"enabled":true,"title":"First","banner":"one.png"},
                  {"enabled":false,"title":"Disabled"},
                  {"enabled":true,"title":"Third","banner":"three.png"},
                  {"enabled":false},{"enabled":true,"title":"Fifth"}]}
                """, LauncherPromotion.ENDPOINT);
        assertEquals(java.util.List.of("First", "Third", "Fifth"), slides.stream().map(LauncherPromotion.Content::title).toList());
        assertEquals(URI.create("https://api.axialclient.com/launcher/three.png"), slides.get(1).banner());
        assertEquals(1, LauncherPromotion.parseSlides("{}", LauncherPromotion.ENDPOINT).size());
        assertThrows(RuntimeException.class, () -> LauncherPromotion.parseSlides("{\"slides\":[{\"enabled\":false}]}", LauncherPromotion.ENDPOINT));
        assertThrows(RuntimeException.class, () -> LauncherPromotion.parseSlides("{\"slides\":[{},{},{},{},{},{}]}", LauncherPromotion.ENDPOINT));
    }

    @Test void vpsCopyAndRelativeBannerResolveIndependently() {
        var promotion = LauncherPromotion.parse("""
                {"title":"Winter arrivals", "banner":"winter.png", "button":"Shop winter"}
                """, LauncherPromotion.ENDPOINT);
        assertEquals("Winter arrivals", promotion.title());
        assertEquals("Shop winter", promotion.button());
        assertEquals(URI.create("https://api.axialclient.com/launcher/winter.png"), promotion.banner());
        assertEquals(LauncherPromotion.DEFAULT.link(), promotion.link());
        assertEquals(LauncherPromotion.DEFAULT.description(), promotion.description());
    }

    @Test void unsafeLinksAndInvalidCopyAreRejectedAsAWhole() {
        for (String json : new String[]{"{\"link\":\"javascript:alert(1)\"}",
                "{\"banner\":\"http://example.com/banner.png\"}", "{\"title\":false}",
                "{\"title\":\"\"}", "{\"title\":\"" + "x".repeat(81) + "\"}"})
            assertThrows(RuntimeException.class, () -> LauncherPromotion.parse(json, LauncherPromotion.ENDPOINT));
    }

    @Test void missingBannerUsesBundledArtAndCorruptImagesAreRejected() {
        assertNull(LauncherPromotion.parse("{}", LauncherPromotion.ENDPOINT).banner());
        assertThrows(IOException.class, () -> LauncherPromotion.decode(new byte[]{1,2,3}));
    }

    @Test void oversizedDecodedImageIsRejectedBeforeAllocation() throws Exception {
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(4097, 1,
                java.awt.image.BufferedImage.TYPE_INT_RGB), "png", bytes);
        assertThrows(IOException.class, () -> LauncherPromotion.decode(bytes.toByteArray()));
    }
}
