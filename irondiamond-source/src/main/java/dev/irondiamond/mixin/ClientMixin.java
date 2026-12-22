package dev.irondiamond.mixin;

import dev.irondiamond.Prices;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void irondiamond$tick(CallbackInfo ci) {
        Prices.scan((MinecraftClient) (Object) this);
    }
}
