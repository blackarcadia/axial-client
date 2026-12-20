package com.axial.cosmetics.mixin;

import com.axial.cosmetics.client.ReplayRecordingRestart;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class ReplayRecordingRestartButtonMixin extends Screen {
    @Unique private Button axial$startRecording;
    protected ReplayRecordingRestartButtonMixin(Component title){super(title);}
    @Shadow public abstract boolean showsPauseMenu();
    @Inject(method="init",at=@At("TAIL"))
    private void axial$restoreStartButton(CallbackInfo ci) {
        axial$startRecording=null;if(!showsPauseMenu())return;
        int y=height/4+128;
        for(var child:children())if(child instanceof AbstractWidget button&&button.getMessage().getContents() instanceof TranslatableContents value
                &&(value.getKey().equals("menu.disconnect")||value.getKey().equals("menu.returnToMenu")))y=button.getY()+button.getHeight()+4;
        axial$startRecording=addRenderableWidget(Button.builder(com.axial.cosmetics.client.ClientMenuText.literal("Start Recording"),b->ReplayRecordingRestart.open(this)).bounds(width/2-100,y,200,20).build());
        axial$startRecording.visible=axial$startRecording.active=ReplayRecordingRestart.showStart();
    }
    @Inject(method="extractRenderState",at=@At("HEAD"))
    private void axial$refreshStartButton(GuiGraphicsExtractor context,int mx,int my,float delta,CallbackInfo ci) {
        if(axial$startRecording!=null)axial$startRecording.visible=axial$startRecording.active=ReplayRecordingRestart.showStart();
    }
}
