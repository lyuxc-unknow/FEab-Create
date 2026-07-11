package cn.lyxc.efabcreate;

import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import cn.lyxc.efabcreate.integration.theoneprobe.TOPCompatibility;
import cn.lyxc.efabcreate.registry.ModBlock;
import cn.lyxc.efabcreate.registry.ModBlockEntity;
import cn.lyxc.efabcreate.registry.ModItem;
import cn.lyxc.efabcreate.registry.ModRequirement;
import com.simibubi.create.api.boiler.BoilerHeater;
import mcjty.efab.registry.ModCreativeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(EFabCreate.MODID)
public class EFabCreate {
    public static final String MODID = "efabcreate";

    public EFabCreate(IEventBus bus) {
        ModBlock.init(bus);
        ModItem.init(bus);
        ModBlockEntity.init(bus);
        ModRequirement.init();

        bus.addListener(this::commonSetup);
        bus.addListener(this::addItemToCreativeTab);
        bus.addListener(TOPCompatibility::enqueueIMC);
    }

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> BoilerHeater.REGISTRY.register(ModBlock.KINETIC_INTERFACE.get(), (level, pos, state) -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof KineticInterfaceBlockEntity kinetic && Math.abs(kinetic.getSpeed()) > 0 && !kinetic.isOverStressed()) {
                return (float) Math.min(4, (int) (Math.abs(kinetic.getSpeed()) / 32f));
            }
            return BoilerHeater.NO_HEAT;
        }));
    }

    private void addItemToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == ModCreativeTabs.MAIN.get()) {
            event.accept(ModItem.KINETIC_INTERFACE_ITEM.get());
        }
    }
}
