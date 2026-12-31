package com.scxr.everything.doe;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.client.DoeScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.function.Supplier;

public final class DoeNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(ScxrsEverything.MODID, "doe"), () -> VERSION, VERSION::equals, VERSION::equals);

    private DoeNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(Show.class, 0).encoder(Show::write).decoder(Show::read).consumerMainThread(Show::handle).add();
        CHANNEL.messageBuilder(Answer.class, 1).encoder(Answer::write).decoder(Answer::read).consumerMainThread(Answer::handle).add();
    }

    static void show(ServerPlayer player, Show page) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), page); }
    /** option -1 means the screen was closed. */
    public static void answer(int doe, int step, int option) { CHANNEL.sendToServer(new Answer(doe, step, option)); }

    /** A page of dialogue. No options means: close the screen. */
    public record Show(int doe, int step, Component line, List<Component> options, ItemStack give, ItemStack price, int priceCount, boolean yelling) {
        static Show close(int doe) { return new Show(doe, 0, Component.empty(), List.of(), ItemStack.EMPTY, ItemStack.EMPTY, 0, false); }

        void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.doe).writeVarInt(this.step);
            buf.writeComponent(this.line);
            buf.writeCollection(this.options, FriendlyByteBuf::writeComponent);
            buf.writeItem(this.give).writeItem(this.price).writeVarInt(this.priceCount);
            buf.writeBoolean(this.yelling);
        }

        static Show read(FriendlyByteBuf buf) {
            return new Show(buf.readVarInt(), buf.readVarInt(), buf.readComponent(), buf.readList(FriendlyByteBuf::readComponent), buf.readItem(), buf.readItem(), buf.readVarInt(), buf.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DoeScreen.show(this));
            context.get().setPacketHandled(true);
        }
    }

    public record Answer(int doe, int step, int option) {
        void write(FriendlyByteBuf buf) { buf.writeVarInt(this.doe).writeVarInt(this.step).writeVarInt(this.option); }
        static Answer read(FriendlyByteBuf buf) { return new Answer(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()); }

        void handle(Supplier<NetworkEvent.Context> context) {
            ServerPlayer player = context.get().getSender();
            if (player != null && player.level().getEntity(this.doe) instanceof DoeEntity entity) {
                if (this.option < 0) entity.endTalk(player);
                else entity.answer(player, this.step, this.option);
            }
            context.get().setPacketHandled(true);
        }
    }
}
