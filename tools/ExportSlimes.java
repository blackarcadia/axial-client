package com.axial.cosmetics.client;
import java.nio.file.*;import java.util.*;import net.minecraft.client.model.*;import net.minecraft.client.util.math.MatrixStack;import org.joml.Vector3f;
/** Native 24 fps exports retain authored transforms and face UVs, including flat facial planes. */
public class ExportSlimes {
 private static List<Float> vertices(ModelPart model) {
  var result=new ArrayList<Float>();
  model.forEachCuboid(new MatrixStack(),(entry,path,index,cube)->{
   for(var face:cube.sides){var normal=entry.getNormalMatrix().transform(new Vector3f(face.direction())).normalize();
    for(int index2:new int[]{0,1,2,0,2,3}){var v=face.vertices()[index2];var p=entry.getPositionMatrix().transformPosition(v.worldX(),v.worldY(),v.worldZ(),new Vector3f());
     Collections.addAll(result,p.x,1.5f-p.y,p.z,v.u(),v.v(),normal.x,-normal.y,normal.z,1f,1f,1f,1f);
    }
   }
  });return result;
 }
 public static void main(String[] args)throws Exception {
  for(String color:List.of("pink","green","red","blue")) {
   String id=color+"_slime";var root=ShoulderPetFeatureRenderer.model(id);var bones=ShoulderPetFeatureRenderer.bones(root,id);var animation=new ShoulderPetAnimation(id);var frames=new ArrayList<List<Float>>();
   for(int frame=0;frame<216;frame++){ShoulderPetFeatureRenderer.animate(bones,animation,frame/24f);frames.add(vertices(root));}
   var data=new com.google.gson.Gson().toJson(Map.of("frames",frames,"duration",9000,"vertices",frames.getFirst()));var out=Path.of(args[0],id+".json");Files.writeString(out,data);
   try(var gzip=new java.util.zip.GZIPOutputStream(Files.newOutputStream(Path.of(out+".gz")))){gzip.write(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
  }
 }
}
