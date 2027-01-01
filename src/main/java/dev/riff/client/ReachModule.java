package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@ModuleInfo(
        name = "Reach",
        category = ModuleCategory.PLAYER,
        desc = "Extends block/entity interaction range (single-player).")
@Environment(EnvType.CLIENT)
public class ReachModule extends Module {
    public final SliderSetting blockReachSetting =
            new SliderSetting(this, "Block Reach", 5.0F, 3.0F, 8.0F, 0.1F);
    public final SliderSetting entityReachSetting =
            new SliderSetting(this, "Entity Reach", 5.0F, 3.0F, 8.0F, 0.1F);
}
