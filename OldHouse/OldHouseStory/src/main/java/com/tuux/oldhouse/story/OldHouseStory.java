package com.tuux.oldhouse.story;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Core story engine for the Old House adventure map. */
@Mod(OldHouseStory.MOD_ID)
public final class OldHouseStory {
    public static final String MOD_ID = "oldhousestory";

    public OldHouseStory(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("oldhouse")
            .then(Commands.literal("status")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(
                        () -> Component.literal("§6Старый дом §7— движок истории загружен. Глава: пролог."),
                        false
                    );
                    return Command.SINGLE_SUCCESS;
                })
            )
        );
    }
}
