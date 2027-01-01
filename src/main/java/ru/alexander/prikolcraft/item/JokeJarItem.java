package ru.alexander.prikolcraft.item;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.alexander.prikolcraft.PrikolAnimations;
import ru.alexander.prikolcraft.PrikolSounds;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;

public final class JokeJarItem extends Item {
    public JokeJarItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            if (user instanceof ServerPlayerEntity player) {
                PrikolAnimations.startJar(player);
            }
            int result = world.getRandom().nextInt(6);
            switch (result) {
                case 0 -> {
                    user.sendMessage(Text.literal("БРУХ. Ты открыл банку и получил... воздух."), false);
                    serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                            user.getX(), user.getY() + 1.0, user.getZ(), 28,
                            0.55, 0.55, 0.55, 0.08);
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.ENTITY_VILLAGER_NO,
                                SoundCategory.PLAYERS, 0.9F, 0.75F);
                    }
                }
                case 1 -> {
                    user.sendMessage(Text.literal("СИСТЕМА: найдено 0 причин паниковать. Паника запущена."), false);
                    serverWorld.spawnParticles(ParticleTypes.NOTE,
                            user.getX(), user.getY() + 1.1, user.getZ(), 22,
                            0.7, 0.6, 0.7, 0.15);
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.BLOCK_NOTE_BLOCK_BELL,
                                SoundCategory.PLAYERS, 1.0F, 1.7F);
                    }
                }
                case 2 -> {
                    user.sendMessage(Text.literal("В банке обнаружена УТКА.exe. Она уже здесь."), false);
                    ChickenEntity chicken = EntityType.CHICKEN.spawn(
                            serverWorld, user.getBlockPos().east(), SpawnReason.COMMAND);
                    if (chicken != null) {
                        chicken.setCustomName(Text.literal("УТКА.exe"));
                        chicken.setCustomNameVisible(true);
                    }
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.ENTITY_CHICKEN_AMBIENT,
                                SoundCategory.PLAYERS, 1.0F, 0.65F);
                    }
                }
                case 3 -> {
                    user.sendMessage(Text.literal("Поздравляем! Вы выиграли право нажать на банку ещё раз."), false);
                    serverWorld.spawnParticles(ParticleTypes.FIREWORK,
                            user.getX(), user.getY() + 1.0, user.getZ(), 35,
                            0.8, 0.8, 0.8, 0.08);
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                                SoundCategory.PLAYERS, 0.8F, 1.2F);
                    }
                }
                case 4 -> {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 45, 0));
                    user.sendMessage(Text.literal("Бонус! Скорость I на 45 секунд. Ноги работают на Wi-Fi 6."), false);
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                                SoundCategory.PLAYERS, 0.8F, 1.4F);
                    }
                    serverWorld.spawnParticles(ParticleTypes.CLOUD,
                            user.getX(), user.getY() + 0.2, user.getZ(), 18,
                            0.45, 0.2, 0.45, 0.02);
                }
                default -> {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 20 * 8, 0));
                    user.sendMessage(Text.literal("Повезло! Регенерация I на 8 секунд."), false);
                    if (user instanceof ServerPlayerEntity player) {
                        PrikolSounds.broadcast(player, SoundEvents.ENTITY_PLAYER_LEVELUP,
                                SoundCategory.PLAYERS, 0.65F, 1.5F);
                    }
                    serverWorld.spawnParticles(ParticleTypes.HEART,
                            user.getX(), user.getY() + 1.0, user.getZ(), 8,
                            0.45, 0.45, 0.45, 0.02);
                }
            }

            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }

        user.getItemCooldownManager().set(this, 12);
        return TypedActionResult.success(stack, world.isClient());
    }
}
