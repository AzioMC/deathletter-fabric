package net.mcreator.deathletter.procedures;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class DeathLetterCommandsProcedure {
	private static final List<String> LETTERS = new ArrayList<>();

	static {
		for (char c = 'A'; c <= 'Z'; c++) {
			LETTERS.add(String.valueOf(c));
		}
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("deathletter")
						.then(Commands.literal("start")
								.requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
								// /deathletter start  -> random letter
								.executes(context -> start(context.getSource(), (char) 0))
								// /deathletter start <letter>  -> the letter you choose
								.then(Commands.argument("letter", StringArgumentType.word())
										.suggests((context, builder) -> SharedSuggestionProvider.suggest(LETTERS, builder))
										.executes(context -> {
											String text = StringArgumentType.getString(context, "letter");
											if (text.length() != 1 || !Character.isLetter(text.charAt(0))
													|| Character.toUpperCase(text.charAt(0)) < 'A' || Character.toUpperCase(text.charAt(0)) > 'Z') {
												context.getSource().sendFailure(Component.literal("Please give a single letter from A to Z."));
												return 0;
											}
											return start(context.getSource(), Character.toUpperCase(text.charAt(0)));
										})))
						// /deathletter auto on|off -> turn the automatic rounds (every 2 minutes) on or off
						.then(Commands.literal("auto")
								.requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
								.then(Commands.literal("on").executes(context -> {
									DeathLetterPlayerTickProcedure.setAutoStart(true);
									context.getSource().sendSuccess(() -> Component.literal("Automatic DeathLetter rounds are ON (every 2 minutes)."), true);
									return 1;
								}))
								.then(Commands.literal("off").executes(context -> {
									DeathLetterPlayerTickProcedure.setAutoStart(false);
									context.getSource().sendSuccess(() -> Component.literal("Automatic DeathLetter rounds are OFF."), true);
									return 1;
								}))));
	}

	private static int start(CommandSourceStack source, char letter) {
		MinecraftServer server = source.getServer();
		if (StartLetterRouletteProcedure.isActive()) {
			source.sendFailure(Component.literal("A DeathLetter round is already running!"));
			return 0;
		}
		if (server.getPlayerList().getPlayers().isEmpty()) {
			source.sendFailure(Component.literal("No players are online!"));
			return 0;
		}
		StartLetterRouletteProcedure.execute(server, letter);
		if (StartLetterRouletteProcedure.isActive()) {
			String message = letter == 0
					? "DeathLetter round started!"
					: "DeathLetter round started with the letter " + letter + "!";
			source.sendSuccess(() -> Component.literal(message), true);
			return 1;
		}
		source.sendFailure(Component.literal("Unable to start the DeathLetter round."));
		return 0;
	}
}
