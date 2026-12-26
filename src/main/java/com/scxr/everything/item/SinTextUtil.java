package com.scxr.everything.item;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

/** Animated crimson-to-violet text, used by the boss drops. */
public final class SinTextUtil {
    private SinTextUtil() {}

    public static MutableComponent shimmer(String text) {
        MutableComponent out = Component.empty();
        double time = (Util.getMillis() % 100000L) / 420.0;
        for (int i = 0; i < text.length(); i++) {
            float t = 0.5F + 0.5F * (float) Math.sin(time - i * 0.45);
            int r = (int) Mth.lerp(t, 255, 150), g = (int) Mth.lerp(t, 40, 70), b = (int) Mth.lerp(t, 70, 255);
            out.append(Component.literal(String.valueOf(text.charAt(i))).setStyle(Style.EMPTY.withColor(r << 16 | g << 8 | b).withItalic(false)));
        }
        return out;
    }
}
