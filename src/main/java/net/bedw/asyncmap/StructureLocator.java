package net.bedw.asyncmap;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public record StructureLocator(
        ServerLevel level,
        BlockPos origin,
        TagKey<Structure> destination,
        int radius,
        boolean skipKnown
) {
    private static final Cache<StructureLocator, CompletableFuture<BlockPos>> TASKS =
            CacheBuilder.newBuilder().expireAfterWrite(Duration.ofMinutes(5)).build();

    public BlockPos locate() {
        return this.level.findNearestMapStructure(this.destination, this.origin, this.radius, this.skipKnown);
    }

    public static CompletableFuture<BlockPos> getOrLocate(StructureLocator locator) {
        var existing = TASKS.getIfPresent(locator);
        if (existing != null) return existing;
        synchronized (TASKS) {
            existing = TASKS.getIfPresent(locator);
            if (existing != null) return existing;
            existing = new CompletableFuture<BlockPos>().completeAsync(locator::locate);
            TASKS.put(locator, existing);
            return existing;
        }
    }
}
