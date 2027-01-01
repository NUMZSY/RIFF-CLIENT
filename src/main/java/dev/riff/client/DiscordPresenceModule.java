package dev.riff.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@ModuleInfo(
        name = "Discord Presence",
        desc = "Shows your game activity on Discord",
        category = ModuleCategory.CLIENT)
@Environment(EnvType.CLIENT)
public class DiscordPresenceModule extends Module {
    public final BooleanSetting showButtonsSetting = new BooleanSetting(this, "Show Buttons", false);
    public final TextSetting button1LabelSetting =
            new TextSetting(this, "Button 1 Label", "")
                    .visibleWhen(this.showButtonsSetting::isOn);
    public final TextSetting button1URLSetting =
            new TextSetting(this, "Button 1 URL", "")
                    .visibleWhen(this.showButtonsSetting::isOn);
    public final TextSetting button2LabelSetting =
            new TextSetting(this, "Button 2 Label", "")
                    .visibleWhen(this.showButtonsSetting::isOn);
    public final TextSetting button2URLSetting =
            new TextSetting(this, "Button 2 URL", "")
                    .visibleWhen(this.showButtonsSetting::isOn);

    @Override
    public void setEnabled(boolean enabled, boolean playSound) {

        boolean wasEnabled = this.isEnabled();
        super.setEnabled(enabled, playSound);
        if (wasEnabled != this.isEnabled()) {
            if (this.isEnabled()) {
                Riff.getInstance().getDiscordPresenceManager().start();
            } else {
                Riff.getInstance().getDiscordPresenceManager().stop();
            }
        }
    }
}
