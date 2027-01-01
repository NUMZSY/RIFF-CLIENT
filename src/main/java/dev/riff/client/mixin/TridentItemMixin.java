package dev.riff.client.mixin;

import dev.riff.client.BetterTridentModule;
import dev.riff.client.Riff;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.TridentItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Environment(EnvType.CLIENT)
@Mixin({TridentItem.class})
public class TridentItemMixin {
    @ModifyConstant(
            method = {"onStoppedUsing"},
            constant = {@Constant(intValue = 10)},
            require = 0)
    private int riff$modifyTridentChargeTime(int i) {
        if (Riff.getInstance() != null && Riff.getInstance().getModuleRegistry() != null) {
            BetterTridentModule betterTridentModule =
                    Riff.getInstance().getModuleRegistry().findModule(BetterTridentModule.class);
            if (betterTridentModule != null && betterTridentModule.isEnabled()) {
                return 0;
            }
        }

        return i;
    }
}
