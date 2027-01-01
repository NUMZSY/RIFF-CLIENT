package dev.riff.client.mixin;

import dev.riff.client.FastBreakModule;
import dev.riff.client.Riff;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerInteractionManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerMixin2 {
    @Shadow private int blockBreakingCooldown;

    @Inject(method = {"updateBlockBreakingProgress"}, at = {@At("HEAD")})
    private void riff$fastBreak(CallbackInfoReturnable<Boolean> callbackInfo) {
        if (Riff.getInstance() == null || Riff.getInstance().getModuleRegistry() == null) return;
        FastBreakModule module =
                Riff.getInstance().getModuleRegistry().findModule(FastBreakModule.class);
        if (module == null || !module.isEnabled()) return;
        if (module.removeDelaySetting.isOn()) {
            this.blockBreakingCooldown = module.getCooldown(this.blockBreakingCooldown);
        } else {
            this.blockBreakingCooldown = Math.min(this.blockBreakingCooldown, module.getCooldown(this.blockBreakingCooldown));
        }
    }
}
