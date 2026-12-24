package dev.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

/** Client-side only particle cosmetics. Other players cannot see them. */
public class Effects {
    private static int ticks;
    private static boolean wasAttacking;

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused()) return;
        ticks++;
        boolean visible = !mc.options.getCameraType().isFirstPerson();

        if (Config.current.wings && visible && ticks % 3 == 0) wings(mc, p);

        if (Config.current.aura && visible) {
            for (int i = 0; i < 2; i++) {
                double a = ticks * 0.25 + i * Math.PI;
                mc.level.addParticle(dust(i * 0.5f, 0.8f),
                        p.getX() + Math.cos(a) * 0.8, p.getY() + (ticks % 40) / 20.0, p.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
            }
        }

        boolean attacking = mc.options.keyAttack.isDown();
        Entity target = mc.crosshairPickEntity;
        if (Config.current.hitParticles && attacking && !wasAttacking && target != null) {
            for (int i = 0; i < 15; i++) {
                mc.level.addParticle(ParticleTypes.CRIT, target.getRandomX(0.6), target.getRandomY(), target.getRandomZ(0.6),
                        (Math.random() - 0.5) * 0.5, Math.random() * 0.3, (Math.random() - 0.5) * 0.5);
            }
        }
        wasAttacking = attacking;
    }

    private static DustParticleOptions dust(float offset, float size) {
        return new DustParticleOptions(Config.rgb(offset) & 0xFFFFFF, size);
    }

    private static void wings(Minecraft mc, LocalPlayer p) {
        double yaw = Math.toRadians(p.yBodyRot);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -fz, rz = fx;
        double flap = 0.25 + Math.sin(ticks * 0.2) * 0.2;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 8; i++) {
                double spread = i * 0.13;
                double back = 0.3 + spread * flap;
                double x = p.getX() + rx * spread * side - fx * back;
                double z = p.getZ() + rz * spread * side - fz * back;
                double top = p.getY() + 1.3 + Math.sin(i / 8.0 * Math.PI * 0.75) * 0.6;
                for (int j = 0; j < 3; j++) {
                    mc.level.addParticle(dust(i / 16f, 0.5f), x, top - j * 0.18, z, 0, 0, 0);
                }
            }
        }
    }
}
