package cn.lyxc.efabcreate.registry;

import cn.lyxc.efabcreate.EFabCreate;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItem {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EFabCreate.MODID);

    public static final DeferredItem<BlockItem> KINETIC_INTERFACE_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlock.KINETIC_INTERFACE);

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
    }
}
