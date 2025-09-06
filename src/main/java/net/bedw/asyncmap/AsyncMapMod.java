package net.bedw.asyncmap;

import net.bedw.asyncmap.init.AMDataComponents;
import net.bedw.asyncmap.init.AMItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(AsyncMapMod.MOD_ID)
public class AsyncMapMod {
    public static final String MOD_ID = "async_map";

    public AsyncMapMod(IEventBus modbus, ModContainer ignored) {
        modbus.addListener(AsyncMapMod::onClientSetup);
        AMDataComponents.REGISTRY.register(modbus);
        AMItems.REGISTRY.register(modbus);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(
                AMItems.ASYNC_MAP.get(),
                ResourceLocation.withDefaultNamespace("available"),
                (stack, level, entity, seed) ->
                        stack.has(AMDataComponents.COMPLETED_MAP) ? 1.0F : 0.0F
        ));
    }
}
