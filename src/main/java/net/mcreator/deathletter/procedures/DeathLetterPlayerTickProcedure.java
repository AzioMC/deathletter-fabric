package net.mcreator.deathletter.procedures;

import net.minecraft.server.MinecraftServer;

public class DeathLetterPlayerTickProcedure {
	private static final int WAIT_BETWEEN_ROUNDS = 2400; // 2 minutes
	private static int idleTicks = 0;
	/** Automatic rounds every 2 minutes. Off by default; toggle with /deathletter auto on|off. */
	private static boolean autoStart = false;

	public static boolean isAutoStart() {
		return autoStart;
	}

	public static void setAutoStart(boolean value) {
		autoStart = value;
		idleTicks = 0;
	}

	public static void onServerTick(MinecraftServer server) {
		if (!autoStart || StartLetterRouletteProcedure.isActive() || server.getPlayerList().getPlayers().isEmpty()) {
			idleTicks = 0;
			return;
		}
		idleTicks++;
		if (idleTicks >= WAIT_BETWEEN_ROUNDS) {
			idleTicks = 0;
			StartLetterRouletteProcedure.execute(server);
		}
	}
}
