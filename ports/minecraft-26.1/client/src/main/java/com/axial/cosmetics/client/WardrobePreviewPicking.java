package com.axial.cosmetics.client;

import com.axial.cosmetics.client.ModMenuLayout.Rect;
import com.axial.cosmetics.data.CosmeticSlot;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Picks the same baked, animated cosmetic meshes used by the mannequin. */
final class WardrobePreviewPicking {
    private record Mesh(ModelPart root,Map<String,ModelPart> bones,ShoulderPetAnimation animation,BufferedImage texture) {}
    private final Map<WardrobeAccessory,Mesh> meshes=new EnumMap<>(WardrobeAccessory.class);
    private final WardrobePickBuffer buffer=new WardrobePickBuffer();
    private Matrix4f projection=new Matrix4f();
    private Rect bounds=new Rect(0,0,1,1);
    private float scale;
    private final boolean legacy=false;
    private boolean ready;
    void clear(){ready=false;}
    WardrobeItem pick(double x,double y){return ready?buffer.pick(x,y):null;}

    WardrobeItem draw(GuiGraphicsExtractor context,Rect bounds,float scale,float centerY,float yaw,float age,
                      boolean slim,double mouseX,double mouseY,int color) {
        prepare(bounds,scale,centerY,yaw,age,slim,WardrobePreferences.currentAccessories(),
                WardrobePreferences.current(),WardrobePreferences.currentAura());
        var hovered=pick(mouseX,mouseY);
        context.enableScissor(bounds.x(),bounds.y(),bounds.right(),bounds.bottom());
        try {buffer.outline(hovered,(x,y,w)->context.fill(x,y,x+w,y+1,ModMenuUi.tint(color)));}
        finally {context.disableScissor();}
        return hovered;
    }
    void prepare(Rect bounds,float scale,float centerY,float yaw,float age,boolean slim,
                 List<WardrobeAccessory> accessories,WardrobeCape cape,WardrobeAura aura) {
        this.bounds=bounds;this.scale=scale;
        ready=true;buffer.begin(bounds);
        // Match GuiEntityViewport and LivingEntityRenderer, including the native player scale.
        projection=legacy?new Matrix4f().translate(0,centerY-1.5f,0).rotateY((float)Math.toRadians(yaw)):
                new Matrix4f().translate(0,centerY,0).rotateZ((float)Math.PI)
                        .rotateY((float)Math.toRadians(180-yaw)).scale(-.9375f,-.9375f,.9375f).translate(0,-1.501f,0);
        occluder(-4,-8,-4,8,8,8,new Matrix4f());
        occluder(-4,0,-2,8,12,4,new Matrix4f());
        occluder(-2,0,-2,4,12,4,new Matrix4f().translate(-2,12,0));
        occluder(-2,0,-2,4,12,4,new Matrix4f().translate(2,12,0));
        occluder(-1,-2,-2,slim?3:4,12,4,arm(true,age,slim));
        occluder(slim?-2:-3,-2,-2,slim?3:4,12,4,arm(false,age,slim));
        for(var accessory:accessories) {
            if(accessory.slots.contains(CosmeticSlot.NAMETAG))continue; // Nameplates are outside this model viewport.
            var mesh=meshes.computeIfAbsent(accessory,WardrobePreviewPicking::mesh);
            if(mesh.animation!=null)ShoulderPetFeatureRenderer.animate(mesh.bones,mesh.animation,age/20f);
            if(accessory.slots.contains(CosmeticSlot.LEFT_ARM)) {
                poseArm(mesh.root.getChild("left"),true,age,slim);
                poseArm(mesh.root.getChild("right"),false,age,slim);
            }
            submit(mesh.root,WardrobeItem.of(accessory),new Matrix4f(),mesh.texture);
        }
        if(cape!=null&&!CapeObstruction.wardrobeBlocks(accessories)) {
            var data=new MeshDefinition();
            data.getRoot().addOrReplaceChild("cape",CubeListBuilder.create().texOffs(0,0).addBox(-5,0,-1,10,16,1),PartPose.ZERO);
            submit(LayerDefinition.create(data,64,32).bakeRoot(),WardrobeItem.of(cape),
                    new Matrix4f().translate(0,0,.125f).rotateX((float)Math.toRadians(legacy?8:14)).rotateY((float)Math.PI),null);
        }
        if(aura!=null) {
            var quads=switch(aura) {
                case HEXWIND->HexwindGeometry.frame(age,true);
                case PIXEL_SNOWFLAKES->PixelSnowflakesGeometry.frame(age,true);
                case GOLD_SPARK->GoldSparkGeometry.frame(age,true);
                case PIXEL_STARS->PixelStarsGeometry.frame(age,true);
            };
            for(var q:quads) {
                var a=point(q.a().x(),1.501f-q.a().y(),q.a().z(),0,0,new Matrix4f());
                var b=point(q.b().x(),1.501f-q.b().y(),q.b().z(),0,0,new Matrix4f());
                var c=point(q.c().x(),1.501f-q.c().y(),q.c().z(),0,0,new Matrix4f());
                var d=point(q.d().x(),1.501f-q.d().y(),q.d().z(),0,0,new Matrix4f());
                buffer.triangle(WardrobeItem.of(aura),a,b,c,null);buffer.triangle(WardrobeItem.of(aura),a,c,d,null);
            }
        }
    }

