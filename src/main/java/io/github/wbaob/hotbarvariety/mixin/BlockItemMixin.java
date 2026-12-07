package io.github.wbaob.hotbarvariety.mixin;

import io.github.wbaob.hotbarvariety.HotbarVariety;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void hotbarVariety$afterPlacement(BlockPlaceContext context,
                                             CallbackInfoReturnable<InteractionResult> callback) {
        if (callback.getReturnValue().consumesAction() && context.getHand() == InteractionHand.MAIN_HAND
                && context.getPlayer() instanceof LocalPlayer player) {
            HotbarVariety.placedBlock(player);
        }
    }
}
