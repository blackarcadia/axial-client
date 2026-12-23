package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.util.SkinTextures;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Separate PNG upload and username import, with a preview before Save or Save & Use. */
final class SkinEditScreen extends Screen implements TitleScreenBackdrop {
    private final AccountSkinScreen parent;
    private final SkinLibrary.Entry editing;
    private final SkinPreviewTexture texture=new SkinPreviewTexture();
    private MinecraftSkinService.Skin selected;
    private MinecraftSkinService.Variant variant;
    private SkinTextures local;
    private PlayerSkinWidget preview;
    private String skinName,pathValue="",usernameValue="",status="Upload a skin or enter a Java username.";
    private SkinManagerLayout layout;
    private TextFieldWidget path,name;
    private ButtonWidget save,use,fetch;
    private boolean busy,loaded,uploadOnOpen,usernameOnOpen;
    private int generation;
    private MenuAnimation animation;
    private boolean reopen=true;
    private static net.minecraft.text.Text uiText(String value){return UiTypography.text(value,1,false);}
    SkinEditScreen(AccountSkinScreen parent,SkinLibrary.Entry editing,MinecraftSkinService.Skin initial,MinecraftSkinService.Variant variant){
        super(uiText(editing==null?"New skin":"Edit skin"));this.parent=parent;this.editing=editing;selected=initial;
        skinName=editing==null?(initial==null?"":"Current skin"):editing.name();this.variant=editing==null?(variant==null?MinecraftSkinService.Variant.CLASSIC:variant):editing.variant();
    }
    SkinEditScreen startWithPng(){uploadOnOpen=true;return this;}
    SkinEditScreen startWithUsername(){usernameOnOpen=true;return this;}
    @Override protected void init(){
        if(reopen){animation=new MenuAnimation();reopen=false;}
        layout=new SkinManagerLayout(width,height);rebuild();
        if(!loaded){
            loaded=true;
            if(!uploadOnOpen&&editing!=null)load(true);
            else if(!uploadOnOpen&&selected!=null)load(false);
        }
        if(usernameOnOpen){usernameOnOpen=false;setInitialFocus(path);}
    }
    private void rebuild(){
        clearChildren();var r=layout.preview;
        preview=new PlayerSkinWidget(r.width(),r.height(),client.getEntityModelLoader(),()->local==null?parent.current():local);
        preview.setPosition(r.x(),r.y());addDrawableChild(preview);
        r=layout.name;name=new TextFieldWidget(textRenderer,r.x()+4,r.y()+(r.height()-9)/2,r.width()-8,10,uiText("Skin name"));
        styleField(name);
        name.setMaxLength(64);name.setText(skinName);name.setPlaceholder(uiText("Skin name"));name.setEditable(!busy);name.setChangedListener(value->{skinName=value;updateButtons();});addDrawableChild(name);
        button("Upload Skin",layout.source,this::browse,!busy);
        r=layout.path;path=new TextFieldWidget(textRenderer,r.x()+4,r.y()+(r.height()-9)/2,r.width()-8,10,uiText("Java username"));
        styleField(path);path.setMaxLength(16);path.setText(usernameValue);path.setPlaceholder(uiText("Java username"));path.setEditable(!busy);
        // Typing a name must not discard the PNG or skin currently being previewed.
        path.setChangedListener(value->{usernameValue=value;updateButtons();});addDrawableChild(path);
        fetch=button("Import from username",layout.browse,this::fetchUsername,false);
        button(variant==MinecraftSkinService.Variant.SLIM?"Model: Slim":"Model: Classic (wide)",layout.variant,()->{
            if(selected!=null&&selected.height()==32){status="Legacy skins use Classic.";return;}
            variant=variant==MinecraftSkinService.Variant.SLIM?MinecraftSkinService.Variant.CLASSIC:MinecraftSkinService.Variant.SLIM;
            if(local!=null)local=texture.skin(variant);rebuild();
        },!busy);
        save=button("Save",layout.apply,()->save(false),false);use=button("Save & Use",layout.reset,()->save(true),false);
        button("Cancel",layout.back,this::close,!busy);updateButtons();
    }
    private static void styleField(TextFieldWidget field){
        field.setDrawsBackground(false);field.setEditableColor(INK);
        field.setRenderTextProvider((value,index)->uiText(value).asOrderedText());
    }
    private void fetchUsername(){
        if(busy||animation.closing())return;uploadOnOpen=false;
        String input=usernameValue;busy=true;status="Fetching player skin...";rebuild();int job=generation;
        CompletableFuture.supplyAsync(()->{try{return new PlayerSkinLookup().lookup(input);}catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}})
            .whenComplete((result,error)->MinecraftClient.getInstance().execute(()->{
                if(job!=generation||client.currentScreen!=this)return;busy=false;
                if(error!=null){status=AccountSkinScreen.error(error);rebuild();return;}
                selected=result.skin().skin();variant=result.skin().variant();
                if(skinName.isBlank())skinName=result.name();
                load(false);
            }));
    }
    private void updateButtons(){
        boolean valid=!busy&&!skinName.isBlank()&&selected!=null;
        if(save!=null)save.active=valid;if(use!=null)use.active=valid;
        if(fetch!=null)fetch.active=!busy&&usernameValue.strip().matches("[A-Za-z0-9_]{1,16}");
    }
    private ButtonWidget button(String label,SkinManagerLayout.Rect r,Runnable action,boolean enabled){
        var b=addDrawableChild(new SkinMenuButton(r.x(),r.y(),r.width(),r.height(),label,action));b.active=enabled;return b;
    }
    private void browse(){
        if(busy||animation.closing())return;uploadOnOpen=false;
        busy=true;status="Choose a PNG skin.";rebuild();int job=generation;
        CompletableFuture.supplyAsync(()->{try(var stack=org.lwjgl.system.MemoryStack.stackPush()){
            var filters=stack.mallocPointer(1);filters.put(0,stack.UTF8("*.png"));
            return org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_openFileDialog("Choose Minecraft skin",pathValue.isBlank()?null:pathValue,filters,"PNG skin",false);
        }}).whenComplete((file,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;busy=false;
            if(error!=null){status="Could not open the PNG picker. Try again.";rebuild();return;}
            if(file==null){status="No file selected.";rebuild();return;}
            pathValue=file;selected=null;local=null;
            if(skinName.isBlank()){String filename=Path.of(file).getFileName().toString();skinName=filename.replaceFirst("(?i)\\.png$","");if(skinName.length()>64)skinName=skinName.substring(0,64);}
            load(false);
        }));
    }
    private void load(boolean fromLibrary){
        busy=true;status="Loading preview...";rebuild();int job=generation;String file=pathValue;var existing=selected;
        CompletableFuture.supplyAsync(()->{try{
            var skin=fromLibrary?parent.library.skin(editing):existing!=null?existing:MinecraftSkinService.read(Path.of(file));
            return new Loaded(skin,SkinPreviewPixels.decode(skin));
        }catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}}).whenComplete((result,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;busy=false;
            if(error!=null){selected=null;status=AccountSkinScreen.error(error);rebuild();return;}
            selected=result.skin();if(selected.height()==32)variant=MinecraftSkinService.Variant.CLASSIC;
            try{local=texture.upload(result.pixels(),variant);status="Save to your library, or Save & Use.";}catch(Exception ex){selected=null;status="Could not preview the PNG.";}
            rebuild();
        }));
    }
    private void save(boolean apply){
        if(busy)return;
        if(selected==null)return;
        var skin=selected;var model=variant;String label=skinName;
        busy=true;status=apply?"Saving and applying skin...":"Saving skin...";rebuild();int job=generation;
        CompletableFuture.supplyAsync(()->{try{
            var entry=parent.library.save(editing==null?null:editing.id(),label,skin,model);
            if(apply){
                try{AccountSkinAccess.change(parent.store,parent.account,skin,model);}
                catch(Exception ex){return new Saved(entry,ex,false);}
                try{parent.library.used(parent.account.uuid(),entry.id());}catch(java.io.IOException ex){return new Saved(entry,ex,true);}
            }
            return new Saved(entry,null,apply);
        }catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}}).whenComplete((result,error)->MinecraftClient.getInstance().execute(()->{
            if(job!=generation||client.currentScreen!=this)return;busy=false;
            if(error!=null){status=AccountSkinScreen.error(error);rebuild();return;}
            if(result.applied())parent.notifyChanged();
            parent.saved(result.error()!=null?(result.applied()?"Skin applied; could not save the active marker.":"Skin saved. "+AccountSkinScreen.error(result.error())):result.applied()?"Skin saved and applied. Rejoin to refresh in game.":"Skin saved to your library.");
            client.setScreen(parent);
        }));
    }
    @Override public void close(){if(!busy)animation.close();}
    @Override public net.minecraft.client.gui.screen.TitleScreen renderedTitleScreen() { return parent.renderedTitleScreen(); }
    @Override public void tick(){
        if(animation.finished()){client.setScreen(parent);return;}
        if(uploadOnOpen&&!busy&&!animation.closing()&&animation.progress()>=.999f){uploadOnOpen=false;browse();}
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(animation.closing()||animation.progress()<.999f)return true;
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        return animation.closing()||super.keyPressed(key,scan,modifiers);
    }
    @Override public void removed(){reopen=true;generation++;texture.close();local=null;loaded=false;}
    // Minecraft 1.21 calls this again from super.render; draw it once before our controls instead.
    @Override public void renderBackground(DrawContext context,int mouseX,int mouseY,float delta) {}
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){
        parent.drawMenuBackdrop(context,mouseX,mouseY,delta);
        float progress=animation.progress();
        float previousOpacity=opacity(progress),scale=.97f+.03f*progress;
        float cx=layout.panel.x()+layout.panel.width()/2f,cy=layout.panel.y()+layout.panel.height()/2f;
        context.getMatrices().push();
        try{
            context.getMatrices().translate(cx,cy+(1-progress)*6,0);context.getMatrices().scale(scale,scale,1);context.getMatrices().translate(-cx,-cy,0);
            drawPanel(context,progress<.999f||animation.closing()?-1:mouseX,progress<.999f||animation.closing()?-1:mouseY,delta);
        }finally{context.getMatrices().pop();opacity(previousOpacity);}
    }
    private void drawPanel(DrawContext context,int mouseX,int mouseY,float delta){
        var p=layout.panel;
        if(preview!=null)preview.visible=!animation.closing()&&animation.progress()>=.999f;
        name.setAlpha(animation.progress());path.setAlpha(animation.progress());
        ModMenuUi.frame(context,new ModMenuLayout.Rect(p.x(),p.y(),p.width(),p.height()),PANEL_BORDER,PANEL);
        MenuHeader.draw(context,textRenderer,p.x()+8,p.y()+2,p.width()-16,28,editing==null?"NEW SKIN":"EDIT SKIN");
        ModMenuUi.label(context,textRenderer,status,layout.path.x(),layout.apply.bottom()+8,MUTED,.7f,layout.path.width(),false);
        for(var field:new TextFieldWidget[]{name,path}){
            var r=field==name?layout.name:layout.path;
            ModMenuUi.frame(context,new ModMenuLayout.Rect(r.x(),r.y(),r.width(),r.height()),field.isFocused()?FOCUS:LINE,FIELD);
        }
        super.render(context,mouseX,mouseY,delta);
    }
    private record Loaded(MinecraftSkinService.Skin skin,int[] pixels){}
    private record Saved(SkinLibrary.Entry entry,Exception error,boolean applied){}
}
