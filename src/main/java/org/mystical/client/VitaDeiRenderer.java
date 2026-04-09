package org.mystical.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class VitaDeiRenderer implements ICurioRenderer {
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
            
            // Align with the body
            humanoidModel.body.translateAndRotate(matrixStack);
            
            // Offset to the right waist
            // Waist is lower on the body (positive Y), right side (negative X), front (negative Z)
            matrixStack.translate(-0.16f, 0.6f, -0.16f);
            
            // Scale it down to tattoo size
            matrixStack.scale(0.25f, 0.25f, 0.25f);
            
            // Render it flat
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, matrixStack, renderTypeBuffer, entity.level(), 0);
            
            matrixStack.popPose();
        }
    }
}
