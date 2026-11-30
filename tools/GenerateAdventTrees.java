import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** A small seamless, transparent tile made from simple fir silhouettes. */
class GenerateAdventTrees {
    private static void tree(Graphics2D g,double x,double y,double size){
        g.setColor(new Color(0x0A241A));
        g.fill(new java.awt.geom.Rectangle2D.Double(x-size*.035,y+size*.34,size*.07,size*.14));
        for(int tier=0;tier<3;tier++){
            double top=y-size*.48+tier*size*.23,half=size*(.15+tier*.065),bottom=top+size*.43;
            var shape=new Path2D.Double();shape.moveTo(x,top);shape.lineTo(x-half,bottom);shape.lineTo(x+half,bottom);shape.closePath();g.fill(shape);
        }
    }
    public static void main(String[] args)throws Exception {
        var image=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);var g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        tree(g,32,32,48);tree(g,96,96,38);g.dispose();
        Path output=Path.of(args[0]);Files.createDirectories(output.getParent());ImageIO.write(image,"png",output.toFile());
    }
}
