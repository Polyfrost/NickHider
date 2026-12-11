package org.polyfrost.nickhider.mixins;

import net.minecraft.client.entity.EntityPlayerSP;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityPlayerSP.class)
public class EntityPlayerSPMixin {
    @ModifyVariable(method = "sendChatMessage", at = @At("HEAD"), argsOnly = true)
    private String nickhider$unmaskPlayerNames(String chat) {
        return NickHider.out(chat);
    }
}
