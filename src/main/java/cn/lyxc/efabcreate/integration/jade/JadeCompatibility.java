package cn.lyxc.efabcreate.integration.jade;

import cn.lyxc.efabcreate.block.KineticInterfaceBlock;
import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadeCompatibility implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(EFabCreateServerDataProvider.INSTANCE, KineticInterfaceBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(EFabCreateBlockComponentProvider.INSTANCE, KineticInterfaceBlock.class);
    }
}