    private static Mesh mesh(WardrobeAccessory item) {
        ModelPart root;
        if(item==WardrobeAccessory.SWIM_BANDS) {
            var data=new MeshDefinition();
            data.getRoot().addOrReplaceChild("left",CubeListBuilder.create().texOffs(0,0).addBox(-2,1,-3,6,3,6),PartPose.offset(5,2,0));
            data.getRoot().addOrReplaceChild("right",CubeListBuilder.create().texOffs(0,0).addBox(-4,1,-3,6,3,6),PartPose.offset(-5,2,0));
            root=LayerDefinition.create(data,32,32).bakeRoot();
        } else if(item==WardrobeAccessory.BUNNY_HANDS)root=BunnyHandsFeatureRenderer.model();
        else if(item==WardrobeAccessory.DUCK_HANDS)root=DuckHandsFeatureRenderer.model();
        else if(item.slots.contains(CosmeticSlot.HEAD))root=CowboyHatFeatureRenderer.model(item.id);
        else if(item.slots.contains(CosmeticSlot.BOOTS))root=WhiteKicksFeatureRenderer.model(item.id);
        else if(item.slots.contains(CosmeticSlot.PET))root=ShoulderPetFeatureRenderer.model(item.id);
        else if(item==WardrobeAccessory.STEGGY||item==WardrobeAccessory.RIBCAGE)root=RibcageFeatureRenderer.model(item.id);
        else root=BackpackFeatureRenderer.model(item.id);
        var bones=new HashMap<String,ModelPart>();
        ShoulderPetAnimation animation=null;
        if(item!=WardrobeAccessory.SWIM_BANDS)for(var bone:BedrockCosmeticGeometry.load(item.id)) {
            ModelPart parent;
            if(bone.parent()!=null)parent=bones.get(bone.parent());
            else parent=root.getChild(switch(bone.name()){
                case "bipedLeftArm","bipedLeftLeg"->"left";
                case "bipedRightArm","bipedRightLeg"->"right";
                case "bipedHead"->"head";
                case "bipedBody"->"body";
                default->"torso";
            });
            bones.put(bone.name(),parent.getChild(bone.name()));
        }
        if(item.slots.contains(CosmeticSlot.PET)||item==WardrobeAccessory.STEGGY||item==WardrobeAccessory.BLACK_HALO||
                item==WardrobeAccessory.BUNNY_HANDS||item==WardrobeAccessory.DUCK_HANDS||item==WardrobeAccessory.SNOW_FEATHERS)
            animation=new ShoulderPetAnimation(item.id);
        BufferedImage texture=null;
        try(var in=WardrobePreviewPicking.class.getResourceAsStream("/assets/axial_cosmetics/textures/entity/accessories/"+item.id+".png")) {
            if(in!=null)texture=ImageIO.read(in);
        }catch(java.io.IOException e){throw new IllegalStateException("Could not read preview picking texture: "+item.id,e);}
        return new Mesh(root,Map.copyOf(bones),animation,texture);
    }
    private Matrix4f arm(boolean left,float age,boolean slim) {
        float sign=left?-1:1;
        return new Matrix4f().translate(left?5:-5,slim?2.5f:2,0)
                .rotateZ(legacy?0:sign*((float)Math.cos(age*.09f)*.05f+.05f))
                .rotateX(legacy?0:sign*(float)Math.sin(age*.067f)*.05f);
    }
    private void poseArm(ModelPart part,boolean left,float age,boolean slim) {
        part.resetPose();part.y=slim?2.5f:2;
        float sign=left?-1:1;
        part.zRot=legacy?0:sign*((float)Math.cos(age*.09f)*.05f+.05f);
        part.xRot=legacy?0:sign*(float)Math.sin(age*.067f)*.05f;
    }
    private void submit(ModelPart model,WardrobeItem owner,Matrix4f transform,BufferedImage texture) {
        model.visit(new PoseStack(),(entry,path,index,cube)->{
            var matrix=new Matrix4f(transform).mul(entry.pose());
            for(var face:cube.polygons) {
                var v=face.vertices();
                var a=point(v[0].worldX(),v[0].worldY(),v[0].worldZ(),v[0].u(),v[0].v(),matrix);
                var b=point(v[1].worldX(),v[1].worldY(),v[1].worldZ(),v[1].u(),v[1].v(),matrix);
                var c=point(v[2].worldX(),v[2].worldY(),v[2].worldZ(),v[2].u(),v[2].v(),matrix);
                var d=point(v[3].worldX(),v[3].worldY(),v[3].worldZ(),v[3].u(),v[3].v(),matrix);
                buffer.triangle(owner,a,b,c,texture);buffer.triangle(owner,a,c,d,texture);
            }
        });
    }
    private WardrobePickBuffer.Vertex point(float x,float y,float z,float u,float v,Matrix4f local) {
        var p=local.transformPosition(x,y,z,new Vector3f());projection.transformPosition(p);
        return new WardrobePickBuffer.Vertex(bounds.x()+bounds.width()/2f+p.x*scale,
                bounds.y()+bounds.height()/2f+p.y*scale,legacy?-p.z:p.z,u,v);
    }
    private void occluder(float x,float y,float z,float w,float h,float d,Matrix4f local) {
        var vertices=new WardrobePickBuffer.Vertex[8];
        for(int i=0;i<8;i++)vertices[i]=point((x+((i&1)==0?0:w))/16,(y+((i&2)==0?0:h))/16,(z+((i&4)==0?0:d))/16,0,0,
                new Matrix4f(local).setTranslation(local.m30()/16,local.m31()/16,local.m32()/16));
        for(int[] face:new int[][]{{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}}) {
            buffer.triangle(null,vertices[face[0]],vertices[face[1]],vertices[face[2]],null);
            buffer.triangle(null,vertices[face[0]],vertices[face[2]],vertices[face[3]],null);
        }
    }
}
