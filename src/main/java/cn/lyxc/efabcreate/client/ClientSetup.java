package cn.lyxc.efabcreate.client;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.registry.ModBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = EFabCreate.MODID, value = Dist.CLIENT)
public final class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntity.KINETIC_INTERFACE_BE.get(), KineticInterfaceRenderer::new);
    }

    private ClientSetup() {
    }
}
