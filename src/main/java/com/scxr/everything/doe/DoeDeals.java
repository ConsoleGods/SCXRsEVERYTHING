package com.scxr.everything.doe;

import com.scxr.everything.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** What one Doe has on offer today. The list follows from his id and the day, so only the haggling has to be saved. */
public final class DoeDeals {
    /** give: what the player gets. price: what the player pays. When Doe is buying, the emeralds are on the give side. */
    private record Base(ItemLike give, int giveCount, ItemLike price, int priceCount) {
        boolean doeBuys() { return this.give.asItem() == Items.EMERALD; }
    }

    private static final int SLOTS = 4;
    private final long day;
    private final List<Base> list;
    private final int[] emeralds, haggles, uses;

    private DoeDeals(long day, List<Base> list) {
        this.day = day;
        this.list = list;
        this.emeralds = new int[SLOTS];
        this.haggles = new int[SLOTS];
        this.uses = new int[SLOTS];
        for (int i = 0; i < SLOTS; i++) this.emeralds[i] = list.get(i).doeBuys() ? list.get(i).giveCount : list.get(i).priceCount;
    }

    private static List<Base> selling() {
        return new ArrayList<>(List.of(
                new Base(ModItems.SCXR_SPARK.get(), 1, Items.EMERALD, 12),
                new Base(ModItems.SHOCKITE_CRYSTAL.get(), 6, Items.EMERALD, 14),
                new Base(ModItems.SCXRITE_INGOT.get(), 8, Items.EMERALD, 16),
                new Base(ModItems.SHOCK_COLLAR.get(), 1, Items.EMERALD, 26),
                new Base(ModItems.USELESSNESS_ESSENCE.get(), 4, Items.EMERALD, 20),
                new Base(ModItems.VOID_BUBBLER.get(), 1, Items.EMERALD, 37),
                new Base(ModItems.COBBLE_GEN_SWORD.get(), 1, Items.EMERALD, 32),
                new Base(ModItems.SCXRITY_GEM.get(), 1, Items.EMERALD, 52),
                new Base(Items.GOLDEN_APPLE, 2, Items.EMERALD, 14),
                new Base(Items.ENDER_PEARL, 5, Items.EMERALD, 15)));
    }

    private static List<Base> buying() {
        return new ArrayList<>(List.of(
                new Base(Items.EMERALD, 7, ModItems.RAW_SCXRITE.get(), 10),
                new Base(Items.EMERALD, 8, ModItems.SHOCKITE_CRYSTAL.get(), 5),
                new Base(Items.EMERALD, 30, ModItems.SCXRITY_GEM.get(), 1),
                new Base(Items.EMERALD, 5, Items.IRON_INGOT, 12),
                new Base(Items.EMERALD, 4, Items.ROTTEN_FLESH, 24),
                new Base(Items.EMERALD, 6, Items.GUNPOWDER, 10),
                new Base(Items.EMERALD, 3, Items.COBBLESTONE, 64)));
    }

    public static DoeDeals forDay(UUID doe, long day) {
        RandomSource random = RandomSource.create(doe.getLeastSignificantBits() ^ doe.getMostSignificantBits() ^ (day * 0x9E3779B97F4A7C15L));
        List<Base> sell = selling(), buy = buying(), today = new ArrayList<>();
        today.add(sell.remove(random.nextInt(sell.size())));
        today.add(buy.remove(random.nextInt(buy.size())));
        today.add(sell.remove(random.nextInt(sell.size())));
        // the way to Lord Scxr is always the last thing he brings up
        today.add(new Base(Items.COMPASS, 1, Items.EMERALD, 37));
        return new DoeDeals(day, today);
    }

    public long day() { return this.day; }
    public int size() { return SLOTS; }
    public boolean doeBuys(int i) { return this.list.get(i).doeBuys(); }
    public boolean isDirections(int i) { return i == SLOTS - 1; }
    public int emeralds(int i) { return this.emeralds[i]; }
    public int haggles(int i) { return this.haggles[i]; }
    public boolean soldOut(int i) { return this.uses[i] >= (this.isDirections(i) ? 1 : 3); }
    public void used(int i) { this.uses[i]++; }

    /** What the player receives. */
    public ItemStack give(int i) { Base b = this.list.get(i); return new ItemStack(b.give, b.doeBuys() ? this.emeralds[i] : b.giveCount); }
    public Item priceItem(int i) { return this.list.get(i).price.asItem(); }
    public int priceCount(int i) { Base b = this.list.get(i); return b.doeBuys() ? b.priceCount : this.emeralds[i]; }

    /** Moves the emerald side by a share of the current price in the player's favour. */
    public void haggle(int i, float share) {
        int now = this.emeralds[i], step = Math.max(1, Math.round(now * share));
        this.emeralds[i] = this.doeBuys(i) ? Math.min(64, now + step) : Math.max(1, now - step);
        this.haggles[i]++;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Day", this.day);
        tag.putIntArray("Emeralds", this.emeralds);
        tag.putIntArray("Haggles", this.haggles);
        tag.putIntArray("Uses", this.uses);
        return tag;
    }

    public static DoeDeals load(UUID doe, CompoundTag tag) {
        DoeDeals deals = forDay(doe, tag.getLong("Day"));
        copy(tag.getIntArray("Emeralds"), deals.emeralds);
        copy(tag.getIntArray("Haggles"), deals.haggles);
        copy(tag.getIntArray("Uses"), deals.uses);
        return deals;
    }

    private static void copy(int[] from, int[] to) { if (from.length == to.length) System.arraycopy(from, 0, to, 0, to.length); }
}
