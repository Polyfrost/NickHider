package org.polyfrost.nickhider.mixins;

import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNewChat.class)
public class GuiNewChatMixin {
    @Inject(method = "printChatMessage", at = @At("HEAD"), cancellable = true)
    private void nickhider$holdForNameLookup(IChatComponent message, CallbackInfo ci) {
        if (NickHider.onChat(message, (GuiNewChat) (Object) this)) {
            ci.cancel();
        }
    }
}
