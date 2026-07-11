package cn.lyxc.efabcreate.client;

import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class KineticInterfaceRenderer extends SafeBlockEntityRenderer<KineticInterfaceBlockEntity> {

    public KineticInterfaceRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(KineticInterfaceBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                              MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.getLevel() == null) {
            return;
        }

        BlockState state = blockEntity.getBlockState();

        for (Direction direction : Direction.values()) {
            Direction.Axis axis = direction.getAxis();
            float angle = KineticBlockEntityRenderer.getAngleForBe(
                    blockEntity, blockEntity.getBlockPos(), axis);

            SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, direction);
            KineticBlockEntityRenderer.kineticRotationTransform(
                    shaft, blockEntity, axis, angle, packedLight);
            shaft.renderInto(poseStack, bufferSource.getBuffer(RenderType.solid()));
        }
    }
}
