package dev.tr7zw.minimepets;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.resources.*;
import net.minecraft.core.component.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;

import java.lang.reflect.*;

public class MiniMeTransformer {

    public static void replaceEntityWithPlayer(LivingEntityRenderState livingEntity, PlayerSkin skin,
            PoseStack poseStack,
            //? if >= 1.21.9 {

            SubmitNodeCollector submitNodeCollector,
            net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState
    //? } else {
    /*MultiBufferSource multiBufferSource,
    int packedLight
    *///? }
    ) {
        EntityRenderer playerRenderer = Minecraft.getInstance().getEntityRenderDispatcher()
                .getRenderer(Minecraft.getInstance().player);
        AvatarRenderState fakePlayer = (AvatarRenderState) playerRenderer.createRenderState();
        remapRenderState(livingEntity, fakePlayer);
        fakePlayer.skin = skin;
        fakePlayer.scale = fakePlayer.isBaby ? 0.3875f : 0.6375f;
        if (fakePlayer.isPassenger) {
            if (fakePlayer.isBaby) {
                poseStack.translate(0, -0.2, 0);
            } else {
                poseStack.translate(0, -0.3, 0);
            }
        }
        fakePlayer.isBaby = false;
        //? if >= 1.21.9 {

        playerRenderer.submit(fakePlayer, poseStack, submitNodeCollector, cameraRenderState);
        //? } else {

        /*playerRenderer.render(fakePlayer, poseStack, multiBufferSource, packedLight);
         *///? }
    }

    private static void remapRenderState(EntityRenderState from, AvatarRenderState to) {
        for (Field src : from.getClass().getFields()) {
            try {
                Field target = to.getClass().getField(src.getName());
                if (target != null) {
                    target.set(to, src.get(from));
                }
            } catch (Exception ex) {
            }
        }
        if (from instanceof FelineRenderState pet) {
            to.isPassenger = pet.isSitting;
        }
        if (from instanceof WolfRenderState pet) {
            to.isPassenger = pet.isSitting;
            to.isCrouching = pet.shakeAnim > 0 && (System.currentTimeMillis() / 100 % 2 == 0);
            if (pet.bodyArmorItem != null && !pet.bodyArmorItem.isEmpty()) {
                ItemStack chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
                chestplate.set(DataComponents.DYED_COLOR, pet.bodyArmorItem.get(DataComponents.DYED_COLOR));
                //? if >= 1.21.4 {

                to.chestEquipment = chestplate;
                //? } else {
                /*to.chestItem = chestplate;
                 *///? }
            }
        }
    }

}
