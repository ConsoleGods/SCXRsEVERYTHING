package com.scxr.everything.client;

import com.scxr.everything.client.render.DoeRenderer;
import com.scxr.everything.doe.DoeEntity;
import com.scxr.everything.doe.DoeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;


/** The conversation with Doe: him on the left, what he says next to him, the deal on the table and your answers below. */
public class DoeScreen extends Screen {
    private static final int EDGE = 0xFFB98A2E, INK = 0xF0140E1A, PANEL = 0xF0201729, PLATE = 0xFF3A2748;
    private DoeNetwork.Show page;
    private int age, left, top, w, h, textX, textW, rowY;
    private float shown;
    private boolean answered;

    private DoeScreen(DoeNetwork.Show page) {
        super(Component.translatable("entity.scxrs_everything.doe"));
        this.page = page;
    }

    public static void show(DoeNetwork.Show page) {
        Minecraft mc = Minecraft.getInstance();
        if (page.options().isEmpty()) {
            if (mc.screen instanceof DoeScreen) mc.setScreen(null);
        } else if (mc.screen instanceof DoeScreen open) {
            open.page = page;
            open.shown = 0;
            open.age = 0;
            open.answered = false;
            open.rebuildWidgets();
        } else if (mc.screen == null) {
            mc.setScreen(new DoeScreen(page));
        } else {
            DoeNetwork.answer(page.doe(), page.step(), -1);
        }
    }

    private boolean hasDeal() { return !this.page.give().isEmpty(); }

    @Override
    protected void init() {
        this.w = Math.min(380, this.width - 16);
        int side = Math.min(92, this.w / 4);
        this.textW = this.w - side - 22;
        int rows = this.page.options().size();
        int body = 22 + Math.max(3, this.font.split(this.page.line(), this.textW).size()) * 11 + (this.hasDeal() ? 30 : 0);
        this.h = Math.min(this.height - 8, body + rows * 19 + 10);
        this.left = (this.width - this.w) / 2;
        this.top = Math.max(4, this.height - this.h - Math.min(28, (this.height - this.h) / 2));
        this.textX = this.left + side + 12;
        this.rowY = this.top + this.h - rows * 19 - 5;
        for (int i = 0; i < rows; i++) {
            int option = i;
            this.addRenderableWidget(new Choice(this.textX, this.rowY + i * 19, this.textW, Component.literal((i + 1) + ". ").append(this.page.options().get(i)), () -> this.pick(option)));
        }
    }

    private void pick(int option) {
        if (this.answered || option >= this.page.options().size()) return;
        this.answered = true;
        DoeNetwork.answer(this.page.doe(), this.page.step(), option);
    }

    @Override
    public void tick() {
        this.age++;
        this.shown += 2.4F;
        DoeEntity doe = this.doe();
        if (doe == null || !doe.isAlive() || this.minecraft.player == null || this.minecraft.player.distanceToSqr(doe) > 100) this.onClose();
    }

