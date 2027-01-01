package dev.riff.client.mixin;

import dev.riff.client.CustomModelState;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin({PlayerEntityRenderState.class})
public class PlayerEntityRenderStateMixin implements CustomModelState {
    @Unique private String riff$customModel = "";
    @Unique private boolean riff$hasCustomModel;

    @Override
    public String riff$getCustomModel() {
        return this.riff$customModel;
    }

    @Override
    public boolean riff$hasCustomModel() {
        return this.riff$hasCustomModel;
    }

    @Override
    public void riff$setCustomModel(boolean riff$hasCustomModelValue, String text) {
        this.riff$hasCustomModel = riff$hasCustomModelValue;
        this.riff$customModel = text == null ? "" : text;
    }
}
