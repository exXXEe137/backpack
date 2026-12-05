package com.exxxee.backpack.container;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class QuickInsert {

    private QuickInsert() {
    }

    public static boolean into(final Container container, final ItemStack stack) {
        if (stack.isEmpty()) return false;
        boolean moved = mergePass(container, stack);
        moved |= emptyPass(container, stack);
        return moved;
    }

    public static boolean into(final List<? extends Container> containers, final ItemStack stack) {
        if (stack.isEmpty()) return false;
        boolean moved = false;
        for (Container container : containers) {
            if (stack.isEmpty()) break;
            moved |= mergePass(container, stack);
        }
        for (Container container : containers) {
            if (stack.isEmpty()) break;
            moved |= emptyPass(container, stack);
        }
        return moved;
    }

    private static boolean mergePass(final Container container, final ItemStack stack) {
        boolean moved = false;
        int size = container.getContainerSize();
        for (int slot = 0; slot < size && !stack.isEmpty(); slot++) {
            ItemStack target = container.getItem(slot);
            if (target.isEmpty() || !ItemStack.isSameItemSameComponents(target, stack)) continue;
            if (!container.canPlaceItem(slot, stack)) continue;
            int max = Math.min(target.getMaxStackSize(), stack.getMaxStackSize());
            if (target.getCount() >= max) continue;
            int add = Math.min(stack.getCount(), max - target.getCount());
            ItemStack merged = target.copy();
            merged.grow(add);
            container.setItem(slot, merged);
            stack.shrink(add);
            moved = true;
        }
        return moved;
    }

    private static boolean emptyPass(final Container container, final ItemStack stack) {
        boolean moved = false;
        int size = container.getContainerSize();
        for (int slot = 0; slot < size && !stack.isEmpty(); slot++) {
            ItemStack target = container.getItem(slot);
            if (!target.isEmpty() || !container.canPlaceItem(slot, stack)) continue;
            int max = Math.min(stack.getMaxStackSize(), container.getMaxStackSize());
            int add = Math.min(stack.getCount(), max);
            ItemStack placed = stack.copy();
            placed.setCount(add);
            container.setItem(slot, placed);
            stack.shrink(add);
            moved = true;
        }
        return moved;
    }
}
