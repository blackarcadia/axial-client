package com.axial.cosmetics.client;

import com.axial.cosmetics.AxialCosmetics;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.concurrent.*;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

import static com.axial.cosmetics.client.ModMenuUi.*;

/** Budgeted terrain discovery, shared projections, and cached map textures. */
public final class MinimapRenderer {
    private static final int UNKNOWN=0xFF20252B;
    private static final int HUD_PIXELS=256,FULL_PIXELS=1024;
    private static final Identifier HUD=Identifier.fromNamespaceAndPath(AxialCosmetics.MOD_ID,"dynamic/minimap");
    private static final Identifier OVERVIEW=Identifier.fromNamespaceAndPath(AxialCosmetics.MOD_ID,"dynamic/world_overview");
    private static final Identifier FULL=Identifier.fromNamespaceAndPath(AxialCosmetics.MOD_ID,"dynamic/full_map");
    private static NativeImage hudImage,fullImage,overviewImage;
    private static DynamicTexture hudTexture,fullTexture,overviewTexture;
    private static String worldKey="";
    private static net.minecraft.client.multiplayer.ClientLevel lastWorld;
    private static int sampledTick=Integer.MIN_VALUE,row,column;
    private static final ExecutorService RASTER=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"axial-map-raster");t.setDaemon(true);return t;});
    private record ImageBuild(double x,double z,double scale,long stamp,long generation,boolean circle) { }
    private static Future<ImageBuild> hudBuild,fullBuild;
    private record OverviewBuild(MinimapServerOverview.TextureSnapshot snapshot,long generation) { }
    private static Future<OverviewBuild> overviewBuild;
    private static MinimapServerOverview.TextureSnapshot uploadedOverview;
    private static int lastPreviewTick=Integer.MIN_VALUE;
    private static double fullSpan;
    private static boolean hudReady,fullReady;
    private static int sampleX,sampleZ;
    private static int sampleWidth;
    private static long hudStamp,fullStamp,lastHudUpload,lastFullUpload;
    private static double hudX=Double.NaN,hudZ,hudScale,fullX=Double.NaN,fullZ,fullScale;
    private static boolean hudCircular;
    private MinimapRenderer() { }

    /** Called at connection/world boundaries, before any new overview is rendered. */
    public static void refreshWorld(Minecraft client) {
        lastWorld=client.level;
        worldKey=contextKey(client);
        sampledTick=Integer.MIN_VALUE;row=column=0;hudX=fullX=Double.NaN;hudReady=fullReady=false;
        lastHudUpload=lastFullUpload=0;uploadedOverview=null;lastPreviewTick=Integer.MIN_VALUE;fullSpan=0;
        MinimapServerOverview.beginWorldChange(worldKey);
        MinimapExploration.beginWorldChange();
    }
    private static String contextKey(Minecraft client) {
        return client.level==null?"":WaypointConfig.worldId(client)+"|"+client.level.dimension().identifier();
    }
    /** Runs even when the HUD minimap and full-map screen are closed. */
    public static void tick(Minecraft client) {
        syncWorld(client);
        if(client.level!=null&&client.player!=null) {
            boolean full=client.gui.screen() instanceof MinimapFullScreen,visible=mapVisible(client);
            MinimapServerOverview.tick(visible);
            if(MinimapWork.sample(visible,full,fullSpan,MinimapServerOverview.textureSnapshot()!=null))sample(client);
        }
    }
    public static boolean mapVisible(Minecraft client) {
        if(client.player==null||client.level==null)return false;
        boolean preview=client.gui.screen()!=null&&MinimapWork.recentPreview(client.player.tickCount,lastPreviewTick);
        return MinimapWork.visible(client.gui.screen() instanceof MinimapFullScreen,MinimapConfig.isEnabled(),client.gui.hud.isHidden(),client.gui.screen()!=null,preview);
    }
    public static void syncWorld(Minecraft client) {
        if(lastWorld!=client.level||!worldKey.equals(contextKey(client)))refreshWorld(client);
    }

    public static void render(GuiGraphicsExtractor c,DeltaTracker ticks) {
        Minecraft client=Minecraft.getInstance();
        if(!MinimapConfig.isEnabled()||client.gui.hud.isHidden()||client.player==null||client.level==null||client.gui.screen()!=null)return;
        render(c,client);
    }
    public static void renderPreview(GuiGraphicsExtractor c,Minecraft client){if(MinimapConfig.isEnabled()){if(client.player!=null)lastPreviewTick=client.player.tickCount;render(c,client);}}
    private static void render(GuiGraphicsExtractor c,Minecraft client) {
        int size=Math.min(MinimapConfig.getSize(),Math.min(c.guiWidth()-12,c.guiHeight()-32));
        if(size<16)return;
        int left=Math.clamp(MinimapConfig.getX(c.guiWidth()),6,c.guiWidth()-size-6);
        int top=Math.clamp(MinimapConfig.getY(c.guiHeight()),6,c.guiHeight()-size-26);
        drawHud(c,client,left,top,size);
    }
    public static void renderSettingsPreview(GuiGraphicsExtractor c,Minecraft client,int x,int y,int width,int height) {
        if(client.level==null||client.player==null){label(c,client.font,"Join a world to preview",x+8,y+height/2,MUTED,.85f,width-16,false);return;}
        lastPreviewTick=client.player.tickCount;
        int size=Math.max(16,Math.min(Math.min(width-20,height-32),MinimapConfig.getSize()));
        drawHud(c,client,x+(width-size)/2,y+(height-size-18)/2,size);
    }
    private static void drawHud(GuiGraphicsExtractor c,Minecraft client,int left,int top,int size) {
        if(client.level==null||client.player==null)return;
        update(client);
        boolean circle=MinimapConfig.isCircular();
        double scale=MinimapConfig.zoom()*.75,step=scale*256/HUD_PIXELS;
        var view=new MapViewport(Math.rint(client.player.getX()/step)*step,Math.rint(client.player.getZ()/step)*step,scale);
        if(!circle)frame(c,new ModMenuLayout.Rect(left-3,top-3,size+6,size+6),LINE,PANEL);
        else circle(c,left-3,top-3,size+6,PANEL);
        upload(client,view,false,circle);
        if(hudReady)c.blit(RenderPipelines.GUI_TEXTURED,HUD,left,top,0,0,size,size,HUD_PIXELS,HUD_PIXELS,HUD_PIXELS,HUD_PIXELS);
        c.enableScissor(left,top,left+size,top+size);
        overlays(c,client,view,left,top,size,circle,false);
        c.disableScissor();
        label(c,client.font,"N",left+size/2-3,top+4,BRAND,.85f,12,true);
        if(!client.mouseHandler.isMouseGrabbed())renderZoneTooltip(c,client,view,left,top,size,circle,
                (int)client.mouseHandler.getScaledXPos(client.getWindow()),(int)client.mouseHandler.getScaledYPos(client.getWindow()));
        if(MinimapConfig.showCoordinates()) {
            rounded(c,left-3,top+size+5,size+6,16,PANEL);
            String value=client.player.getBlockX()+"  /  "+client.player.getBlockY()+"  /  "+client.player.getBlockZ();
            int w=UiTypography.width(client.font,value,.75f,false);
            label(c,client.font,value,left+Math.max(2,(size-w)/2),top+size+10,MUTED,.75f,size-4,false);
        }
    }
    public static void renderFullScreen(GuiGraphicsExtractor c,Minecraft client,float x,float z,float scale) {
        int size=Math.max(1,Math.min(c.guiWidth()-48,c.guiHeight()-48));
        renderFullMap(c,client,(c.guiWidth()-size)/2,(c.guiHeight()-size)/2,size,new MapViewport(x,z,scale));
    }
    static void renderFullMap(GuiGraphicsExtractor c,Minecraft client,int left,int top,int size,MapViewport view) {
        if(client.level==null||client.player==null)return;
        update(client);fullSpan=view.scale*256;
        c.enableScissor(left,top,left+size,top+size);
        c.fill(left,top,left+size,top+size,UNKNOWN);
        boolean direct=drawOverview(c,left,top,size,view);
        if(!direct)upload(client,view,true,false);
        if(!direct&&fullReady) {
            // The worker's pixels describe its captured world bounds, not necessarily
            // the current view. Move that texture now rather than waiting for a rebuild.
            drawProjected(c,FULL,MapTextureProjection.raster(view,fullX,fullZ,fullScale,left,top,size));
        }
        overlays(c,client,view,left,top,size,false,true);
        c.disableScissor();
    }
    static void renderZoneTooltip(GuiGraphicsExtractor context,Minecraft client,MapViewport view,int left,int top,int size,boolean circle,int mouseX,int mouseY) {
        if(!inside(mouseX,mouseY,left,top,size,circle,0))return;
        var names=MinimapServerOverview.zoneNamesAt(view.worldX(mouseX,left,size),view.worldZ(mouseY,top,size));
        if(!names.isEmpty())context.setComponentTooltipForNextFrame(client.font,names.stream().<net.minecraft.network.chat.Component>map(net.minecraft.network.chat.Component::literal).toList(),mouseX,mouseY);
    }

    private static void update(Minecraft client) {
        syncWorld(client);
    }
    private static void sample(Minecraft client) {
        // Live world access stays on the game thread, bounded by time and column count.
        if(sampledTick==client.player.tickCount)return;
        sampledTick=client.player.tickCount;
        if(row==0&&column==0) {
            sampleWidth=Math.max(144,(int)Math.ceil(192*MinimapConfig.zoom()));
            sampleX=client.player.getBlockX()-sampleWidth/2;
            sampleZ=client.player.getBlockZ()-sampleWidth/2;
        }
        MinimapTerrain pixels=MinimapExploration.terrainFor(client);
        BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos(),bedPos=new BlockPos.MutableBlockPos();
        long deadline=System.nanoTime()+350_000;
        int sampled=0,visited=0;
        while(row<sampleWidth&&sampled<256&&visited<8192) {
            if((visited++&15)==0&&System.nanoTime()>=deadline)break;
            int x=sampleX+column,z=sampleZ+row;
            if(++column>=sampleWidth){column=0;row++;}
            if(!pixels.shouldSample(x,z,client.player.tickCount))continue;
            if(!client.level.getChunkSource().hasChunk(x>>4,z>>4))continue;
            sampled++;
            int y=client.level.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;
            pos.set(x,y,z);
            var state=client.level.getBlockState(pos);
            // Look through map-transparent decorations rather than punching holes in terrain.
            for(int depth=0;depth<16&&state.getMapColor(client.level,pos)==MapColor.NONE&&y>client.level.getMinY();depth++) {
                pos.setY(--y);state=client.level.getBlockState(pos);
            }
            MapColor color=state.getMapColor(client.level,pos);
            if(color==MapColor.NONE)continue;
            int north=heightAt(client,x,z-1,y),west=heightAt(client,x-1,z,y);
            int east=heightAt(client,x+1,z,y),south=heightAt(client,x,z+1,y);
            boolean water=state.getFluidState().is(FluidTags.WATER);
            int waterDepth=0,bed=0;
            if(water) {
                // Inspect at most sixteen blocks vertically in this already-loaded column.
                // Keep opaque waterlogged blocks (e.g. slabs) as their own visible surface.
                water=state.getBlock()==net.minecraft.world.level.block.Blocks.WATER;
                if(water) {
                    bedPos.set(pos);
                    while(waterDepth<16&&bedPos.getY()>client.level.getMinY()) {
                        bedPos.setY(bedPos.getY()-1);waterDepth++;
                        var below=client.level.getBlockState(bedPos);
                        if(!below.getFluidState().is(FluidTags.WATER)) {
                            if(!below.isAir())bed=below.getMapColor(client.level,bedPos).calculateARGBColor(MapColor.Brightness.NORMAL);
                            break;
                        }
                    }
                }
            }
            double shade=water?1:MinimapRelief.shade(y,north,east,south,west);
            int argb=MinimapRelief.color(color.calculateARGBColor(MapColor.Brightness.NORMAL),shade,bed,waterDepth);
            MinimapExploration.discover(pixels,x,z,argb);
            pixels.sampled(x,z,client.player.tickCount);
        }
        if(row>=sampleWidth)row=0;
    }

    private static int heightAt(Minecraft client,int x,int z,int fallback) {
        return client.level.getChunkSource().hasChunk(x>>4,z>>4)
                ?client.level.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1:fallback;
    }

    /** Reuse the server raster on the GPU. Pan/zoom only change the quad, never its pixels. */
    private static boolean drawOverview(GuiGraphicsExtractor c,int left,int top,int size,MapViewport view) {
        var snapshot=MinimapServerOverview.textureSnapshot();
        if(view.scale*256<=MinimapWork.DETAIL_SPAN||snapshot==null||!snapshot.opaque)return false;
        if(overviewTexture==null) {
            overviewImage=new NativeImage(512,512,true);
            overviewTexture=new DynamicTexture(()->"axial/world_overview",overviewImage);
            Minecraft.getInstance().getTextureManager().register(OVERVIEW,overviewTexture);
        }
        if(overviewBuild!=null&&overviewBuild.isDone()) {
            try {
                OverviewBuild result=overviewBuild.get();
                if(result.generation==MinimapServerOverview.worldGeneration()) {overviewTexture.upload();uploadedOverview=result.snapshot;}
            } catch(InterruptedException ex){Thread.currentThread().interrupt();}
            catch(ExecutionException ex){org.slf4j.LoggerFactory.getLogger(MinimapRenderer.class).warn("Could not build world overview",ex.getCause());}
            overviewBuild=null;
        }
        if(overviewBuild==null&&uploadedOverview!=snapshot) {
            long generation=MinimapServerOverview.worldGeneration();
            overviewBuild=RASTER.submit(()->{
                for(int z=0;z<snapshot.height;z++)for(int x=0;x<snapshot.width;x++)overviewImage.setPixel(x,z,snapshot.colors[z*snapshot.width+x]);
                return new OverviewBuild(snapshot,generation);
            });
        }
        if(uploadedOverview==null)return false;
        var image=uploadedOverview;
        drawProjected(c,OVERVIEW,MapTextureProjection.worldRect(view,image.minX,image.minZ,
                (double)image.width*image.step,(double)image.height*image.step,left,top,size,image.width/512f,image.height/512f));
        return true;
    }

    private static void drawProjected(GuiGraphicsExtractor context,Identifier texture,MapTextureProjection projection) {
        if(projection!=null)context.blit(texture,projection.left(),projection.top(),projection.right(),projection.bottom(),
                projection.u1(),projection.u2(),projection.v1(),projection.v2());
    }

    private static void upload(Minecraft client,MapViewport view,boolean full,boolean circle) {
        int pixels=full?FULL_PIXELS:HUD_PIXELS;
        if(full&&fullTexture==null){fullImage=new NativeImage(pixels,pixels,true);fullTexture=new DynamicTexture(()->"axial/full_map",fullImage);client.getTextureManager().register(FULL,fullTexture);}
        if(!full&&hudTexture==null){hudImage=new NativeImage(pixels,pixels,true);hudTexture=new DynamicTexture(()->"axial/minimap",hudImage);client.getTextureManager().register(HUD,hudTexture);}
        Future<ImageBuild> pending=full?fullBuild:hudBuild;
        if(pending!=null) {
            if(!pending.isDone())return;
            try {
                ImageBuild result=pending.get();
                if(result.generation==MinimapServerOverview.worldGeneration()) {
                    if(full) {
                        fullTexture.upload();fullReady=true;fullX=result.x;fullZ=result.z;fullScale=result.scale;fullStamp=result.stamp;lastFullUpload=System.currentTimeMillis();
                    } else {
                        hudTexture.upload();hudReady=true;hudX=result.x;hudZ=result.z;hudScale=result.scale;hudStamp=result.stamp;hudCircular=result.circle;lastHudUpload=System.currentTimeMillis();
                    }
                }
            } catch(InterruptedException ex){Thread.currentThread().interrupt();}
            catch(ExecutionException ex){org.slf4j.LoggerFactory.getLogger(MinimapRenderer.class).warn("Could not build map image",ex.getCause());}
            if(full)fullBuild=null;else hudBuild=null;
        }
        long stamp=MinimapExploration.revision()*31+MinimapServerOverview.revision();
        long now=System.currentTimeMillis();
        boolean unchanged=full?view.centerX==fullX&&view.centerZ==fullZ&&view.scale==fullScale&&stamp==fullStamp:
                view.centerX==hudX&&view.centerZ==hudZ&&view.scale==hudScale&&circle==hudCircular&&stamp==hudStamp;
        if(unchanged|| (full?now-lastFullUpload<100:now-lastHudUpload<50))return;
        NativeImage target=full?fullImage:hudImage;
        var local=MinimapExploration.terrainFor(client).reader();
        var server=MinimapServerOverview.terrainReader();
        boolean localDetail=view.scale*256<=MinimapWork.DETAIL_SPAN;
        ImageBuild build=new ImageBuild(view.centerX,view.centerZ,view.scale,stamp,MinimapServerOverview.worldGeneration(),circle);
        Future<ImageBuild> future=RASTER.submit(()->{
            MinimapRaster.paint(pixels,build.x,build.z,build.scale,circle,(x,z)->{
                int color=localDetail?local.applyAsInt(x,z):server.applyAsInt(x,z);
                if(color==0)color=localDetail?server.applyAsInt(x,z):local.applyAsInt(x,z);
                return color==0?UNKNOWN:color;
            },target::setPixel);
            return build;
        });
        if(full)fullBuild=future;else hudBuild=future;
    }
    private static void overlays(GuiGraphicsExtractor c,Minecraft client,MapViewport view,int left,int top,int size,boolean circle,boolean names) {
        MinimapServerOverview.renderHudOverlays(c,left,top,size,256,view.centerX,view.centerZ,(float)view.scale,circle,names);
        if(WaypointConfig.enabled())for(var e:WaypointConfig.visibleFor(client)) {
            int x=(int)Math.round(view.pixelX(e.x()+.5,left,size)),y=(int)Math.round(view.pixelZ(e.z()+.5,top,size));
            if(!inside(x,y,left,top,size,circle,6))continue;
            ModMenuUi.circle(c,x-4,y-4,9,0xFF101419);ModMenuUi.circle(c,x-2,y-2,5,e.color());
            if(names||MinimapConfig.showWaypointNames()) {
                int edge=left+size;
                if(circle){double radius=size/2.0-2,dy=Math.max(Math.abs(y-3-top-size/2.0),Math.abs(y+5-top-size/2.0));edge=left+size/2+(int)Math.sqrt(Math.max(0,radius*radius-dy*dy));}
                label(c,client.font,e.name(),x+7,y-3,INK,.75f,Math.max(0,edge-x-10),false);
            }
        }
        var death=MinimapExploration.deathFor(client);
        if(death!=null&&MinimapConfig.showDeath()) {
            int x=(int)Math.round(view.pixelX(death.x(),left,size)),y=(int)Math.round(view.pixelZ(death.z(),top,size));
            if(inside(x,y,left,top,size,circle,6)){label(c,client.font,"X",x-3,y-4,RED,.9f,10,true);}
        }
        int x=(int)Math.round(view.pixelX(client.player.getX(),left,size)),y=(int)Math.round(view.pixelZ(client.player.getZ(),top,size));
        if(inside(x,y,left,top,size,circle,8)) {
            ModMenuUi.circle(c,x-5,y-5,11,0xFF14171B);ModMenuUi.circle(c,x-3,y-3,7,INK);
            double angle=Math.toRadians(client.player.getYRot());
            int tx=x-(int)Math.round(Math.sin(angle)*9),ty=y+(int)Math.round(Math.cos(angle)*9);
            ModMenuUi.circle(c,tx-2,ty-2,4,BRAND);
        }
    }
    private static boolean inside(int x,int y,int l,int t,int size,boolean circle,int pad) {
        return x>=l+pad&&x<l+size-pad&&y>=t+pad&&y<t+size-pad&&(!circle||Math.hypot(x-l-size/2.0,y-t-size/2.0)<size/2.0-pad);
    }
}
