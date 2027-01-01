package ru.alexander.prikolcraft;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Small server-side particle animations used by PrikolCraft's jokes.
 * Each animation is ticked for a few seconds, rather than spawning one static burst.
 */
public final class PrikolAnimations {
    private static final List<Animation> ACTIVE = new ArrayList<>();

    private PrikolAnimations() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Animation> iterator = ACTIVE.iterator();
            while (iterator.hasNext()) {
                Animation animation = iterator.next();
                if (!animation.tick()) {
                    iterator.remove();
                }
            }
        });
    }

    public static void startParty(ServerPlayerEntity player) {
        ACTIVE.add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.35, player.getZ(), null, Style.PARTY, 100));
    }

    public static void startBruh(ServerPlayerEntity player) {
        ACTIVE.add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.65, player.getZ(), null, Style.BRUH, 38));
    }

    public static void startDuck(Entity duck) {
        ACTIVE.add(new Animation((ServerWorld) duck.getEntityWorld(), duck.getX(),
                duck.getY() + 0.7, duck.getZ(), duck, Style.DUCK, 100));
    }

    public static void startJar(ServerPlayerEntity player) {
        ACTIVE.add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.7, player.getZ(), null, Style.JAR, 55));
    }

    private enum Style {
        PARTY, BRUH, DUCK, JAR
    }

    private static final class Animation {
        private final ServerWorld world;
        private final double startX;
        private final double startY;
        private final double startZ;
        private final Entity target;
        private final Style style;
        private final int duration;
        private int age;

        private Animation(ServerWorld world, double x, double y, double z,
                          Entity target, Style style, int duration) {
            this.world = world;
            this.startX = x;
            this.startY = y;
            this.startZ = z;
            this.target = target;
            this.style = style;
            this.duration = duration;
        }

        /** @return true while the animation should continue. */
        private boolean tick() {
            if (age++ >= duration || (target != null && target.isRemoved())) {
                return false;
            }

            double x = target == null ? startX : target.getX();
            double y = target == null ? startY : target.getY() + 0.7;
            double z = target == null ? startZ : target.getZ();

            switch (style) {
                case PARTY -> party(x, y, z);
                case BRUH -> bruh(x, y, z);
                case DUCK -> duck(x, y, z);
                case JAR -> jar(x, y, z);
            }
            return true;
        }

        private void party(double x, double y, double z) {
            double progress = age / (double) duration;
            double radius = 0.65 + progress * 1.55;
            double rotation = age * 0.19;

            for (int i = 0; i < 10; i++) {
                double angle = rotation + Math.PI * 2.0 * i / 10.0;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                double py = y + 0.45 + Math.sin(angle * 2.0 + age * 0.12) * 0.42;
                world.spawnParticles((i % 2 == 0) ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.NOTE,
                        px, py, pz, 1, 0.015, 0.015, 0.015, 0.0);
            }

            if (age % 12 == 0) {
                world.spawnParticles(ParticleTypes.FIREWORK, x, y + 1.0, z,
                        10, 0.7, 0.45, 0.7, 0.06);
            }
        }

        private void bruh(double x, double y, double z) {
            double radius = 0.12 + age * 0.095;
            double rotation = age * 0.28;

            for (int i = 0; i < 14; i++) {
                double angle = rotation + Math.PI * 2.0 * i / 14.0;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                world.spawnParticles(ParticleTypes.SMOKE,
                        px, y + 0.08 + age * 0.018, pz, 1,
                        0.025, 0.035, 0.025, 0.005);
            }
            if (age % 7 == 0) {
                world.spawnParticles(ParticleTypes.POOF, x, y + 0.55, z,
                        5, 0.35, 0.25, 0.35, 0.015);
            }
        }

        private void duck(double x, double y, double z) {
            double rotation = age * 0.22;
            for (int i = 0; i < 6; i++) {
                double angle = rotation + Math.PI * 2.0 * i / 6.0;
                double radius = 0.72 + Math.sin(age * 0.16 + i) * 0.13;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                double py = y + 0.25 + Math.sin(angle + age * 0.10) * 0.28;
                world.spawnParticles((i % 2 == 0) ? ParticleTypes.NOTE : ParticleTypes.ENCHANT,
                        px, py, pz, 1, 0.01, 0.01, 0.01, 0.0);
            }
            if (age % 20 == 0) {
                world.spawnParticles(ParticleTypes.HEART, x, y + 0.5, z,
                        2, 0.25, 0.25, 0.25, 0.01);
            }
        }

        private void jar(double x, double y, double z) {
            double rotation = age * 0.31;
            double radius = 0.3 + age * 0.018;
            for (int i = 0; i < 7; i++) {
                double angle = rotation + Math.PI * 2.0 * i / 7.0;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                double py = y + (age * 0.035) % 1.35;
                world.spawnParticles((i % 2 == 0) ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON,
                        px, py, pz, 1, 0.01, 0.01, 0.01, 0.0);
            }
            if (age % 15 == 0) {
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.5, z,
                        8, 0.3, 0.35, 0.3, 0.015);
            }
        }
    }
}
