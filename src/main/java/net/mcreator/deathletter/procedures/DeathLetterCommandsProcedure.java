package net.mcreator.deathletter.procedures;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class DeathLetterCommandsProcedure {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("deathletter")
						.then(Commands.literal("start")
								.requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
								.executes(context -> {
									CommandSourceStack source = context.getSource();
									MinecraftServer server = source.getServer();
									if (StartLetterRouletteProcedure.isActive()) {
										source.sendFailure(Component.literal("A DeathLetter round is already running!"));
										return 0;
									}
									if (server.getPlayerList().getPlayers().isEmpty()) {
										source.sendFailure(Component.literal("No players are online!"));
										return 0;
									}
									StartLetterRouletteProcedure.execute(server);
									if (StartLetterRouletteProcedure.isActive()) {
										source.sendSuccess(() -> Component.literal("DeathLetter round started!"), true);
										return 1;
									}
									source.sendFailure(Component.literal("Unable to start the DeathLetter round."));
									return 0;
								})));
	}
}
