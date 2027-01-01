package dev.riff.client.mixin;

import dev.riff.client.Configs;
import dev.riff.client.Riff;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin({ChatScreen.class})
public class ChatScreenMixin2 {
    @Shadow protected TextFieldWidget chatField;

    @Unique private List<String> riff$suggestions = Collections.emptyList();
    @Unique private int riff$boxW;
    @Unique private int riff$boxCount;
    @Unique private int riff$selected = 0;
    @Unique private int riff$boxX;
    @Unique private int riff$boxY;

    @Inject(
            method = {"sendMessage"},
            at = {@At("HEAD")},
            cancellable = true)
    private void interceptMessage(String text, boolean flag, CallbackInfo callbackinfo)
            throws CloneNotSupportedException {
        if (!text.isEmpty()) {
            char prefix = Riff.getInstance().getCommandManager().getPrefix();
            if (text.charAt(0) == prefix) {
                callbackinfo.cancel();
                Riff.getInstance().getCommandManager().executeChatMessage(text);
            }
        }
    }

    @Inject(
            method = {"render"},
            at = {@At("TAIL")})
    private void riff$renderSuggestions(
            DrawContext drawcontext, int i, int j, float f, CallbackInfo callbackinfo) {
        this.riff$boxCount = 0;
        String text = this.chatField.getText();
        char prefix = Riff.getInstance().getCommandManager().getPrefix();
        if (!text.isEmpty() && text.charAt(0) == prefix) {
            this.riff$suggestions = Riff.getInstance().getCommandManager().suggest(text);
            if (!this.riff$suggestions.isEmpty()) {
                if (this.riff$selected >= this.riff$suggestions.size()) {
                    this.riff$selected = 0;
                }

                TextRenderer textrenderer = MinecraftClient.getInstance().textRenderer;
                int riff$boxCountValue = Math.min(this.riff$suggestions.size(), 10);
                int riff$boxWValue = 0;

                for (int i11 = 0; i11 < riff$boxCountValue; i11++) {
                    riff$boxWValue =
                            Math.max(
                                    riff$boxWValue,
                                    textrenderer.getWidth(this.riff$suggestions.get(i11)));
                }

                riff$boxWValue += 6;
                int j2 = riff$boxCountValue * 12;
                int riff$boxXValue = this.chatField.getX() - 2;
                int riff$boxYValue = this.chatField.getY() - j2 - 1;
                this.riff$boxX = riff$boxXValue;
                this.riff$boxY = riff$boxYValue;
                this.riff$boxW = riff$boxWValue;
                this.riff$boxCount = riff$boxCountValue;
                drawcontext.fill(
                        riff$boxXValue,
                        riff$boxYValue,
                        riff$boxXValue + riff$boxWValue,
                        riff$boxYValue + j2,
                        -436207616);
                drawcontext.fill(
                        riff$boxXValue,
                        riff$boxYValue,
                        riff$boxXValue + riff$boxWValue,
                        riff$boxYValue + 1,
                        1090519039);

                for (int l1 = 0; l1 < riff$boxCountValue; l1++) {
                    int i2 = riff$boxYValue + l1 * 12;
                    boolean flag = l1 == this.riff$selected;
                    if (flag) {
                        drawcontext.fill(
                                riff$boxXValue,
                                i2,
                                riff$boxXValue + riff$boxWValue,
                                i2 + 12,
                                1442840575);
                    }

                    drawcontext.drawText(
                            textrenderer,
                            this.riff$suggestions.get(l1),
                            riff$boxXValue + 3,
                            i2 + 2,
                            flag ? -171 : -4473925,
                            false);
                }
            }
        } else {
            this.riff$suggestions = Collections.emptyList();
        }
    }

    @Inject(
            method = {"keyPressed"},
            at = {@At("HEAD")},
            cancellable = true)
    private void riff$keyPressed(
            KeyInput keyinput, CallbackInfoReturnable<Boolean> callbackinforeturnable) {
        if (Configs.isListening()
                && keyinput.getKeycode() == 86
                && (keyinput.modifiers() & 2) != 0) {
            Configs.importClipboard();
            callbackinforeturnable.setReturnValue(true);
        } else if (!this.riff$suggestions.isEmpty()) {
            int count = this.riff$suggestions.size();
            switch (keyinput.getKeycode()) {
                case 258:
                    this.riff$apply(
                            this.riff$suggestions.get(Math.min(this.riff$selected, count - 1)));
                    callbackinforeturnable.setReturnValue(true);
                    break;
                case 264:
                    this.riff$selected = (this.riff$selected + 1) % count;
                    callbackinforeturnable.setReturnValue(true);
                    break;
                case 265:
                    this.riff$selected = (this.riff$selected - 1 + count) % count;
                    callbackinforeturnable.setReturnValue(true);
            }
        }
    }

    @Inject(
            method = {"mouseClicked"},
            at = {@At("HEAD")},
            cancellable = true)
    private void riff$mouseClicked(
            Click click, boolean flag, CallbackInfoReturnable<Boolean> callbackinforeturnable) {
        int i = click.button();
        double d0 = click.x();
        double d1 = click.y();
        if (!this.riff$suggestions.isEmpty() && this.riff$boxCount != 0 && i == 0) {
            if (d0 >= (double) this.riff$boxX
                    && d0 <= (double) (this.riff$boxX + this.riff$boxW)
                    && d1 >= (double) this.riff$boxY
                    && d1 <= (double) (this.riff$boxY + this.riff$boxCount * 12)) {
                int j = (int) ((d1 - (double) this.riff$boxY) / 12.0);
                if (j >= 0 && j < this.riff$boxCount && j < this.riff$suggestions.size()) {
                    this.riff$apply(this.riff$suggestions.get(j));
                    callbackinforeturnable.setReturnValue(true);
                }
            }
        }
    }

    @Unique
    private void riff$apply(String text) {
        this.chatField.setText(text);
        this.chatField.setCursorToEnd(false);
        this.riff$selected = 0;
    }
}
