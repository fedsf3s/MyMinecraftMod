package com.maniac.events;

import com.maniac.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class KillerAbilityManager {
    public static void use(ServerPlayer killer, int ability) {
        if (!"KILLER".equals(killer.getPersistentData().getString("ManiacRole"))) {
            killer.displayClientMessage(Component.literal("Способности доступны только маньяку."), true);
            return;
        }
        if (ability < 0 || ability > 3) return;
        long now = killer.level().getGameTime();
        String key = "ManiacAbilityCooldown" + ability;
        if (now < killer.getPersistentData().getLong(key)) {
            killer.displayClientMessage(Component.literal("Способность перезаряжается."), true);
            return;
        }

        boolean success = switch (ability) {
            case 0 -> placeTrap(killer);
            case 1 -> invisibility(killer);
            case 2 -> pullSurvivor(killer);
            case 3 -> placeFakeGenerator(killer);
            default -> false;
        };
        if (success) {
            int cooldown = ability == 1 ? 300 : (ability == 2 ? 180 : 240);
            killer.getPersistentData().putLong(key, now + cooldown);
        }
    }

    private static boolean placeTrap(ServerPlayer killer) {
        BlockPos target = killer.blockPosition().relative(killer.getDirection());
        if (!killer.level().isEmptyBlock(target)) target = target.above();
        if (!killer.level().isEmptyBlock(target)) {
            killer.displayClientMessage(Component.literal("Здесь нельзя поставить капкан."), true);
            return false;
        }
        killer.level().setBlock(target, ModBlocks.BEAR_TRAP.get().defaultBlockState(), 3);
        killer.displayClientMessage(Component.literal("Капкан установлен. (Z)"), true);
        return true;
    }

    private static boolean invisibility(ServerPlayer killer) {
        killer.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, false, false, true));
        killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 2, false, false, true));
        killer.displayClientMessage(Component.literal("Невидимость и ускорение! (X)"), true);
        return true;
    }

    private static boolean pullSurvivor(ServerPlayer killer) {
        Player target = killer.level().getEntitiesOfClass(Player.class, killer.getBoundingBox().inflate(6.0D),
                        p -> p != killer && !p.isSpectator()
                                && !"KILLER".equals(p.getPersistentData().getString("ManiacRole"))
                                && !"ELIMINATED".equals(p.getPersistentData().getString("ManiacRole")))
                .stream().min((a, b) -> Double.compare(a.distanceToSqr(killer), b.distanceToSqr(killer)))
                .orElse(null);
        if (target == null) {
            killer.displayClientMessage(Component.literal("Рядом нет выживших. (C)"), true);
            return false;
        }
        Vec3 pull = killer.position().subtract(target.position()).normalize();
        target.push(pull.x * 1.8D, 0.35D, pull.z * 1.8D);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 1));
        killer.displayClientMessage(Component.literal("Ты притянул игрока! (C)"), true);
        return true;
    }

    private static boolean placeFakeGenerator(ServerPlayer killer) {
        BlockPos target = killer.blockPosition().relative(killer.getDirection());
        if (!killer.level().isEmptyBlock(target)) target = target.above();
        if (!killer.level().isEmptyBlock(target)) {
            killer.displayClientMessage(Component.literal("Здесь нельзя поставить фальшивый генератор."), true);
            return false;
        }
        killer.level().setBlock(target, ModBlocks.FAKE_GENERATOR.get().defaultBlockState(), 3);
        killer.displayClientMessage(Component.literal("Фальшивый генератор установлен. (V)"), true);
        return true;
    }

    private KillerAbilityManager() {}
}
