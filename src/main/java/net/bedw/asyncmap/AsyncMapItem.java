package net.bedw.asyncmap;

import net.bedw.asyncmap.init.AMDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
/// @see net.minecraft.world.item.EmptyMapItem
public class AsyncMapItem extends Item {
    public AsyncMapItem(Properties props) {
        super(props);
    }

    @Override
    public void verifyComponentsAfterLoad(ItemStack stack) {
        var component = stack.get(AMDataComponents.EXPLORATION_MAP);
        if (component == null) return;
        component.populate(stack);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        var component = stack.get(AMDataComponents.COMPLETED_MAP);
        if (component == null) {
            player.displayClientMessage(Component.translatable("item.async_map.async_map.failure"), true);
            return InteractionResultHolder.success(stack);
        }
        player.displayClientMessage(Component.translatable("item.async_map.async_map.success"), true);
        stack.shrink(1);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.level().playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0F, 1.0F);
        var filled = component.stack();
        if (filled.isEmpty()) {
            filled = MapItem.create(level, player.getBlockX(), player.getBlockZ(), (byte) 0, true, false);
        }
        if (stack.isEmpty()) return InteractionResultHolder.consume(filled);
        if (!player.getInventory().add(filled)) {
            player.drop(filled, false);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltips, TooltipFlag flag) {
        tooltips.add(Component.translatable("item.async_map.async_map.status", stack.has(AMDataComponents.COMPLETED_MAP)
                ? Component.translatable("item.async_map.async_map.available")
                : Component.translatable("item.async_map.async_map.pending")
        ));
    }
}
