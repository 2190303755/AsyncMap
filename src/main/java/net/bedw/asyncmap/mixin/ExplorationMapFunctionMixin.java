package net.bedw.asyncmap.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.bedw.asyncmap.component.ExplorationMap;
import net.bedw.asyncmap.init.AMDataComponents;
import net.bedw.asyncmap.init.AMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExplorationMapFunction.class)
public abstract class ExplorationMapFunctionMixin {
    @Shadow
    @Final
    private TagKey<Structure> destination;

    @Shadow
    @Final
    private Holder<MapDecorationType> mapDecoration;

    @Shadow
    @Final
    private byte zoom;

    @Shadow
    @Final
    private int searchRadius;

    @Shadow
    @Final
    private boolean skipKnownStructures;

    @Inject(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootContext;getLevel()Lnet/minecraft/server/level/ServerLevel;"), cancellable = true)
    public void locateAsync(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> info, @Local Vec3 origin) {
        stack.set(AMDataComponents.EXPLORATION_MAP, new ExplorationMap(
                context.getLevel().dimension(),
                BlockPos.containing(origin),
                this.destination,
                this.mapDecoration,
                this.zoom,
                this.searchRadius,
                this.skipKnownStructures
        ));
        info.setReturnValue(stack.transmuteCopy(AMItems.ASYNC_MAP.get()));
    }

    private ExplorationMapFunctionMixin() {}
}
