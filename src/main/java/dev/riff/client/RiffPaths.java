package dev.riff.client;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class RiffPaths {
    public static final Path CONFIG_DIRECTORY =
            FabricLoader.getInstance().getConfigDir().resolve("riff");

    private RiffPaths() {}
}
