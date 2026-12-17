package com.maniac.events;

import com.maniac.registry.ModBlocks;
import com.maniac.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class KillerAbilityManager {
    private static final long COOLDOWN_TICKS = 35L * 20L;

    public static void use(ServerPlayer killer, int ability) {
        if (!"KILLER".equals(killer.getPersistentData().getString("ManiacRole"))) {
            killer.displayClientMessage(Component.literal("Способности доступны только маньяку."), true);
            return;
        }
        if (ability < 0 || ability > 4) return;
        long now = killer.level().getGameTime();
        String key = "ManiacAbilityCooldown" + ability;
        long readyAt = killer.getPersistentData().getLong(key);
        if (now < readyAt) {
            long seconds = (readyAt - now + 19L) / 20L;
            killer.displayClientMessage(Component.literal("Перезарядка: " + seconds + " сек."), true);
            return;
        }

        boolean success = switch (ability) {
            case 0 -> invisibility(killer);
            case 1 -> revealAndScare(killer);
            case 2 -> placeTrap(killer);
            case 3 -> pullSurvivor(killer);
            case 4 -> placeFakeGenerator(killer);
            default -> false;
        };
        if (success) {
            killer.getPersistentData().putLong(key, now + COOLDOWN_TICKS);
            killer.displayClientMessage(Component.literal("Способность использована. Перезарядка 35 сек."), true);
        }
    }


    private static boolean revealAndScare(ServerPlayer killer) {
        int count = 0;
        for (Player target : killer.level().getEntitiesOfClass(Player.class, killer.getBoundingBox().inflate(64.0D),
                p -> p != killer && !p.isSpectator()
                        && "SURVIVOR".equals(p.getPersistentData().getString("ManiacRole")))) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, true, true));
            target.displayClientMessage(Component.literal("§c§lМАНЬЯК ВИДИТ ТЕБЯ!"), true);
            target.level().playSound(null, target.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0F, 0.65F);
            if (target instanceof ServerPlayer survivor) ModNetwork.sendScare(survivor);
            count++;
        }
        killer.displayClientMessage(Component.literal(count == 0 ? "Выживших поблизости нет." : "Все выжившие подсвечены!"), true);
        return count > 0;
    }

    private static boolean placeTrap(ServerPlayer killer) {
        BlockPos target = killer.blockPosition().relative(killer.getDirection());
        if (!killer.level().isEmptyBlock(target)) target = target.above();
        if (!killer.level().isEmptyBlock(target)) {
            killer.displayClientMessage(Component.literal("Здесь нельзя поставить капкан."), true);
            return false;
        }
        killer.level().setBlock(target, ModBlocks.BEAR_TRAP.get().defaultBlockState(), 3);
        return true;
    }

    private static boolean invisibility(ServerPlayer killer) {
        killer.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, false, false, true));
        killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 2, false, false, true));
        return true;
    }

    private static boolean pullSurvivor(ServerPlayer killer) {
        Player target = killer.level().getEntitiesOfClass(Player.class, killer.getBoundingBox().inflate(8.0D),
                        p -> p != killer && !p.isSpectator()
                                && "SURVIVOR".equals(p.getPersistentData().getString("ManiacRole")))
                .stream().min((a, b) -> Double.compare(a.distanceToSqr(killer), b.distanceToSqr(killer)))
                .orElse(null);
        if (target == null) {
            killer.displayClientMessage(Component.literal("Рядом нет выживших."), true);
            return false;
        }
        Vec3 pull = killer.position().subtract(target.position()).normalize();
        target.push(pull.x * 2.5D, 0.55D, pull.z * 2.5D);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 1));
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
        return true;
    }

    private KillerAbilityManager() {}
}
