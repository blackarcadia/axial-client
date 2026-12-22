package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Skin changes are explicit and scoped to the selected saved account. */
final class AccountSkinScreen extends Screen {
    private final AccountsScreen parent;
    private final AccountStore store;
    private final AccountStore.Entry account;
    private final Supplier<SkinTextures> current;
    private final Runnable changed;
    private final Identifier texture=Identifier.of("axial_cosmetics","skin-preview/"+java.util.UUID.randomUUID());
    private SkinTextures local;
    private MinecraftSkinService.Skin selected;
    private MinecraftSkinService.Variant variant=MinecraftSkinService.Variant.CLASSIC;
    private String pathValue="",status="Choose a 64 x 64 or 64 x 32 PNG.";
    private SkinManagerLayout layout;
    private TextFieldWidget path;
    private ButtonWidget applyButton;
    private boolean busy,confirmReset,registered;
    private int generation;

    private static net.minecraft.text.Text uiText(String value){return UiTypography.text(value,1,false);}
    AccountSkinScreen(AccountsScreen parent,AccountStore store,AccountStore.Entry account,Supplier<SkinTextures> current,Runnable changed){
        super(uiText("Manage skin"));this.parent=parent;this.store=store;this.account=account;this.current=current;this.changed=changed;
    }
    @Override protected void init(){layout=new SkinManagerLayout(width,height);rebuild();}
    private void rebuild(){
        clearChildren();
        var r=layout.preview;
        var preview=new PlayerSkinWidget(r.width(),r.height(),client.getLoadedEntityModels(),()->local==null?current.get():local);
        preview.setPosition(r.x(),r.y());addDrawableChild(preview);
        r=layout.path;
        path=new TextFieldWidget(textRenderer,r.x(),r.y(),r.width(),r.height(),uiText("Skin PNG file"));
        path.setMaxLength(4096);path.setText(pathValue);path.setPlaceholder(uiText("Path to skin PNG"));path.setEditable(!busy);
        path.setChangedListener(value->{pathValue=value;selected=null;confirmReset=false;if(applyButton!=null){applyButton.active=!busy&&!value.isBlank();applyButton.setMessage(uiText("Preview skin"));}});addDrawableChild(path);
        button("Choose PNG...",layout.browse,this::browse,!busy);
        button(variant==MinecraftSkinService.Variant.CLASSIC?"Model: Classic (wide)":"Model: Slim",layout.variant,()->{
            if(selected!=null&&selected.height()==32){status="Legacy skins use the Classic model.";return;}
            variant=variant==MinecraftSkinService.Variant.CLASSIC?MinecraftSkinService.Variant.SLIM:MinecraftSkinService.Variant.CLASSIC;
            updateLocal();confirmReset=false;rebuild();
        },!busy);
        applyButton=button(selected==null?"Preview skin":"Apply skin",layout.apply,()->change(false),!busy&&!pathValue.isBlank());
        button(confirmReset?"Confirm reset":"Reset skin",layout.reset,()->{
            if(!confirmReset){confirmReset=true;status="Reset "+account.name()+" to their default skin?";rebuild();}else change(true);
        },!busy);
        button("Back",layout.back,this::close,!busy);
    }
    private ButtonWidget button(String label,SkinManagerLayout.Rect r,Runnable action,boolean enabled){
        var b=addDrawableChild(ButtonWidget.builder(uiText(label),ignored->action.run()).dimensions(r.x(),r.y(),r.width(),r.height()).build());b.active=enabled;return b;
    }
    private void browse(){
        busy=true;status="Choose a skin PNG in the file picker.";rebuild();int job=++generation;
        CompletableFuture.supplyAsync(()->{
            try(var stack=org.lwjgl.system.MemoryStack.stackPush()){
                var filters=stack.mallocPointer(1);filters.put(0,stack.UTF8("*.png"));
                return org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_openFileDialog("Choose Minecraft skin",pathValue.isBlank()?null:pathValue,filters,"PNG skin",false);
            }
        }).whenComplete((file,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;
            busy=false;
            if(error!=null){status="File picker unavailable. Paste a PNG file path above.";rebuild();return;}
            if(file==null){status="No file selected.";rebuild();return;}
            pathValue=file;load();
        }));
    }
    private void load(){
        busy=true;status="Reading skin...";rebuild();int job=++generation;String file=pathValue;
        CompletableFuture.supplyAsync(()->{
            try {var skin=MinecraftSkinService.read(Path.of(file));return new Loaded(skin,SkinPreviewPixels.decode(skin));}
            catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}
        }).whenComplete((loaded,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;
            busy=false;
            if(error!=null){selected=null;status=message(error);rebuild();return;}
            selected=loaded.skin();if(selected.height()==32)variant=MinecraftSkinService.Variant.CLASSIC;
            try {
                var image=new NativeImage(64,64,false);
                for(int y=0;y<64;y++)for(int x=0;x<64;x++)image.setColorArgb(x,y,loaded.pixels()[y*64+x]);
                var nativeTexture=new NativeImageBackedTexture(()->"Axial skin preview",image);
                client.getTextureManager().registerTexture(texture,nativeTexture);registered=true;nativeTexture.upload();updateLocal();
                status="Preview ready. Apply to "+account.name()+"?";
            }catch(Exception ex){selected=null;status="Could not preview this PNG. Choose another skin.";}
            rebuild();
        }));
    }
    private void updateLocal(){
        if(!registered||selected==null)return;
        local=new SkinTextures(new AssetInfo.TextureAssetInfo(texture,texture),null,null,variant==MinecraftSkinService.Variant.SLIM?PlayerSkinType.SLIM:PlayerSkinType.WIDE,false);
    }
    private void change(boolean reset){
        if(busy)return;
        if(!reset&&selected==null){load();return;}
        var skin=reset?null:selected;var model=variant;
        busy=true;confirmReset=false;status=reset?"Resetting skin...":"Applying skin...";rebuild();int job=++generation;
        CompletableFuture.runAsync(()->{
            try {AccountSkinAccess.change(store,account,skin,model);}
            catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}
        }).whenComplete((ignored,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;
            busy=false;
            if(error!=null)status=message(error);
            else {
                if(reset){local=null;selected=null;pathValue="";if(registered){client.getTextureManager().destroyTexture(texture);registered=false;}}
                changed.run();status="Skin updated. Rejoin to refresh in game.";
            }
            rebuild();
        }));
    }
    private static String message(Throwable error){
        while(error.getCause()!=null)error=error.getCause();
        return error instanceof MinecraftSkinService.SkinError?error.getMessage():"Could not update skin. Check the file and connection.";
    }
    @Override public void close(){if(!busy)client.setScreen(parent);}
    @Override public void removed(){generation++;if(registered){client.getTextureManager().destroyTexture(texture);registered=false;local=null;}}
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){
        MenuBackgroundRenderer.draw(context,this);var p=layout.panel;
        ModMenuUi.frame(context,new ModMenuLayout.Rect(p.x(),p.y(),p.width(),p.height()),PANEL_BORDER,PANEL);
        MenuHeader.draw(context,textRenderer,p.x()+8,p.y()+2,p.width()-16,28,"SKIN: "+account.name());
        ModMenuUi.label(context,textRenderer,status,layout.path.x(),layout.apply.bottom()+8,MUTED,.75f,layout.path.width(),false);
        super.render(context,mouseX,mouseY,delta);
    }
    private record Loaded(MinecraftSkinService.Skin skin,int[] pixels){}
}
