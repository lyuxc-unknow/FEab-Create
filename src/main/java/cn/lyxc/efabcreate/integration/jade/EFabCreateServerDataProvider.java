package cn.lyxc.efabcreate.integration.jade;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public class EFabCreateServerDataProvider implements IServerDataProvider<BlockAccessor> {
    static final EFabCreateServerDataProvider INSTANCE = new EFabCreateServerDataProvider();

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        BlockEntity blockEntity = accessor.getBlockEntity();

        if (blockEntity instanceof KineticInterfaceBlockEntity entity) {
            tag.putFloat("efabcreate:speed", Math.round(entity.getSpeed() * 100.0) / 100.0f);
            tag.putFloat("efabcreate:stress_capacity", Math.round(entity.getStressCapacity() * 100.0) / 100.0f);
            tag.putBoolean("efabcreate:overstressed", entity.isOverStressed());
        }
    }

    @Override
    public ResourceLocation getUid() {
        return EFabCreate.rl("server_data");
    }
}
