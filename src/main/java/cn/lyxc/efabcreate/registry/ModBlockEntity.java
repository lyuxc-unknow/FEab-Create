package cn.lyxc.efabcreate.registry;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import com.mojang.datafixers.DSL;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntity {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EFabCreate.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticInterfaceBlockEntity>> KINETIC_INTERFACE_BE =
            BLOCK_ENTITY_TYPES.register("kinetic_interface", () -> BlockEntityType.Builder.of(
                    KineticInterfaceBlockEntity::new,
                    ModBlock.KINETIC_INTERFACE.get()
            ).build(DSL.emptyPartType()));

    public static void init(IEventBus bus) {
        BLOCK_ENTITY_TYPES.register(bus);
    }
}
