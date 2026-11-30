package com.axial.cosmetics.mixin;
import com.axial.cosmetics.client.AdventButton;
import com.axial.cosmetics.client.DeveloperAccess;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.*;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin({TitleScreen.class,GameMenuScreen.class})
public abstract class AdventMenuButtonMixin extends Screen {
    @Unique private AdventButton axial$advent;
    protected AdventMenuButtonMixin(Text title){super(title);}
    @Inject(method="init",at=@At("TAIL"))
    private void axial$addAdvent(CallbackInfo ci){axial$advent=addDrawableChild(new AdventButton(width,(Object)this instanceof TitleScreen));}
    @Inject(method="render",at=@At("HEAD"))
    private void axial$roleChanged(DrawContext c,int mx,int my,float delta,CallbackInfo ci){if(axial$advent!=null)axial$advent.visible=axial$advent.active=DeveloperAccess.allowed();}
}
