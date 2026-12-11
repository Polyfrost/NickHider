package org.polyfrost.nickhider.mixins;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetworkPlayerInfo.class)
public abstract class NetworkPlayerInfoMixin {
    @Shadow
    @Final
    private GameProfile gameProfile;

    @Inject(method = "getLocationSkin()Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void nickhider$changePlayerSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        NickHider.skin(gameProfile.getId(), cir);
    }

    @Inject(method = "getSkinType", at = @At("RETURN"), cancellable = true)
    private void nickhider$changeSkinType(CallbackInfoReturnable<String> cir) {
        NickHider.skinType(gameProfile.getId(), cir);
    }

    @Inject(method = "getLocationCape", at = @At("RETURN"), cancellable = true)
    private void nickhider$changeCape(CallbackInfoReturnable<ResourceLocation> cir) {
        NickHider.cape(gameProfile.getId(), cir);
    }
}
