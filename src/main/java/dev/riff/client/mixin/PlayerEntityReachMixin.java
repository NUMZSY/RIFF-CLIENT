package dev.riff.client.mixin;

import dev.riff.client.ReachModule;
import dev.riff.client.Riff;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({PlayerEntity.class})
public class PlayerEntityReachMixin {
    @Inject(method = {"getBlockInteractionRange"}, at = {@At("RETURN")}, cancellable = true, require = 0)
    private void riff$blockReach(CallbackInfoReturnable<Double> cir) {
        ReachModule module = Riff.getInstance() == null || Riff.getInstance().getModuleRegistry() == null
                ? null
                : Riff.getInstance().getModuleRegistry().findModule(ReachModule.class);
        if (module != null && module.isEnabled()) {
            cir.setReturnValue((double) module.blockReachSetting.getFloat());
        }
    }

    @Inject(method = {"getEntityInteractionRange"}, at = {@At("RETURN")}, cancellable = true, require = 0)
    private void riff$entityReach(CallbackInfoReturnable<Double> cir) {
        ReachModule module = Riff.getInstance() == null || Riff.getInstance().getModuleRegistry() == null
                ? null
                : Riff.getInstance().getModuleRegistry().findModule(ReachModule.class);
        if (module != null && module.isEnabled()) {
            cir.setReturnValue((double) module.entityReachSetting.getFloat());
        }
    }
}
