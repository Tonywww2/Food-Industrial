package fi.trailer.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game leaves out the shadow under whoever stands on a dirt path or farmland, which then looks like floating. */
@Mixin(value = EntityRenderDispatcher.class, remap = false)
public abstract class ShadowMixin {
    private static final float TOP = 15 / 16F;

    @Shadow(remap = false)
    private static void m_114422_(PoseStack.Pose pose, VertexConsumer consumer, float alpha, float x, float y, float z, float u, float v) {
        throw new AssertionError();
    }

    @Inject(method = "m_277056_", at = @At("HEAD"), cancellable = true, remap = false)
    private static void fitrailer$low(PoseStack.Pose pose, VertexConsumer consumer, ChunkAccess chunk, LevelReader level, BlockPos pos,
                                      double x, double y, double z, float size, float strength, CallbackInfo info) {
        Block here = chunk.m_8055_(pos).m_60734_();
        if (!(here instanceof DirtPathBlock) && !(here instanceof FarmBlock)) {
            return;
        }
        info.cancel();
        float light = LightTexture.m_234316_(level.m_6042_(), level.m_46803_(pos.m_7494_()));
        float alpha = Math.min(1, (strength + TOP / 2) * 0.5F * light);
        if (alpha <= 0) {
            return;
        }
        float x0 = (float) (pos.m_123341_() - x);
        float z0 = (float) (pos.m_123343_() - z);
        float top = (float) (pos.m_123342_() + TOP - y);
        float u0 = -x0 / 2 / size + 0.5F;
        float u1 = -(x0 + 1) / 2 / size + 0.5F;
        float v0 = -z0 / 2 / size + 0.5F;
        float v1 = -(z0 + 1) / 2 / size + 0.5F;
        m_114422_(pose, consumer, alpha, x0, top, z0, u0, v0);
        m_114422_(pose, consumer, alpha, x0, top, z0 + 1, u0, v1);
        m_114422_(pose, consumer, alpha, x0 + 1, top, z0 + 1, u1, v1);
        m_114422_(pose, consumer, alpha, x0 + 1, top, z0, u1, v0);
    }
}
