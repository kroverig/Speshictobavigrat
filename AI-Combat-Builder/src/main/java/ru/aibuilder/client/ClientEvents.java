package ru.aibuilder.client;

import net.minecraft.client.renderer.entity.AllayRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ru.aibuilder.AIBuilderMod;

@EventBusSubscriber(modid = AIBuilderMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AIBuilderMod.HELPER_BOT.get(), AllayRenderer::new);
    }
}
