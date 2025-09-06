package net.bedw.asyncmap.init;

import net.bedw.asyncmap.AsyncMapItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.bedw.asyncmap.AsyncMapMod.MOD_ID;

public interface AMItems {
    DeferredRegister.Items REGISTRY = DeferredRegister.createItems(MOD_ID);
    DeferredItem<Item> ASYNC_MAP = REGISTRY.registerItem("async_map", AsyncMapItem::new);
}
