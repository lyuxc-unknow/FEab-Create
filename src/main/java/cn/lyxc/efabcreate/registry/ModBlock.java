package cn.lyxc.efabcreate.registry;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.block.KineticInterfaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlock {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EFabCreate.MODID);

    public static final DeferredBlock<Block> KINETIC_INTERFACE = BLOCKS.register("kinetic_interface",
            () -> new KineticInterfaceBlock(machineProperties()));

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 6.0F)
                .noOcclusion();
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
