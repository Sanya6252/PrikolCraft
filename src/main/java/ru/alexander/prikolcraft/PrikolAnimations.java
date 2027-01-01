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
 * Multi-phase server particle animations. Effects are built from moving rings,
 * helices and timed bursts, not a one-shot cloud of particles.
 */
public final class PrikolAnimations {
    private static final List<Animation> ACTIVE = new ArrayList<>();
    private static final int MAX_ACTIVE_ANIMATIONS = 24;

    private PrikolAnimations() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Animation> iterator = ACTIVE.iterator();
            while (iterator.hasNext()) {
                if (!iterator.next().tick()) {
                    iterator.remove();
                }
            }
        });
    }

    private static void add(Animation animation) {
        // A small server-side safety cap prevents command spam from flooding particles.
        if (ACTIVE.size() < MAX_ACTIVE_ANIMATIONS) {
            ACTIVE.add(animation);
        }
    }

    public static void startParty(ServerPlayerEntity player) {
        add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.15, player.getZ(), null, Style.PARTY, 160));
    }

    public static void startBruh(ServerPlayerEntity player) {
        add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.15, player.getZ(), null, Style.BRUH, 76));
    }

    public static void startDuck(Entity duck) {
        add(new Animation((ServerWorld) duck.getEntityWorld(), duck.getX(),
                duck.getY() + 0.25, duck.getZ(), duck, Style.DUCK, 180));
    }

    public static void startJar(ServerPlayerEntity player) {
        add(new Animation(player.getEntityWorld(), player.getX(),
                player.getY() + 0.15, player.getZ(), null, Style.JAR, 90));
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

        private boolean tick() {
            if (age++ >= duration || (target != null && target.isRemoved())) {
                return false;
            }

            double x = target == null ? startX : target.getX();
            double y = target == null ? startY : target.getY();
            double z = target == null ? startZ : target.getZ();

            switch (style) {
                case PARTY -> party(x, y, z);
                case BRUH -> bruh(x, y, z);
                case DUCK -> duck(x, y, z);
                case JAR -> jar(x, y, z);
            }
            return true;
        }

        /** 8-second double helix, three moving rings and timed firework crowns. */
        private void party(double x, double y, double z) {
            double progress = age / (double) duration;
            double pulse = 0.5 + 0.5 * Math.sin(age * 0.12);
            double radius = 0.9 + 1.25 * Math.sin(progress * Math.PI);
            double rotation = age * 0.115;

            // Three independently rotating horizontal rings.
            for (int ring = 0; ring < 3; ring++) {
                double ringY = y + 0.65 + ring * 0.72;
                double ringRadius = radius * (ring == 1 ? 0.72 : 1.0);
                double ringRotation = rotation * (ring == 1 ? -1.35 : 1.0) + ring * 0.8;
                for (int i = 0; i < 12; i++) {
                    double angle = ringRotation + Math.PI * 2.0 * i / 12.0;
                    double px = x + Math.cos(angle) * ringRadius;
                    double pz = z + Math.sin(angle) * ringRadius;
                    double py = ringY + Math.sin(angle * 2.0 + age * 0.08) * 0.12;
                    spawn((i + ring) % 3 == 0 ? ParticleTypes.NOTE : ParticleTypes.HAPPY_VILLAGER,
                            px, py, pz);
                }
            }

            // Two crossing helices climb around the player.
            for (int strand = 0; strand < 2; strand++) {
                double angle = age * 0.18 + strand * Math.PI;
                double helixRadius = 0.95 + pulse * 0.25;
                double px = x + Math.cos(angle) * helixRadius;
                double pz = z + Math.sin(angle) * helixRadius;
                double py = y + 0.15 + (age % 42) * 0.055;
                spawn(strand == 0 ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON, px, py, pz);
            }

            // A new crown of fireworks appears every 2 seconds.
            if (age % 40 == 0) {
                world.spawnParticles(ParticleTypes.FIREWORK, x, y + 2.0, z,
                        22, 0.85, 0.35, 0.85, 0.08);
                world.spawnParticles(ParticleTypes.POOF, x, y + 2.0, z,
                        8, 0.22, 0.12, 0.22, 0.04);
            }

            // Finish with a bright outward burst.
            if (age > duration - 18 && age % 3 == 0) {
                world.spawnParticles(ParticleTypes.FIREWORK, x, y + 1.0, z,
                        18, 1.3, 0.9, 1.3, 0.12);
            }
        }

        /** Expanding triple shockwave with a rising smoke column. */
        private void bruh(double x, double y, double z) {
            double progress = age / (double) duration;
            double radius = 0.2 + progress * 2.6;
            double rotation = age * 0.22;

            for (int ring = 0; ring < 3; ring++) {
                double ringRadius = radius * (1.0 - ring * 0.22);
                double ringY = y + 0.18 + ring * 0.32;
                for (int i = 0; i < 16; i++) {
                    double angle = rotation + Math.PI * 2.0 * i / 16.0 + ring * 0.3;
                    double px = x + Math.cos(angle) * ringRadius;
                    double pz = z + Math.sin(angle) * ringRadius;
                    spawn(ring == 2 ? ParticleTypes.POOF : ParticleTypes.SMOKE, px, ringY, pz);
                }
            }

            if (age % 4 == 0) {
                world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x, y + 0.45 + progress * 1.2, z, 2,
                        0.08, 0.04, 0.08, 0.015);
            }
            if (age == 8 || age == 38 || age == 68) {
                world.spawnParticles(ParticleTypes.POOF, x, y + 0.8, z,
                        10, 0.25, 0.18, 0.25, 0.06);
                world.spawnParticles(ParticleTypes.POOF, x, y + 0.5, z,
                        18, 0.45, 0.35, 0.45, 0.08);
            }
        }

        /** Duck gets two tilted orbital hoops, a halo and a little heart trail. */
        private void duck(double x, double y, double z) {
            double rotation = age * 0.105;
            double bob = Math.sin(age * 0.16) * 0.12;
            double centerY = y + 0.85 + bob;

            for (int i = 0; i < 12; i++) {
                double angle = rotation + Math.PI * 2.0 * i / 12.0;
                double px = x + Math.cos(angle) * 0.92;
                double pz = z + Math.sin(angle) * 0.92;
                spawn(i % 3 == 0 ? ParticleTypes.NOTE : ParticleTypes.ENCHANT,
                        px, centerY + Math.sin(angle) * 0.27, pz);

                double tilted = -rotation * 1.4 + Math.PI * 2.0 * i / 12.0;
                double hx = x + Math.cos(tilted) * 0.72;
                double hy = centerY + Math.cos(tilted) * 0.72;
                double hz = z + Math.sin(tilted) * 0.72;
                spawn(ParticleTypes.END_ROD, hx, hy, hz);
            }

            // A floating halo above the duck.
            for (int i = 0; i < 8; i++) {
                double angle = -rotation * 0.75 + Math.PI * 2.0 * i / 8.0;
                spawn(ParticleTypes.WAX_ON,
                        x + Math.cos(angle) * 0.48,
                        centerY + 1.0,
                        z + Math.sin(angle) * 0.48);
            }

            if (age % 18 == 0) {
                world.spawnParticles(ParticleTypes.HEART, x, centerY + 0.35, z,
                        3, 0.26, 0.22, 0.26, 0.02);
                world.spawnParticles(ParticleTypes.NOTE, x, centerY + 0.7, z,
                        4, 0.35, 0.25, 0.35, 0.04);
            }
        }

        /** Three coloured-looking particle strands rise and spiral out of the jar. */
        private void jar(double x, double y, double z) {
            double progress = age / (double) duration;
            double rotation = age * 0.24;
            double height = 0.35 + progress * 2.15;
            double radius = 0.2 + progress * 0.95;

            for (int strand = 0; strand < 3; strand++) {
                double angle = rotation + strand * Math.PI * 2.0 / 3.0;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                double py = y + (age % 30) * (height / 30.0);
                spawn(strand == 0 ? ParticleTypes.END_ROD
                                : strand == 1 ? ParticleTypes.WAX_ON : ParticleTypes.ENCHANT,
                        px, py, pz);
            }

            // A rotating base ring makes the reveal look like a little magic portal.
            for (int i = 0; i < 10; i++) {
                double angle = -rotation * 1.6 + Math.PI * 2.0 * i / 10.0;
                spawn(ParticleTypes.HAPPY_VILLAGER,
                        x + Math.cos(angle) * (0.45 + progress * 0.4),
                        y + 0.12,
                        z + Math.sin(angle) * (0.45 + progress * 0.4));
            }

            if (age % 18 == 0) {
                world.spawnParticles(ParticleTypes.FIREWORK, x, y + 1.2, z,
                        12, 0.45, 0.6, 0.45, 0.07);
            }
            if (age == duration - 1) {
                world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1.0, z,
                        28, 0.5, 0.7, 0.5, 0.12);
            }
        }

        private void spawn(net.minecraft.particle.ParticleEffect particle,
                           double x, double y, double z) {
            world.spawnParticles(particle, x, y, z, 1, 0.005, 0.005, 0.005, 0.0);
        }
    }
}
