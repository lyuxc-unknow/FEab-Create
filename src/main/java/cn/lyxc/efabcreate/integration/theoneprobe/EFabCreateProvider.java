package cn.lyxc.efabcreate.integration.theoneprobe;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class EFabCreateProvider implements IProbeInfoProvider {

    @Override
    public ResourceLocation getID() {
        return EFabCreate.rl("efabcreate");
    }

    @Override
    public void addProbeInfo(ProbeMode probeMode, IProbeInfo iProbeInfo, Player player, Level level, BlockState blockState, IProbeHitData iProbeHitData) {
        BlockEntity blockEntity = level.getBlockEntity(iProbeHitData.getPos());
        if (blockEntity instanceof KineticInterfaceBlockEntity kineticInterface) {
            float speed = kineticInterface.getSpeed();
            float capacity = kineticInterface.getStressCapacity();
            iProbeInfo.text(Component.translatable("info.efabcreate.speed", Math.round(speed * 100.0) / 100.0));
            if (capacity > 0) {
                iProbeInfo.text(Component.translatable("info.efabcreate.stress_capacity", Math.round(capacity * 100.0) / 100.0));
            }
            if (kineticInterface.isOverStressed()) {
                iProbeInfo.text(Component.translatable("info.efabcreate.overstressed"));
            }
        }
    }
}
