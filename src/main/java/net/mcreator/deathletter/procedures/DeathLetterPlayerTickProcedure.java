package net.mcreator.deathletter.procedures;

import net.minecraft.server.MinecraftServer;

public class DeathLetterPlayerTickProcedure {
	private static final int WAIT_BETWEEN_ROUNDS = 2400; // 2 minutes
	private static int idleTicks = 0;

	public static void onServerTick(MinecraftServer server) {
		if (StartLetterRouletteProcedure.isActive() || server.getPlayerList().getPlayers().isEmpty()) {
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
