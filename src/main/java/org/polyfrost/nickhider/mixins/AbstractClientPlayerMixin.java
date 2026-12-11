package org.polyfrost.nickhider.mixins;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.polyfrost.nickhider.NickHider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin extends EntityPlayer {
    public AbstractClientPlayerMixin(World world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "getLocationSkin()Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void nickhider$changePlayerSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        NickHider.skin(getUniqueID(), cir);
    }

    @Inject(method = "getSkinType", at = @At("RETURN"), cancellable = true)
    private void nickhider$changeSkinType(CallbackInfoReturnable<String> cir) {
        NickHider.skinType(getUniqueID(), cir);
    }

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void nickhider$changeCape(CallbackInfoReturnable<ResourceLocation> cir) {
        NickHider.cape(getUniqueID(), cir);
    }
}
