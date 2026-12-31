package com.scxr.everything.doe;

import com.scxr.everything.registry.ModDimensions;
import com.scxr.everything.registry.ModStructures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/** One conversation between Doe and a player. All of it is decided on the server; the screen only shows it. */
public final class DoeTalk {
    private static final String KEY = "doe.scxrs_everything.";
    private final DoeEntity doe;
    private final ServerPlayer player;
    private final List<Runnable> actions = new ArrayList<>();
    private final List<Component> options = new ArrayList<>();
    private int step;

    DoeTalk(DoeEntity doe, ServerPlayer player) {
        this.doe = doe;
        this.player = player;
    }

    private static MutableComponent text(String key, Object... args) { return Component.translatable(KEY + key, args); }
    /** One of several lines that mean the same, so he doesn't repeat himself. */
    private MutableComponent any(String key, int count, Object... args) { return text(key + (1 + this.doe.getRandom().nextInt(count)), args); }

    private DoeTalk option(Component label, Runnable action) {
        this.options.add(label);
        this.actions.add(action);
        return this;
    }

    private void say(Component line, int deal, boolean yelling) {
        ItemStack give = ItemStack.EMPTY, price = ItemStack.EMPTY;
        int priceCount = 0;
        if (deal >= 0) {
            DoeDeals d = this.doe.deals();
            give = d.isDirections(deal) ? new ItemStack(Items.COMPASS).setHoverName(text("compass").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.LIGHT_PURPLE))) : d.give(deal);
            price = new ItemStack(d.priceItem(deal));
            priceCount = d.priceCount(deal);
        }
        DoeNetwork.show(this.player, new DoeNetwork.Show(this.doe.getId(), ++this.step, line, List.copyOf(this.options), give, price, priceCount, yelling));
    }

    /** Starts the next page: whatever was on offer before can no longer be picked. */
    private void page() {
        this.options.clear();
        this.actions.clear();
    }

    void choose(int step, int option) {
        if (step != this.step || option < 0 || option >= this.actions.size()) return;
        Runnable action = this.actions.get(option);
        this.page();
        action.run();
    }

    // ---- pages ----

    void greet() { this.menu(this.any(this.doe.isSulking() ? "sulk" : "hello", 3, this.player.getName())); }

    private void menu(Component line) {
        this.page();
        this.option(text("ask.deal"), () -> {
            if (this.doe.isSulking()) this.menu(this.any("sulk", 3, this.player.getName()));
            else this.offer(0, null);
        });
        this.option(text("ask.who"), () -> this.menu(this.any("who", 3)));
        this.option(text("ask.rumour"), () -> this.menu(this.any("rumour", 5)));
        this.option(text("ask.bye"), this::bye);
        this.say(line, -1, false);
    }

    private void bye() {
        this.doe.endTalk(this.player);
        DoeNetwork.show(this.player, DoeNetwork.Show.close(this.doe.getId()));
        this.player.displayClientMessage(Component.literal("<").append(this.doe.getName()).append("> ").append(this.any("bye", 3)), false);
    }

    private void offer(int i, Component line) {
        DoeDeals deals = this.doe.deals();
        int found = -1;
        for (int k = 0; k < deals.size() && found < 0; k++) if (!deals.soldOut((i + k) % deals.size())) found = (i + k) % deals.size();
        if (found < 0) {
            this.menu(text("sold_out"));
            return;
        }
        int deal = found;
        long day = deals.day();
        ItemStack give = deals.give(deal);
        if (line == null) line = deals.isDirections(deal) ? text("offer.directions") : deals.doeBuys(deal) ? this.any("offer.buy", 2) : this.any("offer.sell", 3);
        this.page();
        this.option(text("deal.yes"), () -> this.accept(deal, day));
        this.option(text(deals.doeBuys(deal) ? "deal.more" : "deal.less"), () -> this.haggle(deal));
        this.option(text("deal.other"), () -> this.offer(deal + 1, null));
        this.option(text("deal.no"), this::fail);
        this.say(line, deal, false);
    }

    private void haggle(int deal) {
        DoeDeals deals = this.doe.deals();
        if (deals.haggles(deal) >= 3) {
            this.offer(deal, text("haggle.enough"));
            return;
        }
        // every round he gets harder to move
        float mood = 1F - 0.25F * deals.haggles(deal);
        boolean buys = deals.doeBuys(deal);
        this.page();
        this.option(text(buys ? "haggle.more1" : "haggle.less1"), () -> this.press(deal, 0.15F, 0.80F * mood));
        this.option(text(buys ? "haggle.more2" : "haggle.less2"), () -> this.press(deal, 0.35F, 0.50F * mood));
        this.option(text(buys ? "haggle.more3" : "haggle.less3"), () -> this.press(deal, 0.70F, 0.15F * mood));
        this.option(text("haggle.back"), () -> this.offer(deal, text("haggle.relax")));
        this.say(this.any("haggle.ask", 2), deal, false);
    }

    private void press(int deal, float share, float chance) {
        if (this.doe.getRandom().nextFloat() >= chance) {
            this.fail();
            return;
        }
        this.doe.deals().haggle(deal, share);
        this.doe.playSound(SoundEvents.VILLAGER_YES, 1, 0.8F);
        this.offer(deal, this.any("haggle.ok", 3));
    }

    private void accept(int deal, long day) {
        DoeDeals deals = this.doe.deals();
        if (deals.day() != day || deals.soldOut(deal)) {     // midnight passed or someone else was faster
            this.menu(text("too_late"));
            return;
        }
        Item item = deals.priceItem(deal);
        int cost = deals.priceCount(deal);
        if (this.player.getInventory().clearOrCountMatchingItems(s -> isPlain(s, item), 0, this.player.inventoryMenu.getCraftSlots()) < cost) {
            this.fail();
            return;
        }
        ItemStack give = deals.isDirections(deal) ? this.directions() : deals.give(deal);
        if (give.isEmpty()) {
            this.menu(text("directions.lost"));
            return;
        }
        this.player.getInventory().clearOrCountMatchingItems(s -> isPlain(s, item), cost, this.player.inventoryMenu.getCraftSlots());
        this.player.containerMenu.broadcastChanges();
        deals.used(deal);
        ItemHandlerHelper.giveItemToPlayer(this.player, give);
        this.doe.playSound(SoundEvents.VILLAGER_CELEBRATE, 1, 0.8F);
        this.menu(deals.isDirections(deal) ? text("done.directions") : this.any("done", 3));
    }

    /** Named or enchanted things are never taken as payment. */
    private static boolean isPlain(ItemStack stack, Item item) { return stack.is(item) && !stack.hasTag(); }

    private void fail() {
        this.doe.yell();
        this.page();
        this.option(text("fail.sorry"), () -> this.menu(this.any("sulk", 3, this.player.getName())));
        this.option(text("fail.leave"), () -> {
            this.doe.endTalk(this.player);
            DoeNetwork.show(this.player, DoeNetwork.Show.close(this.doe.getId()));
        });
        this.say(text("yell"), -1, true);
    }

    /** A compass that points at the nearest cathedral once you are in the Scxr Realm. */
    private ItemStack directions() {
        ServerLevel realm = this.player.server.getLevel(ModDimensions.SCXR_REALM);
        if (realm == null) return ItemStack.EMPTY;
        var cathedral = realm.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(ModStructures.SCXR_CATHEDRAL);
        if (cathedral.isEmpty()) return ItemStack.EMPTY;
        var found = realm.getChunkSource().getGenerator().findNearestMapStructure(realm, HolderSet.direct(cathedral.get()), this.player.blockPosition(), 100, false);
        if (found == null) return ItemStack.EMPTY;
        BlockPos pos = found.getFirst();
        ItemStack compass = new ItemStack(Items.COMPASS);
        CompoundTag tag = compass.getOrCreateTag();
        tag.put("LodestonePos", NbtUtils.writeBlockPos(pos));
        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, ModDimensions.SCXR_REALM).result().ifPresent(d -> tag.put("LodestoneDimension", d));
        tag.putBoolean("LodestoneTracked", false);
        compass.setHoverName(text("compass").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.LIGHT_PURPLE)));
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(text("compass.where", pos.getX(), pos.getZ()).withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY)))));
        lore.add(StringTag.valueOf(Component.Serializer.toJson(text("compass.only").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.DARK_GRAY)))));
        compass.getOrCreateTagElement("display").put("Lore", lore);
        return compass;
    }
}
