package com.exxxee.backpack.Datacomponent;

import com.mojang.serialization.Codec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ShelfModulesData {

    public static final int SLOTS = 4;

    public static final Codec<ShelfModulesData> CODEC =
            Codec.list(ItemStack.OPTIONAL_CODEC).xmap(ShelfModulesData::new, ShelfModulesData::list);

    public static final StreamCodec<RegistryFriendlyByteBuf, ShelfModulesData> STREAM_CODEC =
            ItemStack.OPTIONAL_LIST_STREAM_CODEC.map(ShelfModulesData::new, ShelfModulesData::list);

    public static final ShelfModulesData EMPTY = new ShelfModulesData(List.of());

    private final NonNullList<ItemStack> items;

    public ShelfModulesData(List<ItemStack> source) {
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        int size = Math.min(SLOTS, source.size());
        for (int i = 0; i < size; i++) {
            ItemStack stack = source.get(i);
            this.items.set(i, stack == null ? ItemStack.EMPTY : stack.copy());
        }
    }

    public List<ItemStack> list() {
        return Collections.unmodifiableList(new ArrayList<>(this.items));
    }

    public ItemStack get(int index) {
        return index >= 0 && index < SLOTS ? this.items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ShelfModulesData modules)) return false;
        for (int i = 0; i < SLOTS; i++) {
            if (!ItemStack.matches(this.items.get(i), modules.items.get(i))) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 1;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            hash = 31 * hash + ItemStack.hashItemAndComponents(stack) + stack.getCount();
        }
        return hash;
    }

}
