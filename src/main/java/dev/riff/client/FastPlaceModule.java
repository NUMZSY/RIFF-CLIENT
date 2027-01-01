package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@ModuleInfo(
        name = "Fast Place",
        category = ModuleCategory.OTHER,
        desc = "Allows you to place blocks and use items at high speeds.")
@Environment(EnvType.CLIENT)
public class FastPlaceModule extends Module {
    public final BooleanSetting blocksSetting = new BooleanSetting(this, "Blocks", true);
    public final BooleanSetting xPSetting = new BooleanSetting(this, "XP", true);
    public final BooleanSetting allItemsSetting = new BooleanSetting(this, "All Items", false);
    public final SliderSetting delaySetting = new SliderSetting(this, "Delay", 0.0F, 0.0F, 4.0F, 1.0F);

    public int getUseDelay(ItemStack itemstack) {
        if (!this.isEnabled()) return 4;
        if (itemstack == null || itemstack.isEmpty()) {
            return 4;
        }
        if (client.player != null && itemstack.getMaxUseTime(client.player) > 0) {
            return 4;
        }
        int delay = Math.max(0, Math.round(this.delaySetting.getFloat()));
        if (this.allItemsSetting.isOn()) {
            return delay;
        }
        if (this.blocksSetting.isOn() && itemstack.getItem() instanceof BlockItem) {
            return delay;
        }
        if (this.xPSetting.isOn() && itemstack.isOf(Items.EXPERIENCE_BOTTLE)) {
            return delay;
        }
        return 4;
    }
}