    private DoeEntity doe() { return this.minecraft.level != null && this.minecraft.level.getEntity(this.page.doe()) instanceof DoeEntity d ? d : null; }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key >= 49 && key <= 57 && key - 49 < this.page.options().size()) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
            this.pick(key - 49);
            return true;
        }
        if (this.minecraft.options.keyInventory.matches(key, scan)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void onClose() {
        DoeNetwork.answer(this.page.doe(), this.page.step(), -1);
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(@NotNull GuiGraphics g, int mx, int my, float partial) {
        boolean yell = this.page.yelling();
        float t = this.age + partial;
        // the shake follows the Distortion Effects setting
        float power = yell ? Math.max(0, 1 - t / 24F) * this.minecraft.options.screenEffectScale().get().floatValue() * 5 : 0;
        g.pose().pushPose();
        g.pose().translate(Mth.sin(t * 5.1F) * power, Mth.cos(t * 6.3F) * power, 0);

        g.fillGradient(0, this.top - 30, this.width, this.height, 0x00000000, 0xA0000000);
        int edge = yell ? 0xFFE01B3C : EDGE;
        g.fill(this.left - 2, this.top - 2, this.left + this.w + 2, this.top + this.h + 2, edge);
        g.fill(this.left - 1, this.top - 1, this.left + this.w + 1, this.top + this.h + 1, INK);
        g.fill(this.left, this.top, this.left + this.w, this.top + this.h, yell ? 0xF0330A14 : PANEL);

        // portrait
        int px0 = this.left + 5, px1 = this.textX - 8, py0 = this.top + 5, py1 = this.top + this.h - 5;
        g.fill(px0 - 1, py0 - 1, px1 + 1, py1 + 1, edge);
        g.fillGradient(px0, py0, px1, py1, yell ? 0xFF6B0F20 : 0xFF4A3358, 0xFF120C18);
        DoeEntity doe = this.doe();
        if (doe != null) {
            int size = Math.min(62, (py1 - py0) / 2);
            g.enableScissor(px0, py0, px1, py1);
            DoeRenderer.portrait = true;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, (px0 + px1) / 2, py0 + 14 + (int) (size * 2.05F), size, (px0 + px1) / 2F - mx, py0 + 14 + size * 0.45F - my, doe);
            DoeRenderer.portrait = false;
            g.disableScissor();
        }

        // name plate
        int nw = this.font.width(this.title) + 12;
        g.fill(this.textX - 1, this.top - 9, this.textX + nw + 1, this.top + 6, edge);
        g.fill(this.textX, this.top - 8, this.textX + nw, this.top + 5, PLATE);
        g.drawString(this.font, this.title, this.textX + 6, this.top - 5, 0xFFFFE7A8, false);

        if (yell) {
            float scale = Math.min(2.4F, this.textW / (float) Math.max(1, this.font.width(this.page.line()))) * (1 + 0.35F * Math.max(0, 1 - t / 6F));
            g.pose().pushPose();
            g.pose().translate(this.textX + this.textW / 2F, this.top + 26, 0);
            g.pose().scale(scale, scale, 1);
            g.drawCenteredString(this.font, this.page.line(), 0, -4, 0xFFFF3B4E);
            g.pose().popPose();
        } else {
            int budget = (int) this.shown, y = this.top + 14;
            for (FormattedCharSequence line : this.font.split(this.page.line(), this.textW)) {
                int[] left = {budget};
                FormattedCharSequence cut = sink -> line.accept((i, style, c) -> left[0]-- <= 0 || sink.accept(i, style, c));
                if (budget > 0) g.drawString(this.font, cut, this.textX, y, 0xFFF3ECDD, false);
                int[] n = {0};
                line.accept((i, style, c) -> { n[0]++; return true; });
                budget -= n[0];
                y += 11;
            }
        }
        if (this.hasDeal()) this.renderDeal(g, mx, my);
        super.render(g, mx, my, partial);
        g.pose().popPose();
    }

    private void renderDeal(GuiGraphics g, int mx, int my) {
        int y = this.rowY - 28;
        g.fill(this.textX, y, this.textX + this.textW, y + 24, 0xFF120C18);
        g.fill(this.textX, y, this.textX + 2, y + 24, EDGE);
        Component pay = Component.translatable("doe.scxrs_everything.you_give"), get = Component.translatable("doe.scxrs_everything.you_get");
        int half = this.textW / 2;
        this.side(g, pay, this.page.price(), this.page.priceCount(), this.textX + 8, y, mx, my);
        this.side(g, get, this.page.give(), this.page.give().getCount(), this.textX + half + 4, y, mx, my);
    }

    private void side(GuiGraphics g, Component label, ItemStack stack, int count, int x, int y, int mx, int my) {
        g.drawString(this.font, label, x, y + 8, 0xFFB9A7C9, false);
        int ix = x + this.font.width(label) + 6;
        g.renderItem(stack, ix, y + 4);
        g.drawString(this.font, "x" + count, ix + 20, y + 8, 0xFFFFFFFF, false);
        if (mx >= ix && mx < ix + 18 && my >= y + 3 && my < y + 21) this.setTooltipForNextRenderPass(Screen.getTooltipFromItem(this.minecraft, stack).stream().map(Component::getVisualOrderText).toList());
    }

    private static class Choice extends AbstractButton {
        private final Runnable action;

        Choice(int x, int y, int w, Component label, Runnable action) {
            super(x, y, w, 17, label);
            this.action = action;
        }

        @Override public void onPress() { this.action.run(); }
        @Override protected void updateWidgetNarration(@NotNull NarrationElementOutput out) { this.defaultButtonNarrationText(out); }

        @Override
        protected void renderWidget(@NotNull GuiGraphics g, int mx, int my, float partial) {
            boolean on = this.isHoveredOrFocused();
            g.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, on ? 0xFFB98A2E : 0xFF3A2748);
            g.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, on ? 0xFF4E3560 : 0xFF2A1C36);
            renderScrollingString(g, Minecraft.getInstance().font, this.getMessage(), this.getX() + 6, this.getY(), this.getX() + this.width - 6, this.getY() + this.height, on ? 0xFFFFE7A8 : 0xFFE6DCEF);
        }
    }

}
