package dev.calyren.elsewhere.mixin;

import dev.calyren.elsewhere.Config;
import net.mcreator.places.PlacesMod;
import net.mcreator.places.item.GlitchedKeyItem;
import net.mcreator.places.network.PlacesModVariables;
import net.mcreator.places.procedures.ExitKeyUseProcedure;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(GlitchedKeyItem.class)
public class GlitchedKeyItemMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    public void elsewhere$tweaks(ItemStack itemstack, Level world, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (Config.KEY_TWEAKS.getAsBoolean()) {
            double x = entity.getX();
            double y = entity.getY();
            double z = entity.getZ();

            if (entity != null) {
                if (!entity.level().isClientSide() && entity.getServer() != null) {
                    entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), Objects.requireNonNull(entity.level().getServer()), entity), "execute in minecraft:overworld run tp @s ~ 400 ~");
                }

                if (!entity.level().isClientSide() && entity.getServer() != null) {
                    entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), Objects.requireNonNull(entity.level().getServer()), entity), "playsound places:glitched_portal master @s");
                }

                if (entity instanceof LivingEntity) {
                    LivingEntity _entity = entity;
                    if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 1, false, true));
                    }
                }

                if (entity instanceof LivingEntity) {
                    LivingEntity _entity = entity;
                    if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 1, false, true));
                    }
                }

                if (entity instanceof LivingEntity) {
                    LivingEntity _entity = entity;
                    if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 8, false, true));
                    }
                }

                PlacesModVariables.PlayerVariables _vars = entity.getData(PlacesModVariables.PLAYER_VARIABLES);
                _vars.escape_stage = 2.0F;
                _vars.markSyncDirty();
                PlacesMod.queueServerWork(2, () -> {
                    entity.teleportTo(x, 400.0F, z);
                    if (entity instanceof ServerPlayer _serverPlayer) {
                        _serverPlayer.connection.teleport(x, 400.0F, z, entity.getYRot(), entity.getXRot());
                    }
                });
            }

            if (!world.isClientSide() && world.dimension() == Level.OVERWORLD
                    && entity instanceof Player player) {
                player.getCooldowns().addCooldown(itemstack.getItem(), 20 * 60 * 20);
            }

            cir.setReturnValue(itemstack);
        }
    }
}
