package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

@ModuleInfo(
        name = "Scaffold",
        category = ModuleCategory.PLAYER,
        desc = "Simple scaffold/place helper for single-player building.")
@Environment(EnvType.CLIENT)
public class ScaffoldModule extends Module {
    public final BooleanSetting sneakOnlySetting = new BooleanSetting(this, "Only When Sneaking", false);
    public final BooleanSetting swingSetting = new BooleanSetting(this, "Swing", false);
    public final SliderSetting rangeSetting = new SliderSetting(this, "Range", 4.0F, 2.0F, 6.0F, 0.5F);

    @EventHandler
    public void onClientTick(ClientTickEvent event) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (sneakOnlySetting.isOn() && !client.player.isSneaking()) return;

        BlockPos below = BlockPos.ofFloored(client.player.getX(), client.player.getY() - 1.0, client.player.getZ());
        if (!client.world.getBlockState(below).isReplaceable()) return;

        // find placeable block in hotbar
        int selected = client.player.getInventory().getSelectedSlot();
        int blockSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                blockSlot = i;
                break;
            }
        }
        if (blockSlot == -1) return;

        // find a support face
        Direction placeSide = null;
        BlockPos neighbor = null;
        for (Direction dir : Direction.values()) {
            BlockPos n = below.offset(dir);
            BlockState state = client.world.getBlockState(n);
            if (!state.isAir() && !state.isReplaceable()) {
                placeSide = dir.getOpposite();
                neighbor = n;
                break;
            }
        }
        if (neighbor == null || placeSide == null) return;

        if (client.player.getEntityPos().distanceTo(Vec3d.ofCenter(below)) > rangeSetting.getFloat()) return;

        boolean switched = false;
        if (selected != blockSlot) {
            client.player.getInventory().setSelectedSlot(blockSlot);
            switched = true;
        }

        Vec3d hitPos = Vec3d.ofCenter(neighbor).add(Vec3d.of(placeSide.getVector()).multiply(0.5));
        BlockHitResult hit = new BlockHitResult(hitPos, placeSide, neighbor, false);
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
        if (swingSetting.isOn()) client.player.swingHand(Hand.MAIN_HAND);

        if (switched) {
            client.player.getInventory().setSelectedSlot(selected);
        }
    }
}
