package dev.tr7zw.minimepets.mixin;

import com.mojang.blaze3d.vertex.*;
import dev.tr7zw.minimepets.*;
import net.minecraft.client.*;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider.*;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.resources.*;
import net.minecraft.core.component.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import java.lang.reflect.*;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, V extends EntityModel> extends EntityRenderer {

    protected LivingEntityRendererMixin(Context context) {
        super(context);
    }

    boolean rendering = false;

    //? if >= 1.21.9 {

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    public void submit(LivingEntityRenderState livingEntity, PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState, CallbackInfo info) {
        //? } else {

        /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
        public void render(LivingEntityRenderState livingEntity, PoseStack poseStack, MultiBufferSource multiBufferSource,
            int packedLight, CallbackInfo info) {
        *///? }
        if (rendering) {
            return;
        }
        if ((livingEntity instanceof FelineRenderState || livingEntity instanceof WolfRenderState)
                && !livingEntity.isInvisible) {
            //? if >= 1.21.9 {

            PlayerSkin skin = MiniMeResolver.getSkin(((LivingExtension) livingEntity).minime$getCustomName());
            //? } else {

            /*PlayerSkin skin = MiniMeResolver.getSkin(livingEntity.customName);
            
            *///? }
            if (skin == null) {
                return;
            }
            rendering = true;
            //? if >= 1.21.9 {

            MiniMeTransformer.replaceEntityWithPlayer(livingEntity, skin, poseStack, submitNodeCollector,
                    cameraRenderState);
            //? } else {

            /*MiniMeTransformer.replaceEntityWithPlayer(livingEntity, skin, poseStack, multiBufferSource, packedLight);
            *///? }
            rendering = false;
            info.cancel();
        }
    }

    //?if >= 1.21.9 {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
    private void onExtractRenderState(LivingEntity entity, LivingEntityRenderState state, float partialTicks,
            CallbackInfo ci) {
        ((LivingExtension) state).minime$setCustomName(entity.getCustomName());
    }
    //? }

}
