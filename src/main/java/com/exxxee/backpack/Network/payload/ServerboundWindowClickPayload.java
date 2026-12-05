package com.exxxee.backpack.Network.payload;

import com.exxxee.backpack.ExxxeeBackpack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;

public record ServerboundWindowClickPayload(int windowId, int slotindex, int buttonNum, ContainerInput containerInput) implements CustomPacketPayload {

    public static final StreamCodec<FriendlyByteBuf, ServerboundWindowClickPayload> STREAM_CODEC = CustomPacketPayload.codec(ServerboundWindowClickPayload::write, ServerboundWindowClickPayload::new);

    public static final CustomPacketPayload.Type<ServerboundWindowClickPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID, "window_click"));

    private ServerboundWindowClickPayload(final FriendlyByteBuf input) {
        this(input.readVarInt(), input.readVarInt(), input.readVarInt(), input.readEnum(ContainerInput.class));
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.windowId);
        output.writeVarInt(this.slotindex);
        output.writeVarInt(this.buttonNum);
        output.writeEnum(this.containerInput);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
