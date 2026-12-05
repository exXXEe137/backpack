package com.exxxee.backpack.Network.payload;

import com.exxxee.backpack.ExxxeeBackpack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record ServerboundWindowCreativeSlotPayload(int windowId, Int2ObjectMap<ItemStack> slots, Int2ObjectMap<ItemStack> inventorySlots, ItemStack carried) implements CustomPacketPayload {

    public static final StreamCodec<FriendlyByteBuf, ServerboundWindowCreativeSlotPayload> STREAM_CODEC = CustomPacketPayload.codec(ServerboundWindowCreativeSlotPayload::write, ServerboundWindowCreativeSlotPayload::new);

    public static final CustomPacketPayload.Type<ServerboundWindowCreativeSlotPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID, "window_creative_slot"));

    private ServerboundWindowCreativeSlotPayload(final FriendlyByteBuf input) {
        this(
                input.readVarInt(),
                readItemStacks((RegistryFriendlyByteBuf) input),
                readItemStacks((RegistryFriendlyByteBuf) input),
                ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) input)
        );
    }

    private static Int2ObjectMap<ItemStack> readItemStacks(final RegistryFriendlyByteBuf input) {
        int size = input.readVarInt();
        Int2ObjectMap<ItemStack> stacks = new Int2ObjectOpenHashMap<>();
        for (int i = 0; i < size; i++) {
            stacks.put(input.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(input));
        }
        return stacks;
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.windowId);
        writeItemStacks(output, this.slots);
        writeItemStacks(output, this.inventorySlots);
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) output, this.carried);
    }

    private static void writeItemStacks(final FriendlyByteBuf output, final Int2ObjectMap<ItemStack> stacks) {
        output.writeVarInt(stacks.size());
        for (Int2ObjectMap.Entry<ItemStack> entry : stacks.int2ObjectEntrySet()) {
            output.writeVarInt(entry.getIntKey());
            ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) output, entry.getValue());
        }
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
