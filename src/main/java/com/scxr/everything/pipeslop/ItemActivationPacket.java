package com.scxr.everything.pipeslop;

import com.scxr.everything.client.ClientItemActivation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Plays the totem-style "item flies at the screen" animation with any item. */
public record ItemActivationPacket(ItemStack stack) {
    public void encode(FriendlyByteBuf buffer) { buffer.writeItem(this.stack); }

    public static ItemActivationPacket decode(FriendlyByteBuf buffer) { return new ItemActivationPacket(buffer.readItem()); }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientItemActivation.show(this.stack));
        context.get().setPacketHandled(true);
    }
}
