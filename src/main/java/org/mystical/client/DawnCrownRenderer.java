package org.mystical.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Renders the Dawn Crown (Coroa do Amanhecer) on top of the player's head
 * when equipped as a Curio.
 */
public class DawnCrownRenderer implements ICurioRenderer {
    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack,
                                                                 SlotContext slotContext,
                                                                 PoseStack matrixStack,
                                                                 RenderLayerParent<T, M> renderLayerParent,
                                                                 MultiBufferSource renderTypeBuffer,
                                                                 int light, float limbSwing,
                                                                 float limbSwingAmount,
                                                                 float partialTicks,
                                                                 float ageInTicks, float netHeadYaw,
                                                                 float headPitch) {
        LivingEntity entity = slotContext.entity();
        ICurioRenderer.translateIfSneaking(matrixStack, entity);
        ICurioRenderer.rotateIfSneaking(matrixStack, entity);

        if (renderLayerParent.getModel() instanceof HumanoidModel<?> humanoidModel) {
            matrixStack.pushPose();

            // Align with the head
            humanoidModel.head.translateAndRotate(matrixStack);

            // Position on top of the head
            // Y: negative = up (above head), Z: slightly forward to center
            matrixStack.translate(0.0f, -0.55f, 0.0f);

            // Scale to crown size
            matrixStack.scale(0.6f, 0.6f, 0.6f);

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    matrixStack, renderTypeBuffer, entity.level(), 0
            );

            matrixStack.popPose();
        }
    }
}
