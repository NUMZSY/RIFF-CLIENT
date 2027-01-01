package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@ModuleInfo(
        name = "Fast Break",
        category = ModuleCategory.PLAYER,
        desc = "Reduces block breaking delay/cooldown (single-player).")
@Environment(EnvType.CLIENT)
public class FastBreakModule extends Module {
    public final SliderSetting cooldownSetting =
            new SliderSetting(this, "Cooldown", 0.0F, 0.0F, 4.0F, 1.0F);
    public final BooleanSetting removeDelaySetting =
            new BooleanSetting(this, "No Break Delay", true);

    public int getCooldown(int original) {
        if (!this.isEnabled()) return original;
        int desired = Math.round(this.cooldownSetting.getFloat());
        return Math.min(original, Math.max(0, desired));
    }
}
