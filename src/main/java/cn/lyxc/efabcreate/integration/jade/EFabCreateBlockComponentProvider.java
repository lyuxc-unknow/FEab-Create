package cn.lyxc.efabcreate.integration.jade;

import cn.lyxc.efabcreate.EFabCreate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class EFabCreateBlockComponentProvider implements IBlockComponentProvider {
    static final EFabCreateBlockComponentProvider INSTANCE = new EFabCreateBlockComponentProvider();

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig iPluginConfig) {
        CompoundTag data = accessor.getServerData();
        if (data.contains("efabcreate:speed")) {
            tooltip.add(Component.translatable("info.efabcreate.speed", data.getFloat("efabcreate:speed")));
        }
        if (data.contains("efabcreate:stress_capacity") && data.getFloat("efabcreate:stress_capacity") > 0) {
            tooltip.add(Component.translatable("info.efabcreate.stress_capacity", data.getFloat("efabcreate:stress_capacity")));
        }
        if (data.getBoolean("efabcreate:overstressed")) {
            tooltip.add(Component.translatable("info.efabcreate.overstressed"));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return EFabCreate.rl("efabcreate_block_component");
    }
}
