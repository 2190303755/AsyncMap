package net.bedw.asyncmap.init;

import net.bedw.asyncmap.component.CompletedMap;
import net.bedw.asyncmap.component.ExplorationMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.bedw.asyncmap.AsyncMapMod.MOD_ID;

public interface AMDataComponents {
    DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, MOD_ID);

    DeferredHolder<DataComponentType<?>, DataComponentType<CompletedMap>> COMPLETED_MAP =
            REGISTRY.register("completed_map", () -> new DataComponentType.Builder<CompletedMap>()
                    .persistent(CompletedMap.CODEC)
                    .networkSynchronized(CompletedMap.STREAM_CODEC)
                    .cacheEncoding()
                    .build()
            );

    DeferredHolder<DataComponentType<?>, DataComponentType<ExplorationMap>> EXPLORATION_MAP =
            REGISTRY.register("exploration_map", () -> new DataComponentType.Builder<ExplorationMap>()
                    .persistent(ExplorationMap.CODEC)
                    .cacheEncoding()
                    .build()
            );
}
