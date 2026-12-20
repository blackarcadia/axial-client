package com.axial.cosmetics.mixin;
import com.axial.cosmetics.client.AdventButton;
import com.axial.cosmetics.client.AdventAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(TitleScreen.class)
public abstract class AdventMenuButtonMixin extends Screen {
    @Unique private AdventButton axial$advent;
    protected AdventMenuButtonMixin(Component title){super(title);}
    @Inject(method="init",at=@At("TAIL"))
    private void axial$addAdvent(CallbackInfo ci){axial$advent=addRenderableWidget(new AdventButton(width));}
    @Inject(method="extractRenderState",at=@At("HEAD"))
    private void axial$roleChanged(GuiGraphicsExtractor c,int mx,int my,float delta,CallbackInfo ci){if(axial$advent!=null)axial$advent.visible=axial$advent.active=AdventAccess.allowed();}
}
