package dev.calyren.elsewhere.mixin;

import net.mcreator.places.procedures.Level0PortalEntityCollidesInTheBlockProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndPortalBlock.class)
public abstract class EndPortalBlockMixin {
    @Inject(method = "getPortalDestination", at = @At("HEAD"), cancellable = true)
    private void elsewhere$redirect(ServerLevel level, Entity entity, BlockPos pos,
                                    CallbackInfoReturnable<DimensionTransition> cir) {
        if (level.dimension() == Level.END) return;

        Level0PortalEntityCollidesInTheBlockProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), entity);
        cir.setReturnValue(null);
    }
}