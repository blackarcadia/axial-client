package org.example.launcher;

import org.junit.jupiter.api.Test;
import java.awt.*;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class LauncherImageTest {
    @Test void bannerCacheKeepsEveryCornerAndReusesTheRasterUntilItsSizeChanges() {
        var source=new BufferedImage(1200,400,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=source.createGraphics();
        g.setColor(Color.RED);g.fillRect(0,0,600,200);
        g.setColor(Color.GREEN);g.fillRect(600,0,600,200);
        g.setColor(Color.BLUE);g.fillRect(0,200,600,200);
        g.setColor(Color.WHITE);g.fillRect(600,200,600,200);g.dispose();
        var cache=new LauncherImage(source);
        BufferedImage fitted=cache.fit(600,300);
        assertEquals(600,fitted.getWidth());assertEquals(200,fitted.getHeight());
        assertEquals(Color.RED.getRGB(),fitted.getRGB(0,0));
        assertEquals(Color.GREEN.getRGB(),fitted.getRGB(599,0));
        assertEquals(Color.BLUE.getRGB(),fitted.getRGB(0,199));
        assertEquals(Color.WHITE.getRGB(),fitted.getRGB(599,199));
        assertSame(fitted,cache.fit(600,300));
        BufferedImage resized=cache.fit(300,100);
        assertNotSame(fitted,resized);assertEquals(300,resized.getWidth());assertEquals(100,resized.getHeight());
    }
}
