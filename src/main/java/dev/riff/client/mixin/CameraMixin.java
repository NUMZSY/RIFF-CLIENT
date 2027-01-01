package dev.riff.client.mixin;

import dev.riff.client.CameraPositionEvent;
import dev.riff.client.CameraRotationEvent;
import dev.riff.client.NoRenderModule;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({Camera.class})
public abstract class CameraMixin {
    @Shadow @Final private Mutable blockPos;
    @Unique private CameraRotationEvent riff$rotationEvent;
    @Unique private float riff$originalYaw;
    @Shadow private Vec3d pos;
    @Unique private float riff$originalPitch;
    @Unique private boolean riff$inverseView;

    @Inject(
            method = {"update"},
            at = {@At("HEAD")})
    private void onUpdateHead(
            World world,
            Entity entity,
            boolean flag,
            boolean flag1,
            float f,
            CallbackInfo callbackinfo) {
        this.riff$inverseView = flag && flag1;
        if (entity != null) {
            this.riff$originalYaw = entity.getYaw(f);
            this.riff$originalPitch = entity.getPitch(f);
            this.riff$rotationEvent =
                    new CameraRotationEvent(this.riff$originalYaw, this.riff$originalPitch, f);
            this.riff$rotationEvent.hook();
        } else {
            this.riff$rotationEvent = null;
        }
    }

    @Inject(
            method = {"setPos(Lnet/minecraft/util/math/Vec3d;)V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void posHook(Vec3d vec3d, CallbackInfo callbackinfo) {
        CameraPositionEvent cameraPositionEvent = new CameraPositionEvent(vec3d);
        cameraPositionEvent.hook();
        this.pos = vec3d = cameraPositionEvent.getPos();
        this.blockPos.set(vec3d.x, vec3d.y, vec3d.z);
        callbackinfo.cancel();
    }

    @Shadow
    public abstract void setRotation(float f, float f1);

    @Redirect(
            method = {"update"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void redirectSetRotation(Camera camera, float f, float f1) {
        if (this.riff$rotationEvent != null
                && (this.riff$rotationEvent.getYaw() != this.riff$originalYaw
                        || this.riff$rotationEvent.getPitch() != this.riff$originalPitch)) {
            if (this.riff$inverseView) {
                this.setRotation(
                        this.riff$rotationEvent.getYaw() + 180.0F,
                        -this.riff$rotationEvent.getPitch());
            } else {
                this.setRotation(
                        this.riff$rotationEvent.getYaw(), this.riff$rotationEvent.getPitch());
            }
        } else {
            this.setRotation(f, f1);
        }
    }

    @Inject(
            method = {"clipToSpace"},
            at = {@At("HEAD")},
            cancellable = true)
    private void onClipToSpace(float f, CallbackInfoReturnable<Float> callbackinforeturnable) {
        NoRenderModule noRenderModule = NoRenderModule.getInstance();
        if (noRenderModule != null
                && noRenderModule.isEnabled()
                && noRenderModule.cameraClipSetting.isOn()) {
            callbackinforeturnable.setReturnValue(f);
        }
    }
}
