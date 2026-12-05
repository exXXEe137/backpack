package com.exxxee.backpack.client.multiplayer;

import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Network.payload.ServerboundWindowClickPayload;
import com.exxxee.backpack.Network.payload.ServerboundWindowCreativeSlotPayload;
import com.exxxee.backpack.api.IBackpackHost;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static com.exxxee.backpack.ExxxeeBackpack.LOGGER;

public class BackpackMultiPlayerGameMode {

    public static void handleContainerInput(final int windowId, final int slotNum, final int buttonNum, final ContainerInput containerInput, final Player player) {
        AbstractBackpackMenu bakcpackMenu = ((IBackpackHost)player).getBackpackMenu(windowId);
        if (bakcpackMenu == null || windowId != bakcpackMenu.containerId) {
            LOGGER.warn("Ignoring click in mismatching window. Click in {}, player has {}.", windowId, bakcpackMenu == null ? -1 : bakcpackMenu.containerId);
            return;
        }

        boolean creative = player.hasInfiniteMaterials();
        boolean quickMove = containerInput == ContainerInput.QUICK_MOVE;

        if (creative && quickMove) {
            ClientPlayNetworking.send(new ServerboundWindowClickPayload(windowId, slotNum, buttonNum, containerInput));
            return;
        }

        NonNullList<Slot> slots = bakcpackMenu.slots;
        int slotCount = slots.size();
        List<ItemStack> itemsBeforeClick = Lists.<ItemStack>newArrayListWithCapacity(slotCount);
        for (Slot slot : slots) {
            itemsBeforeClick.add(slot.getItem().copy());
        }

        bakcpackMenu.clicked(slotNum, buttonNum, containerInput, player);

        if (creative) {
            Int2ObjectMap<ItemStack> changedSlots = new Int2ObjectOpenHashMap<>();
            for (int i = 0; i < slotCount; i++) {
                ItemStack before = itemsBeforeClick.get(i);
                ItemStack after = slots.get(i).getItem();
                if (!ItemStack.matches(before, after)) {
                    changedSlots.put(i, after.copy());
                }
            }

            Int2ObjectMap<ItemStack> inventorySlots = new Int2ObjectOpenHashMap<>();
            if (containerInput == ContainerInput.SWAP && (buttonNum >= 0 && buttonNum < 9 || buttonNum == 40)) {
                inventorySlots.put(buttonNum, player.getInventory().getItem(buttonNum).copy());
            }
            ItemStack carried = player.containerMenu.getCarried().copy();
            ClientPlayNetworking.send(new ServerboundWindowCreativeSlotPayload(windowId, changedSlots, inventorySlots, carried));
            return;
        }

        ClientPlayNetworking.send(new ServerboundWindowClickPayload(windowId, slotNum, buttonNum, containerInput));
    }
}
