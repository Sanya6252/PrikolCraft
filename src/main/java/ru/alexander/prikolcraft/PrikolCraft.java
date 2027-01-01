package ru.alexander.prikolcraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.alexander.prikolcraft.command.PrikolCommands;
import ru.alexander.prikolcraft.item.JokeJarItem;
import ru.alexander.prikolcraft.item.FieldRationItem;

public final class PrikolCraft implements ModInitializer {
    public static final String MOD_ID = "prikolcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final JokeJarItem JOKE_JAR = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "joke_jar"),
            new JokeJarItem(new Item.Settings().maxCount(16))
    );

    public static final Item FIELD_RATION = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "field_ration"),
            new FieldRationItem(new Item.Settings().maxCount(16).food(
                    new FoodComponent.Builder()
                            .nutrition(8)
                            .saturationModifier(0.9F)
                            .build()
            ))
    );

    @Override
    public void onInitialize() {
        PrikolAnimations.initialize();
        CommandRegistrationCallback.EVENT.register(PrikolCommands::register);
        LOGGER.info("PrikolCraft загружен. Полезное + приколы!");
    }
}
