package org.polyfrost.nickhider.mixins;

import net.minecraft.client.gui.FontRenderer;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FontRenderer.class)
public abstract class FontRendererMixin {
    @ModifyArg(method = "renderString", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;renderStringAtPos(Ljava/lang/String;Z)V"))
    private String nickhider$changeString(String in) {
        return NickHider.apply(in);
    }

    @ModifyVariable(method = "getStringWidth", at = @At("HEAD"), argsOnly = true)
    private String nickhider$modifyStringWidth(String in) {
        return NickHider.apply(in);
    }
}
