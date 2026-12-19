package net.mcreator.deathletter;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.mcreator.deathletter.procedures.CollapseTerrainProcedure;
import net.mcreator.deathletter.procedures.DeathLetterCommandsProcedure;
import net.mcreator.deathletter.procedures.DeathLetterPlayerTickProcedure;
import net.mcreator.deathletter.procedures.StartLetterRouletteProcedure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric port of DeathLetter by KooBrs (CC BY 4.0), originally made with MCreator for NeoForge.
 */
public class DeathletterMod implements ModInitializer {
	public static final String MODID = "deathletter";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				DeathLetterCommandsProcedure.register(dispatcher));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			StartLetterRouletteProcedure.onServerTick(server);
			CollapseTerrainProcedure.onServerTick(server);
			DeathLetterPlayerTickProcedure.onServerTick(server);
		});
	}
}
