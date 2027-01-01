package ru.alexander.prikolcraft.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import ru.alexander.prikolcraft.PrikolAnimations;
import ru.alexander.prikolcraft.PrikolCraft;
import ru.alexander.prikolcraft.PrikolSounds;

public final class PrikolCommands {
    private PrikolCommands() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                net.minecraft.command.CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("help")
                .executes(context -> showHelp(context.getSource())));

        dispatcher.register(CommandManager.literal("prikol")
                .executes(context -> showHelp(context.getSource()))
                .then(CommandManager.literal("help").executes(context -> showHelp(context.getSource())))
                .then(CommandManager.literal("bruh").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    player.sendMessage(Text.literal("§dБ Р У Х 💀"), false);
                    PrikolSounds.broadcast(player, SoundEvents.ENTITY_VILLAGER_NO,
                            SoundCategory.PLAYERS, 1.0F, 0.65F);
                    PrikolAnimations.startBruh(player);
                    return 1;
                }))
                .then(CommandManager.literal("animation").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    PrikolAnimations.startParty(player);
                    player.sendMessage(Text.literal("§dАнимационное шоу запущено на 5 секунд!"), false);
                    return 1;
                }))
                .then(CommandManager.literal("party").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    player.sendMessage(Text.literal("§aПОЗДРАВЛЯЕМ! Причина праздника не найдена."), false);
                    PrikolAnimations.startParty(player);
                    PrikolSounds.broadcast(player, SoundEvents.BLOCK_NOTE_BLOCK_BELL,
                            SoundCategory.PLAYERS, 1.0F, 1.35F);
                    return 1;
                }))
                .then(CommandManager.literal("duck").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ChickenEntity chicken = EntityType.CHICKEN.spawn(
                            player.getEntityWorld(), player.getBlockPos().east(), SpawnReason.COMMAND);
                    if (chicken == null) {
                        player.sendMessage(Text.literal("Утка не загрузилась. Перезапусти реальность."), false);
                        return 0;
                    }
                    chicken.setCustomName(Text.literal("УТКА.exe"));
                    chicken.setCustomNameVisible(true);
                    PrikolAnimations.startDuck(chicken);
                    PrikolSounds.broadcast(player, SoundEvents.ENTITY_CHICKEN_AMBIENT,
                            SoundCategory.PLAYERS, 1.0F, 0.65F);
                    player.sendMessage(Text.literal("§eУТКА.exe успешно установлена в мир."), false);
                    return 1;
                }))
                .then(CommandManager.literal("jar").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ItemStack stack = new ItemStack(PrikolCraft.JOKE_JAR, 1);
                    if (!player.getInventory().insertStack(stack)) {
                        player.dropItem(stack, false);
                    }
                    player.sendMessage(Text.literal("§6Банка приколов выдана. ПКМ — открыть."), false);
                    return 1;
                }))
                .then(CommandManager.literal("ration").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ItemStack stack = new ItemStack(PrikolCraft.FIELD_RATION, 4);
                    if (!player.getInventory().insertStack(stack)) {
                        player.dropItem(stack, false);
                    }
                    player.sendMessage(Text.literal("§aВыдано 4 полевых пайка: еда + короткая регенерация."), false);
                    return 1;
                }))
                .then(CommandManager.literal("heal").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    float missingHealth = player.getMaxHealth() - player.getHealth();
                    if (missingHealth <= 0.0F) {
                        player.sendMessage(Text.literal("§aЗдоровье уже полное. Медик свободен."), false);
                    } else {
                        player.heal(Math.min(6.0F, missingHealth));
                        player.sendMessage(Text.literal("§aВосстановлено до 3 сердец здоровья."), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("feed").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    player.getHungerManager().setFoodLevel(20);
                    player.getHungerManager().setSaturationLevel(8.0F);
                    player.sendMessage(Text.literal("§aГолод восстановлен. К холодильнику можно не идти."), false);
                    return 1;
                }))
                .then(CommandManager.literal("repair").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ItemStack held = player.getMainHandStack();
                    if (held.isEmpty() || !held.isDamageable()) {
                        player.sendMessage(Text.literal("§cВ основной руке нет предмета с прочностью."), false);
                        return 0;
                    }
                    if (held.getDamage() == 0) {
                        player.sendMessage(Text.literal("§aПредмет и так не повреждён."), false);
                    } else {
                        held.setDamage(0);
                        player.sendMessage(Text.literal("§aПредмет починен. Мастерская сегодня бесплатная."), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("vision").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 180, 0, false, false, true));
                    player.sendMessage(Text.literal("§bНочное зрение включено на 3 минуты."), false);
                    return 1;
                }))
                .then(CommandManager.literal("coords").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    player.sendMessage(Text.literal("§eКоординаты: §fX=" + player.getBlockX()
                            + " Y=" + player.getBlockY() + " Z=" + player.getBlockZ()), false);
                    player.sendMessage(Text.literal("§7Измерение: " + player.getEntityWorld().getRegistryKey().getValue()), false);
                    return 1;
                })));
    }

    private static int showHelp(ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("§6§lPrikolCraft — команды и приколы"), false);
        source.sendFeedback(() -> Text.literal("§dПРИКОЛЫ (их звуки слышат ВСЕ игроки на сервере):"), false);
        source.sendFeedback(() -> Text.literal("§f/prikol bruh §7— БРУХ, звук и дым."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol party §7— вращающиеся кольца, спирали и фейерверки."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol animation §7— отдельное 5-секундное анимационное шоу."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol duck §7— призывает УТКУ.exe и кряканье."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol jar §7— выдаёт банку случайных приколов."), false);
        source.sendFeedback(() -> Text.literal("§7ПКМ по банке запускает случайный эффект; звуки тоже глобальные."), false);
        source.sendFeedback(() -> Text.literal("§aПОЛЕЗНОЕ:"), false);
        source.sendFeedback(() -> Text.literal("§f/prikol heal §7— восстановить до 3 сердец."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol feed §7— заполнить голод."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol repair §7— починить предмет в основной руке."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol vision §7— ночное зрение на 3 минуты."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol coords §7— показать координаты."), false);
        source.sendFeedback(() -> Text.literal("§f/prikol ration §7— получить 4 полевых пайка."), false);
        source.sendFeedback(() -> Text.literal("§8Глобальный звук работает для всех измерений."), false);
        return 1;
    }
}
