package net.mcreator.deathletter.procedures;

import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class StartLetterRouletteProcedure {
	private static final Random RANDOM = new Random();
	private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private static boolean active = false;
	private static int ticks = 0;
	private static int lastSpinTick = 0;
	private static char currentLetter = 'A';
	private static int phase = 0;
	/** 0 = random; otherwise the letter an admin chose with /deathletter start <letter> */
	private static char forcedLetter = 0;

	public static void execute(MinecraftServer server) {
		execute(server, (char) 0);
	}

	/** Starts a round; if 'chosenLetter' is A-Z the roulette lands on that letter instead of a random one. */
	public static void execute(MinecraftServer server, char chosenLetter) {
		if (active || server == null || server.getPlayerList().getPlayers().isEmpty()) {
			return;
		}
		forcedLetter = chosenLetter;
		active = true;
		phase = 0;
		ticks = 0;
		lastSpinTick = 0;
		currentLetter = randomLetter();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			showTitle(player, Component.literal(String.valueOf(currentLetter)).withStyle(ChatFormatting.WHITE),
					Component.literal("Spinning...").withStyle(ChatFormatting.WHITE));
		}
	}

	public static void onServerTick(MinecraftServer server) {
		if (!active) {
			return;
		}
		if (server.getPlayerList().getPlayers().isEmpty()) {
			active = false;
			phase = 3;
			return;
		}
		ticks++;
		if (phase == 0) {
			if (ticks - lastSpinTick >= 2 && ticks <= 60) {
				lastSpinTick = ticks;
				currentLetter = randomLetter();
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					showTitle(player, Component.literal(String.valueOf(currentLetter)).withStyle(ChatFormatting.WHITE),
							Component.literal("Spinning...").withStyle(ChatFormatting.WHITE));
					ServerLevel level = (ServerLevel) player.level();
					level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.MASTER, 0.5F, 1.0F);
				}
			}
			if (ticks >= 61) {
				if (forcedLetter != 0) {
					SelectLetterProcedure.set(forcedLetter);
				} else {
					SelectLetterProcedure.execute();
				}
				currentLetter = SelectLetterProcedure.getSelectedLetter();
				phase = 1;
				ticks = 0;
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					showTitle(player, Component.literal(String.valueOf(currentLetter)).withStyle(ChatFormatting.GREEN),
							Component.literal("Gone in 10s").withStyle(ChatFormatting.GOLD));
					ServerLevel level = (ServerLevel) player.level();
					level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.MASTER, 1.0F, 1.0F);
				}
			}
		} else if (phase == 1 && ticks >= 200) {
			phase = 2;
			ticks = 0;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				showTitle(player, Component.literal("Gone!").withStyle(ChatFormatting.WHITE), Component.empty());
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				CollapseTerrainProcedure.execute(player);
			}
		} else if (phase == 2 && ticks >= 40) {
			phase = 3;
			active = false;
		}
	}

	private static void showTitle(ServerPlayer player, Component title, Component subtitle) {
		player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 40, 0));
		player.connection.send(new ClientboundSetTitleTextPacket(title));
		player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
	}

	private static char randomLetter() {
		return LETTERS.charAt(RANDOM.nextInt(LETTERS.length()));
	}

	public static char getSelectedLetter() {
		return currentLetter;
	}

	public static boolean isActive() {
		return active;
	}

	public static int getPhase() {
		return phase;
	}
}
