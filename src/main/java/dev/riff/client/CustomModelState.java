package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface CustomModelState {
    boolean riff$hasCustomModel();

    void riff$setCustomModel(boolean flag, String text);

    String riff$getCustomModel();
}
