package com.notunanancyowen.exotic.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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

public class WitheringEdgeRenderer extends EntityRenderer<WitheringEdgeEntity> {
    private final ItemRenderer itemRenderer;
    public WitheringEdgeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0F;
        this.itemRenderer = context.getItemRenderer();
    }
    @Override public void render(WitheringEdgeEntity entity, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        poseStack.pushPose();
        float size = Math.min(2F, (entity.tickCount + g) / 3F);
        if(entity.tickCount > 10) size *= 1F - (entity.tickCount + g - 10) * 0.2F;
        poseStack.scale(size, size, size);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(g, entity.yRotO, entity.getYRot()) + 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(g, entity.xRotO, entity.getXRot()) + 90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-2F));
        this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.FIXED, i, OverlayTexture.pack(1F, false), poseStack, multiBufferSource, entity.level(), entity.getId());
        poseStack.mulPose(Axis.YP.rotationDegrees(4F));
        this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.FIXED, i, OverlayTexture.pack(1F, false), poseStack, multiBufferSource, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, f, g, poseStack, multiBufferSource, i);
    }
    @Override @NotNull public ResourceLocation getTextureLocation(WitheringEdgeEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
    @Override protected int getBlockLightLevel(WitheringEdgeEntity entity, BlockPos blockPos) {
        return 15;
    }
    @Override protected int getSkyLightLevel(WitheringEdgeEntity entity, BlockPos blockPos) {
        return 15;
    }

}
