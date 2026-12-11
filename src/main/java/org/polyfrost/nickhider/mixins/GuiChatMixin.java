package org.polyfrost.nickhider.mixins;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiChat.class)
public class GuiChatMixin {
    @Shadow
    protected GuiTextField inputField;

    @ModifyVariable(method = "onAutocompleteResponse", at = @At("HEAD"), argsOnly = true)
    private String[] nickhider$maskPlayerNames(String[] in) {
        return NickHider.tabComplete(in, inputField.getText());
    }
}
