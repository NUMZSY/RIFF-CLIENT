package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.Locale;

/** Read-only presentation score: how conspicuous a feature is in normal play. */
@Environment(EnvType.CLIENT)
public final class ModuleLegitRating {
    private ModuleLegitRating() {}

    public static int score(Module module) {
        String name = module.getBigName().toLowerCase(Locale.ROOT);
        String description = module.getDescription() == null
                ? ""
                : module.getDescription().toLowerCase(Locale.ROOT);
        String text = name + " " + description;

        if (containsAny(text, "reach", "scaffold", "aura", "crystal aura", "trigger bot")) return 9;
        if (containsAny(text, "freecam", "air stuck", "fake lag", "fast break", "fast place", "no delay")) return 8;
        if (containsAny(text, "auto crystal", "auto mine", "auto totem", "auto firework", "mace exploit", "spear swap")) return 7;
        if (containsAny(text, "auto", "xray", "esp", "hitbox", "name tag", "no friend damage")) return 6;
        if (containsAny(text, "totem counter", "totem hud", "waypoint", "coordinates", "crosshair", "armor hud", "potion")) return 1;
        if (containsAny(text, "hud", "visual", "render", "particle", "trail", "theme", "notification", "spotify")) return 2;
        if (containsAny(text, "friend", "config", "command", "chat", "keybind", "clickgui", "client")) return 1;
        if (module.getCategory() == ModuleCategory.RENDER || module.getCategory() == ModuleCategory.CLIENT) return 2;
        if (module.getCategory() == ModuleCategory.OTHER) return 3;
        return 4;
    }

    public static String label(Module module) {
        return "Legit " + score(module) + "/10";
    }

    private static boolean containsAny(String text, String... values) {
        for (String value : values) {
            if (text.contains(value)) return true;
        }
        return false;
    }
}
