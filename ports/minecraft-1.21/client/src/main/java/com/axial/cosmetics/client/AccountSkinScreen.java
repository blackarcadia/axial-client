package com.axial.cosmetics.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.util.SkinTextures;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import static com.axial.cosmetics.client.ModMenuUi.*;

/** Launcher-style skin library: persistent cards, current skin, defaults and explicit Use actions. */
final class AccountSkinScreen extends Screen implements TitleScreenBackdrop {
    private final AccountsScreen parent;
    final AccountStore store;
    final AccountStore.Entry account;
    final SkinLibrary library;
    private final Supplier<SkinTextures> current;
    private final Runnable changed;
    private SkinLibrary.Snapshot snapshot=new SkinLibrary.Snapshot(List.of(),Map.of());
    private final Map<String,SkinTextures> appearances=new HashMap<>();
    private final Map<String,SkinPreviewTexture> textures=new HashMap<>();
    private final Set<String> loading=new HashSet<>();
    private record CardPreview(Choice choice,SkinLibraryLayout.Rect bounds){}
    private final Map<PlayerSkinWidget,CardPreview> previews=new HashMap<>();
    private List<Choice> visible=List.of();
    private SkinLibraryLayout layout;
    private Choice menu;
    private boolean busy,confirmDelete,confirmReset;
    private int page,generation;
    private MenuAnimation animation;
    private boolean reopen=true;
    private String status="Your skin library";
    record Choice(String id,String name,MinecraftSkinService.Variant variant,SkinLibrary.Entry saved,SkinLibrary.Preset preset){}
    private static net.minecraft.text.Text uiText(String text){return UiTypography.text(text,1,false);}
    AccountSkinScreen(AccountsScreen parent,AccountStore store,AccountStore.Entry account,Supplier<SkinTextures> current,Runnable changed){
        super(uiText("Skins"));this.parent=parent;this.store=store;this.account=account;this.current=current;this.changed=changed;library=store.skins();
    }
    @Override protected void init(){
        if(reopen){animation=new MenuAnimation();reopen=false;}
        layout=new SkinLibraryLayout(width,height);menu=null;
        try{snapshot=library.load();}catch(Exception ex){status="Could not read your skin library.";}
        rebuild();
    }
    private List<Choice> choices(){
        var list=new ArrayList<Choice>();list.add(new Choice("current","Current skin",MinecraftSkinService.Variant.CLASSIC,null,null));
        for(var e:snapshot.entries())list.add(new Choice(e.id(),e.name(),e.variant(),e,null));
        for(var e:SkinLibrary.DEFAULTS)list.add(new Choice(e.id(),e.name(),e.variant(),null,e));
        return list;
    }
    private void rebuild(){
        clearChildren();previews.clear();
        var all=choices();int pages=Math.max(1,(all.size()+layout.pageSize-1)/layout.pageSize);page=Math.min(page,pages-1);
        visible=all.stream().skip((long)page*layout.pageSize).limit(layout.pageSize).toList();
        button("Upload Skin",layout.upload,()->{menu=null;client.setScreen(new SkinEditScreen(this,null,null,null).startWithPng());},!busy&&menu==null);
        button("Username",layout.username,()->{menu=null;client.setScreen(new SkinEditScreen(this,null,null,null).startWithUsername());},!busy&&menu==null);
        button("Back",layout.back,this::close,!busy);
        button("<",layout.previous,()->{page--;menu=null;rebuild();},!busy&&page>0);
        button(">",layout.next,()->{page++;menu=null;rebuild();},!busy&&page+1<pages);
        for(int i=0;i<visible.size();i++){
            var choice=visible.get(i);var card=layout.card(i);var r=layout.preview(card);
            var preview=new PlayerSkinWidget(r.width(),r.height(),client.getEntityModelLoader(),()->appearance(choice));
            preview.setPosition(r.x(),r.y());addDrawableChild(preview);previews.put(preview,new CardPreview(choice,r));
            if(!choice.id().equals("current"))requestPreview(choice);
            boolean used=choice.id().equals(snapshot.active().get(account.uuid()));
            button(choice.id().equals("current")?"Save current":used?"In use":"Use",layout.use(card),()->{if(choice.id().equals("current"))captureCurrent();else use(choice);},!busy&&menu==null&&!used);
            button("...",layout.more(card),()->{menu=choice;confirmDelete=false;confirmReset=false;rebuild();},!busy&&menu==null);
        }
        if(menu!=null){
            int index=visible.indexOf(menu);var popup=layout.popup(layout.card(index),menu.id().equals("current")?3:menu.saved()==null?2:4);int y=popup.y()+2;
            if(menu.id().equals("current")){
                button("Import launcher",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),this::importLauncher,!busy);y+=20;
                button(confirmReset?"Confirm reset":"Reset to default",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),this::reset,!busy);y+=20;
            }
            if(menu.saved()!=null){button("Edit",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),()->edit(menu.saved(),null,null),!busy);y+=20;}
            if(!menu.id().equals("current")){button("Duplicate",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),()->duplicate(menu),!busy);y+=20;}
            if(menu.saved()!=null){button(confirmDelete?"Confirm delete":"Delete",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),()->remove(menu),!busy);y+=20;}
            button("Close",new SkinLibraryLayout.Rect(popup.x()+2,y,102,18),()->{menu=null;rebuild();},!busy);
        }
    }
    private void button(String text,SkinLibraryLayout.Rect r,Runnable action,boolean enabled){
        var b=addDrawableChild(new SkinMenuButton(r.x(),r.y(),r.width(),r.height(),text,action));b.active=enabled;
    }
    private SkinTextures appearance(Choice c){return c.id().equals("current")?current.get():appearances.getOrDefault(c.id(),current.get());}
    private MinecraftSkinService.Skin png(Choice choice)throws Exception{
        if(choice.saved()!=null)return library.skin(choice.saved());
        try(var stream=getClass().getResourceAsStream(choice.preset().resource())){
            if(stream==null)throw new java.io.IOException("Default skin unavailable");
            return MinecraftSkinService.read(stream.readNBytes(MinecraftSkinService.MAX_PNG_BYTES+1));
        }
    }
    private void requestPreview(Choice choice){
        if(appearances.containsKey(choice.id())||!loading.add(choice.id()))return;int job=generation;
        CompletableFuture.supplyAsync(()->{try{return SkinPreviewPixels.decode(png(choice));}catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}})
            .whenComplete((pixels,error)->MinecraftClient.getInstance().execute(()->{
                if(job!=generation||client.currentScreen!=this)return;loading.remove(choice.id());
                if(error==null){try{var texture=new SkinPreviewTexture();appearances.put(choice.id(),texture.upload(pixels,choice.variant()));textures.put(choice.id(),texture);}catch(Exception ignored){status="Could not preview a saved skin.";}}
            }));
    }
    private void edit(SkinLibrary.Entry entry,MinecraftSkinService.Skin skin,MinecraftSkinService.Variant variant){
        menu=null;client.setScreen(new SkinEditScreen(this,entry,skin,variant));
    }
    void saved(String message){status=message;page=0;}
    void notifyChanged(){changed.run();}
    SkinTextures current(){return current.get();}
    private void use(Choice choice){
        run("Applying "+choice.name()+"...",()->{var skin=png(choice);AccountSkinAccess.change(store,account,skin,choice.variant());try{library.used(account.uuid(),choice.id());return true;}catch(java.io.IOException ex){return false;}},recorded->{changed.run();status=recorded?"Skin changed. Rejoin to refresh in game.":"Skin applied; could not save the active marker.";});
    }
    private void captureCurrent(){
        run("Loading current skin...",()->AccountSkinAccess.current(store,account),result->{
            if(result==null){status="Your account uses a default skin. Choose one below.";return;}
            edit(null,result.skin(),result.variant());
        });
    }
    private void importLauncher(){
        run("Importing Minecraft launcher skins...",()->{
            var imported=new ArrayList<LauncherSkinImport.Imported>();for(var file:LauncherSkinImport.locations())imported.addAll(LauncherSkinImport.read(file));
            return LauncherSkinImport.copy(library,imported);
        },count->{menu=null;page=0;status=count==0?"No new launcher skins found. Use New skin to add a PNG.":"Imported "+count+" launcher skins.";});
    }
    private void reset(){
        if(!confirmReset){confirmReset=true;status="Reset your Minecraft skin? Click Confirm reset.";rebuild();return;}
        run("Resetting account skin...",()->{AccountSkinAccess.change(store,account,null,MinecraftSkinService.Variant.CLASSIC);try{library.used(account.uuid(),null);return true;}catch(java.io.IOException ex){return false;}},recorded->{changed.run();menu=null;status=recorded?"Default skin restored.":"Default restored; could not save the active marker.";});
    }
    private void duplicate(Choice choice){
        run("Duplicating skin...",()->library.save(null,SkinLibrary.copyName(choice.name()),png(choice),choice.variant()),entry->{status="Added "+entry.name()+" to your library.";menu=null;page=0;});
    }
    private void remove(Choice choice){
        if(!confirmDelete){confirmDelete=true;status="Delete this saved skin? Your in-game skin stays unchanged.";rebuild();return;}
        run("Deleting saved skin...",()->{library.delete(choice.id());return null;},ignored->{menu=null;status="Removed from your library.";});
    }
    private interface Work<T>{T run()throws Exception;}
    private <T>void run(String message,Work<T> work,java.util.function.Consumer<T> success){
        if(busy)return;busy=true;status=message;rebuild();int job=generation;
        CompletableFuture.supplyAsync(()->{try{return work.run();}catch(Exception ex){throw new java.util.concurrent.CompletionException(ex);}})
            .whenComplete((result,error)->MinecraftClient.getInstance().execute(()->{
                if(job!=generation||client.currentScreen!=this)return;busy=false;
                if(error!=null)status=error(error);else success.accept(result);
                if(client.currentScreen==this){try{snapshot=library.load();}catch(Exception ex){status="Could not reload the skin library.";}rebuild();}
            }));
    }
    static String error(Throwable error){while(error.getCause()!=null)error=error.getCause();return error instanceof MinecraftSkinService.SkinError?error.getMessage():"Could not complete this skin action. Try again.";}
    @Override public void close(){if(!busy){if(menu!=null){menu=null;rebuild();}else animation.close();}}
    @Override public net.minecraft.client.gui.screen.TitleScreen renderedTitleScreen() { return parent.renderedTitleScreen(); }
    void drawMenuBackdrop(DrawContext context,int mouseX,int mouseY,float delta) {
        parent.renderBackground(context,mouseX,mouseY,delta);
    }
    @Override public void tick(){
        if(animation.finished()){client.setScreen(parent);return;}
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(animation.closing()||animation.progress()<.999f)return true;
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        return animation.closing()||super.keyPressed(key,scan,modifiers);
    }
    @Override public void removed(){reopen=true;generation++;textures.values().forEach(SkinPreviewTexture::close);textures.clear();appearances.clear();loading.clear();}
    // Minecraft 1.21 calls this again from super.render; draw it once before our controls instead.
    @Override public void renderBackground(DrawContext context,int mouseX,int mouseY,float delta) {}
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){
        drawMenuBackdrop(context,mouseX,mouseY,delta);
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
        ModMenuUi.frame(context,new ModMenuLayout.Rect(p.x(),p.y(),p.width(),p.height()),PANEL_BORDER,PANEL);
        MenuHeader.draw(context,textRenderer,p.x()+8,p.y()+2,p.width()-16,28,"SKINS");
        var all=choices();int pages=Math.max(1,(all.size()+layout.pageSize-1)/layout.pageSize);
        for(int i=0;i<visible.size();i++){
            var choice=visible.get(i);var r=layout.card(i);boolean used=choice.id().equals(snapshot.active().get(account.uuid()));
            context.fill(r.x(),r.y(),r.right(),r.bottom(),tint(0xFF292B2C));
            if(used)context.drawBorder(r.x(),r.y(),r.width(),r.height(),tint(0xFF68BA43));
            ModMenuUi.label(context,textRenderer,choice.name(),r.x()+5,r.bottom()-39,INK,.8f,r.width()-10,false);
            ModMenuUi.label(context,textRenderer,choice.id().equals("current")?account.name():choice.variant()==MinecraftSkinService.Variant.SLIM?"Slim":"Classic",r.x()+5,r.bottom()-30,MUTED,.65f,r.width()-10,false);
        }
        SkinLibraryLayout.Rect popup=menu==null?null:layout.popup(layout.card(visible.indexOf(menu)),menu.id().equals("current")?3:menu.saved()==null?2:4);
        for(var entry:previews.entrySet()){
            var choice=entry.getValue().choice();var r=entry.getValue().bounds();
            entry.getKey().visible=!animation.closing()&&animation.progress()>=.999f&&(choice.id().equals("current")||appearances.containsKey(choice.id()))&&(popup==null||r.right()<=popup.x()||r.x()>=popup.right()||r.bottom()<=popup.y()||r.y()>=popup.bottom());
        }
        if(popup!=null)ModMenuUi.frame(context,new ModMenuLayout.Rect(popup.x(),popup.y(),popup.width(),popup.height()),LINE,FIELD);
        ModMenuUi.label(context,textRenderer,status+"  "+(page+1)+"/"+pages,layout.status.x(),layout.status.y(),MUTED,.7f,layout.status.width(),false);
        super.render(context,mouseX,mouseY,delta);
    }
}
