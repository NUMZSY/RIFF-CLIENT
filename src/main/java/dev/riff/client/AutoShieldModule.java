package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;

/** Automatically raises a shield only while a valid player is under the crosshair. */
@ModuleInfo(
        name = "Auto Shield",
        desc = "Raises a held shield while aiming at a nearby player",
        category = ModuleCategory.COMBAT)
@Environment(EnvType.CLIENT)
public final class AutoShieldModule extends Module {
    public final BooleanSetting friendsSetting =
            new BooleanSetting(this, "Ignore Friends", true);

    @EventHandler
    public void onPreClientTick(PreClientTickEvent event) {
        boolean shouldBlock = false;
        if (client.player != null
                && client.world != null
                && client.currentScreen == null
                && (client.player.getMainHandStack().isOf(Items.SHIELD)
                        || client.player.getOffHandStack().isOf(Items.SHIELD))
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity target
                && target != client.player
                && target.isAlive()
                && !target.isSpectator()
                && (!this.friendsSetting.isOn()
                        || !Riff.getInstance()
                                .getFriendManager()
                                .isFriend(target.getName().getString()))) {
            shouldBlock = true;
        }

        client.options.useKey.setPressed(shouldBlock);
    }

    @Override
    protected void onDisable() {
        client.options.useKey.setPressed(false);
    }
}
