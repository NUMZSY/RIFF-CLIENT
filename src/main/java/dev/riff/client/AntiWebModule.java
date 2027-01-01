package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Reduces cobweb movement slowdown without changing visuals or world blocks. */
@ModuleInfo(
        name = "Anti Web",
        desc = "Reduces movement slowdown while caught in cobwebs",
        category = ModuleCategory.PLAYER)
@Environment(EnvType.CLIENT)
public final class AntiWebModule extends Module {
    public final SliderSetting strengthSetting =
            new SliderSetting(this, "Strength", 0.85F, 0.1F, 1.0F, 0.05F);

    @EventHandler
    public void onPlayerTick(PlayerTickEvent event) {
        if (client.player == null || client.world == null || client.player.isSpectator()) {
            return;
        }

        BlockPos feet = client.player.getBlockPos();
        boolean inWeb =
                client.world.getBlockState(feet).isOf(Blocks.COBWEB)
                        || client.world.getBlockState(feet.up()).isOf(Blocks.COBWEB)
                        || client.world.getBlockState(feet.down()).isOf(Blocks.COBWEB);
        if (!inWeb) {
            return;
        }

        Vec3d velocity = client.player.getVelocity();
        double multiplier = 1.0D + this.strengthSetting.getFloat() * 3.0D;
        client.player.setVelocity(velocity.x * multiplier, velocity.y, velocity.z * multiplier);
    }
}
