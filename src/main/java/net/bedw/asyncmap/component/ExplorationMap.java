package net.bedw.asyncmap.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.bedw.asyncmap.StructureLocator;
import net.bedw.asyncmap.init.AMDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import static net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction.DEFAULT_DECORATION;
import static net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction.DEFAULT_DESTINATION;

/// @see net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction
public record ExplorationMap(
        ResourceKey<Level> dimension,
        BlockPos origin,
        TagKey<Structure> destination,
        Holder<MapDecorationType> decoration,
        byte zoom,
        int radius,
        boolean skipKnown
) {
    public static final Codec<ExplorationMap> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(ExplorationMap::dimension),
            BlockPos.CODEC.fieldOf("origin").forGetter(ExplorationMap::origin),
            TagKey.codec(Registries.STRUCTURE).optionalFieldOf("destination", DEFAULT_DESTINATION).forGetter(ExplorationMap::destination),
            MapDecorationType.CODEC.optionalFieldOf("decoration", DEFAULT_DECORATION).forGetter(ExplorationMap::decoration),
            Codec.BYTE.optionalFieldOf("zoom", (byte) 2).forGetter(ExplorationMap::zoom),
            Codec.INT.optionalFieldOf("radius", 50).forGetter(ExplorationMap::radius),
            Codec.BOOL.optionalFieldOf("skip_known", true).forGetter(ExplorationMap::skipKnown)
    ).apply(instance, ExplorationMap::new));

    public void populate(ItemStack stack) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        var level = server.getLevel(this.dimension);
        if (level == null) return;
        StructureLocator.getOrLocate(new StructureLocator(level, this.origin, this.destination, this.radius, this.skipKnown)).thenAcceptAsync(pos -> {
            if (pos == null) {
                stack.set(AMDataComponents.COMPLETED_MAP, new CompletedMap(ItemStack.EMPTY));
            } else {
                var result = MapItem.create(level, pos.getX(), pos.getZ(), this.zoom, true, true);
                MapItem.renderBiomePreviewMap(level, result);
                MapItemSavedData.addTargetDecoration(result, pos, "+", this.decoration);
                var name = stack.get(DataComponents.ITEM_NAME);
                if (name != null) {
                    result.set(DataComponents.ITEM_NAME, name);
                }
                stack.set(AMDataComponents.COMPLETED_MAP, new CompletedMap(result));
            }
            stack.remove(AMDataComponents.EXPLORATION_MAP);
        });
    }
}
