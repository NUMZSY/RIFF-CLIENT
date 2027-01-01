package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;

import java.util.Locale;

@Environment(EnvType.CLIENT)
public class CoordinatesHud implements HudElement {
    private static float measureCoordinate(String string) {
        return Fonts.INTER_SEMIBOLD.measureWidth(string, 7.2F)
                + Fonts.INTER_SEMIBOLD.measureWidth("x", 7.2F);
    }

    private static String biomeName() {
        if (client.world == null || client.player == null) return "unknown";
        var biomeEntry = client.world.getBiome(client.player.getBlockPos());
        return biomeEntry.getKey().map(k -> {
            String path = k.getValue().getPath();
            // make readable
            String[] parts = path.split("_");
            StringBuilder sb = new StringBuilder();
            for (String p : parts) {
                if (p.isEmpty()) continue;
                if (sb.length() > 0) sb.append(' ');
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
            return sb.toString();
        }).orElse("Unknown");
    }

    private static String timeString() {
        if (client.world == null) return "--:--";
        long dayTime = client.world.getTimeOfDay() % 24000L;
        // 0 = 6:00
        long hours24 = (dayTime / 1000L + 6L) % 24L;
        long minutes = (dayTime % 1000L) * 60L / 1000L;
        return String.format(Locale.US, "%02d:%02d", hours24, minutes);
    }

    private static String facingString() {
        if (client.player == null) return "";
        return switch (client.player.getHorizontalFacing()) {
            case NORTH -> "N";
            case SOUTH -> "S";
            case EAST -> "E";
            case WEST -> "W";
            case UP -> "U";
            case DOWN -> "D";
        };
    }

    @Override
    public void render(PositionSetting positionSetting2, HUDModule hUDModule) {
        if (client.player == null) return;
        float f = hUDModule.hudSizeSetting.getFloat();
        float innerX = positionSetting2.position.x;
        float innerY = positionSetting2.position.y;
        String string = Integer.toString(client.player.getBlockX());
        String stringValue = Integer.toString(client.player.getBlockY());
        String string2 = Integer.toString(client.player.getBlockZ());
        float f3 =
                measureCoordinate(string)
                        + measureCoordinate(stringValue)
                        + measureCoordinate(string2)
                        + 6.0F;
        float width = 16.0F * f;
        float widthValue = (8.0F + f3) * f;
        float f6 = width + 0.5F * f + widthValue;
        float height = 13.5F * f;
        float f8 = 4.0F * f;
        hUDModule.drawBackground(innerX, innerY, width, height, f8, 1.0F);
        float innerXValue = innerX + width + 0.5F * f;
        hUDModule.drawBackground(innerXValue, innerY, widthValue, height, f8, 1.0F);

        String icon = "W";
        float size = 7.5F * f;
        float f11 = innerX + (width - 8.0F * f) * 0.5F;
        Font font = Fonts.RIFF_ICONS;
        float f13 = Fonts.RIFF_ICONS.centerTextX(icon, f11, 8.0F * f, size);
        float f14 = Fonts.RIFF_ICONS.centerTextY(icon, innerY, height, size);
        hUDModule.getAccentColor(1.0F);
        font.drawText(icon, f13, f14, size);

        float f12 = innerXValue + 4.0F * f;
        f12 = drawCoordinate(string, "x", f12, innerY, height, f, hUDModule);
        f12 += 3.0F * f;
        f12 = drawCoordinate(stringValue, "y", f12, innerY, height, f, hUDModule);
        f12 += 3.0F * f;
        drawCoordinate(string2, "z", f12, innerY, height, f, hUDModule);

        float totalHeight = height;
        float maxWidth = f6;

        boolean showExtra = hUDModule.coordsBiomeSetting == null || hUDModule.coordsBiomeSetting.isOn();
        boolean showDir = hUDModule.coordsDirectionSetting == null || hUDModule.coordsDirectionSetting.isOn();
        if (showExtra || showDir) {
            String extra = "";
            if (showDir) extra = facingString();
            if (showExtra) {
                String biome = biomeName();
                String time = timeString();
                String part = biome + " " + time;
                extra = extra.isEmpty() ? part : extra + " | " + part;
            }
            if (!extra.isEmpty()) {
                float y2 = innerY + height + 2.0F * f;
                float extraHeight = 11.0F * f;
                float textSize = 6.2F * f;
                float textW = Fonts.INTER_SEMIBOLD.measureWidth(extra, textSize);
                float boxW = Math.max(widthValue, textW + 8.0F * f);
                hUDModule.drawBackground(innerX, y2, boxW, extraHeight, 4.0F * f, 1.0F);
                Fonts.INTER_SEMIBOLD.drawText(extra, innerX + 4.0F * f, centerTextY(y2, extraHeight, textSize), textSize);
                totalHeight += 2.0F * f + extraHeight;
                maxWidth = Math.max(maxWidth, boxW);
            }
        }

        positionSetting2.size.set(maxWidth, totalHeight);
    }

    private static float centerTextY(float f, float height, float size) {
        return Fonts.INTER_SEMIBOLD.centerTextY("Ag09:", f, height, size) + 0.45F * size / 7.2F;
    }

    private static float drawCoordinate(
            String string,
            String stringValue,
            float f,
            float f1,
            float height,
            float f3,
            HUDModule hUDModule) {
        float size = 7.2F * f3;
        float f5 = centerTextY(f1, height, size);
        Fonts.INTER_SEMIBOLD.drawText(string, f, f5, size);
        float f6 = f + Fonts.INTER_SEMIBOLD.measureWidth(string, size);
        Font font = Fonts.INTER_SEMIBOLD;
        hUDModule.getAccentColor(1.0F);
        font.drawText(stringValue, f6, f5, size);
        return f6 + Fonts.INTER_SEMIBOLD.measureWidth(stringValue, size);
    }
}
