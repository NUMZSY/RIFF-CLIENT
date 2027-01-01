package dev.riff.client.mixin;

import dev.riff.client.FakeTiersModule;
import dev.riff.client.Riff;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(
        value = {PlayerListHud.class},
        priority = 999)
public class PlayerListHudMixin {
    @Inject(
            method = {"getPlayerName"},
            at = {@At("RETURN")},
            cancellable = true,
            require = 0)
    private void fakeTiersTabName(
            PlayerListEntry playerlistentry, CallbackInfoReturnable<Text> callbackinforeturnable) {
        if (Riff.getInstance() != null && Riff.getInstance().getModuleRegistry() != null) {
            FakeTiersModule fakeTiersModule =
                    Riff.getInstance().getModuleRegistry().findModule(FakeTiersModule.class);
            if (fakeTiersModule != null
                    && fakeTiersModule.isEnabled()
                    && fakeTiersModule.tablistSetting.isOn()
                    && playerlistentry != null) {
                Text text = (Text) callbackinforeturnable.getReturnValue();
                if (text != null) {
                    callbackinforeturnable.setReturnValue(
                            fakeTiersModule.decorateTabEntry(text, playerlistentry));
                }
            }
        }
    }
}
