package ru.tuuxx.maniac;

import com.mojang.brigadier.arguments.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.server.command.CommandManager.literal;

public class ManiacMod implements ModInitializer {
    public static final String MOD_ID = "maniac";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static Item registerItem(String name, Item item) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, key, item);
    }

    public static final Item FLASHLIGHT = registerItem("flashlight",
        new ManiacUseItem(new Item.Settings().maxCount(1), ManiacUseItem.Effect.FLASHLIGHT));
    public static final Item CROWBAR = registerItem("crowbar",
        new Item(new Item.Settings().maxCount(1).maxDamage(180)));
    public static final Item MEDKIT = registerItem("medkit",
        new ManiacUseItem(new Item.Settings().maxCount(4), ManiacUseItem.Effect.MEDKIT));
    public static final Item BANDAGE = registerItem("bandage",
        new ManiacUseItem(new Item.Settings().maxCount(8), ManiacUseItem.Effect.BANDAGE));
    public static final Item FUEL_CAN = registerItem("fuel_can",
        new Item(new Item.Settings().maxCount(1)));
    public static final Item GENERATOR_PART = registerItem("generator_part",
        new Item(new Item.Settings().maxCount(16)));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(FLASHLIGHT);
            entries.add(CROWBAR);
            entries.add(MEDKIT);
            entries.add(BANDAGE);
            entries.add(FUEL_CAN);
            entries.add(GENERATOR_PART);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("maniac")
                .then(literal("kit").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    give(player, FLASHLIGHT);
                    give(player, CROWBAR);
                    give(player, MEDKIT);
                    give(player, BANDAGE);
                    give(player, FUEL_CAN);
                    give(player, GENERATOR_PART);
                    context.getSource().sendFeedback(() -> Text.literal("§a[MANIAC] Набор выжившего выдан."), false);
                    return 1;
                }))
                .then(literal("help").executes(context -> {
                    context.getSource().sendFeedback(() -> Text.literal("§cMANIAC §7Команды: /maniac kit — выдать предметы выжившего; /maniac help — помощь."), false);
                    return 1;
                }))
            )
        );
        LOGGER.info("Maniac initialized: survivor items and commands registered");
    }

    private static void give(ServerPlayerEntity player, Item item) {
        ItemStack stack = new ItemStack(item);
        if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
    }
}
