package dev.ilycom.visual.mixin;

import dev.ilycom.visual.ModConfig;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/util/math/MatrixStack;push()V",
                    shift = At.Shift.AFTER,
                    ordinal = 0
            )
    )
    private void minecraftnewvisual$applyViewModel(
            net.minecraft.client.network.AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            net.minecraft.item.ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        ModConfig config = ModConfig.INSTANCE;
        if (!config.viewModel) return;

        ModConfig.HandSettings settings = hand == Hand.MAIN_HAND ? config.right : config.left;
        if (settings == null) return;

        matrices.translate(settings.x, settings.y, settings.z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(settings.rotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(settings.rotY));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(settings.rotZ));
        float scale = Math.max(0.1f, Math.min(2.5f, settings.scale));
        matrices.scale(scale, scale, scale);
    }
}
