package io.github.gcjojo.liblib.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.gcjojo.liblib.client.ClientCameraManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public class SkyMixin {
    @WrapOperation(method = "renderSky",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 liblib$skyFromCamera(LocalPlayer player, float partialTick, Operation<Vec3> original) {
        return ClientCameraManager.isActive() ? ClientCameraManager.getPosition() : original.call(player, partialTick);
    }
}
