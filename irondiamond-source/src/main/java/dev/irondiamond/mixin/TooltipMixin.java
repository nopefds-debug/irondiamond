package dev.irondiamond.mixin;

import dev.irondiamond.Prices;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class TooltipMixin {
    @Inject(method = "getTooltip", at = @At("RETURN"), cancellable = true)
    private void irondiamond$price(Item.TooltipContext context, PlayerEntity player,
                                   TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.isOf(Items.IRON_BLOCK) || Prices.best == 0) return;
        Text price = Text.literal("~").formatted(Formatting.GRAY)
            .append(Text.literal("$ ").formatted(Formatting.GREEN))
            .append(Text.literal(Prices.format(Prices.best * stack.getCount())).formatted(Formatting.WHITE));
        List<Text> lines = new ArrayList<>(cir.getReturnValue());
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).getString().contains("$")) {
                lines.set(i, price);
                cir.setReturnValue(lines);
                return;
            }
        }
        lines.add(Math.min(1, lines.size()), price);
        cir.setReturnValue(lines);
    }
}
