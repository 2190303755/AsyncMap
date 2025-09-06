package net.bedw.asyncmap.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record CompletedMap(ItemStack stack) {
    public static final StreamCodec<RegistryFriendlyByteBuf, CompletedMap> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public @NotNull CompletedMap decode(@NotNull RegistryFriendlyByteBuf buffer) {
            return new CompletedMap(ItemStack.EMPTY);
        }

        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf buffer, @NotNull CompletedMap value) {}
    };
    public static final Codec<CompletedMap> CODEC =
            ItemStack.OPTIONAL_CODEC.xmap(CompletedMap::new, CompletedMap::stack);

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof CompletedMap && ItemStack.matches(this.stack, ((CompletedMap) obj).stack);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(this.stack);
    }
}
