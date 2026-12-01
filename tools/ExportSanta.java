package com.axial.cosmetics.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.util.math.MatrixStack;import org.joml.Vector3f;
/** Export the same baked head/leg models used by the client. */
public class ExportSanta {
 public static void main(String[] args)throws Exception {
  for(String id:List.of("santa_hat","santa_boots")) {
   var vertices=new ArrayList<Float>();
   var root=id.equals("santa_hat")?CowboyHatFeatureRenderer.model(id):WhiteKicksFeatureRenderer.model(id);
   root.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
    for(var face:cube.sides){var n=entry.getNormalMatrix().transform(new Vector3f(face.direction())).normalize();
     for(int i:new int[]{0,1,2,0,2,3}){var v=face.vertices()[i];var p=entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new Vector3f());
      Collections.addAll(vertices,p.x,1.5f-p.y,p.z,v.u(),v.v(),n.x,-n.y,n.z,1f,1f,1f,1f);
     }
    }
   });
   var data=new com.google.gson.Gson().toJson(Map.of("vertices",vertices));var out=Path.of(args[0],id+".json");Files.writeString(out,data);
   try(var gzip=new java.util.zip.GZIPOutputStream(Files.newOutputStream(Path.of(out+".gz")))){gzip.write(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
  }
 }
}
