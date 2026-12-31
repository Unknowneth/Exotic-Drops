package com.notunanancyowen.exotic.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;

public class SonicBoomerangRenderer extends EntityRenderer<SonicBoomerangEntity> {
    private final ItemRenderer itemRenderer;
    public SonicBoomerangRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }
    public void render(SonicBoomerangEntity sonicBoomerangEntity, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(g, sonicBoomerangEntity.yRotO, sonicBoomerangEntity.getYRot()) + 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(g, sonicBoomerangEntity.xRotO, sonicBoomerangEntity.getXRot()) - 90.0F));
        poseStack.mulPose(Axis.YN.rotationDegrees(sonicBoomerangEntity.getSpinDirection() * -90F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-sonicBoomerangEntity.getRotationAmount(g) - Mth.lerp(g, sonicBoomerangEntity.yRotO, sonicBoomerangEntity.getYRot())));
        this.itemRenderer.renderStatic(sonicBoomerangEntity.getItem(), ItemDisplayContext.FIXED, i, OverlayTexture.NO_OVERLAY, poseStack, multiBufferSource, sonicBoomerangEntity.level(), sonicBoomerangEntity.getId());
        poseStack.popPose();
        super.render(sonicBoomerangEntity, f, g, poseStack, multiBufferSource, i);
    }
    @Override @NotNull public ResourceLocation getTextureLocation(SonicBoomerangEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
    @Override protected int getBlockLightLevel(SonicBoomerangEntity entity, BlockPos blockPos) {
        return Math.max(super.getBlockLightLevel(entity, blockPos), 10);
    }
}
