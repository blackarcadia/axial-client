package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One drag controller runs before the legacy handlers, so overlapping HUDs cannot move together. */
@Mixin(targets="org.axial.axialutils.client.AxialConfigScreen",remap=false,priority=1400)
public abstract class AxialConfigScreenHudEditorMixin implements HudEditorAccess {
    @Inject(method="drawCenteredMoveLogo",at=@At("HEAD"),cancellable=true)
    private void axial$drawMoveLogo(GuiGraphicsExtractor context,CallbackInfo ci){
        var screen=(net.minecraft.client.gui.screens.Screen)(Object)this;
        int size=Math.max(1,Math.min(120,Math.min(screen.width-16,screen.height-16)));
        context.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,com.axial.cosmetics.AxialCosmetics.id("textures/gui/branding/move_logo.png"),
                (screen.width-size)/2,(screen.height-size)/2,0,0,size,size,1254,1254,1254,1254);
        ci.cancel();
    }

    @Unique private final HudEditor axial$hudEditor=new HudEditor();
    @Unique private boolean axial$editingHud;
    @Override public boolean axial$isEditingHud(){return axial$editingHud;}

    @Inject(method="extractRenderState",at=@At("HEAD"))
    private void axial$resetEditorFrame(GuiGraphicsExtractor context,int x,int y,float delta,CallbackInfo ci){axial$editingHud=false;}
    @Inject(method="renderMoveMode",at=@At("RETURN"))
    private void axial$previewXp(GuiGraphicsExtractor context,Minecraft client,CallbackInfo ci){
        axial$editingHud=true;FpsHud.preview(context,client);IslandXpPopup.preview(context,client);PollsHud.preview(context,client);BossBarsHud.render(context,client,true);
    }
    @Inject(method="extractRenderState",at=@At("RETURN"))
    private void axial$drawEditorBorders(GuiGraphicsExtractor context,int x,int y,float delta,CallbackInfo ci){
        if(axial$editingHud)axial$hudEditor.borders(context,Minecraft.getInstance(),x,y);
    }
    @Inject(method="beginMoveDrag",at=@At("HEAD"),cancellable=true)
    private void axial$beginHudDrag(Minecraft client,double x,double y,CallbackInfoReturnable<Boolean> cir){
        cir.setReturnValue(axial$hudEditor.begin(client,x,y));
    }
    @Inject(method="mouseDragged",at=@At("HEAD"),cancellable=true)
    private void axial$dragHud(MouseButtonEvent click,double dx,double dy,CallbackInfoReturnable<Boolean> cir){
        if(axial$hudEditor.drag(Minecraft.getInstance(),click.x(),click.y()))cir.setReturnValue(true);
    }
    @Inject(method="mouseReleased",at=@At("HEAD"),cancellable=true)
    private void axial$releaseHud(MouseButtonEvent click,CallbackInfoReturnable<Boolean> cir){
        if(click.button()==0&&axial$hudEditor.finish())cir.setReturnValue(true);
    }
    @Inject(method={"onClose","openMode","init"},at=@At("HEAD"))
    private void axial$saveHudPosition(CallbackInfo ci){axial$hudEditor.finish();}
}
