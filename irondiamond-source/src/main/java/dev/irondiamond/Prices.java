package dev.irondiamond;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public final class Prices {
    /** Highest price per diamond block seen in /orders, 0 = none yet. */
    public static double best = 0;
    private static long lastSeen = 0;
    private static final Pattern EACH = Pattern.compile(
        "\\$\\s*([\\d,]+(?:\\.\\d+)?)\\s*([kmb]?)\\s*(?:each|ᴇᴀᴄʜ)", Pattern.CASE_INSENSITIVE);

    public static void scan(MinecraftClient client) {
        if (!(client.currentScreen instanceof HandledScreen<?> screen)) return;
        double found = 0;
        for (Slot slot : screen.getScreenHandler().slots) {
            ItemStack stack = slot.getStack();
            if (!stack.isOf(Items.DIAMOND_BLOCK)) continue;
            LoreComponent lore = stack.get(DataComponentTypes.LORE);
            if (lore == null) continue;
            for (Text line : lore.lines()) {
                Matcher m = EACH.matcher(line.getString());
                if (m.find()) found = Math.max(found, parse(m.group(1), m.group(2)));
            }
        }
        if (found == 0) return;
        long now = System.currentTimeMillis();
        // A new visit (30s since the last one) starts over, so old prices don't stick.
        best = now - lastSeen > 30_000 ? found : Math.max(best, found);
        lastSeen = now;
    }

    private static double parse(String number, String suffix) {
        double value = Double.parseDouble(number.replace(",", ""));
        return switch (suffix.toLowerCase(Locale.ROOT)) {
            case "k" -> value * 1e3;
            case "m" -> value * 1e6;
            case "b" -> value * 1e9;
            default -> value;
        };
    }

    public static String format(double v) {
        String suffix = "";
        if (v >= 1e9) { v /= 1e9; suffix = "B"; }
        else if (v >= 1e6) { v /= 1e6; suffix = "M"; }
        else if (v >= 1e3) { v /= 1e3; suffix = "K"; }
        return String.format(Locale.US, "%.1f", v).replace(".0", "") + suffix;
    }
}
