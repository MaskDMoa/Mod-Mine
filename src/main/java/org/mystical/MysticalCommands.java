package org.mystical;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class MysticalCommands {

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("mystical")
                .then(Commands.literal("resetcooldowns")
                        .requires(source -> source.hasPermission(2)) // Operator permission
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            
                            // Reset cooldowns for all mod items
                            player.getCooldowns().removeCooldown(Mystical.CELLPHONE.get());
                            player.getCooldowns().removeCooldown(Mystical.STEAMPUNK_CLOCK.get());
                            player.getCooldowns().removeCooldown(Mystical.ODISSEU.get());
                            
                            context.getSource().sendSuccess(() -> Component.translatable("chat.mystical.cooldowns_reset"), true);
                            return 1;
                        })
                )
        );
    }
}
