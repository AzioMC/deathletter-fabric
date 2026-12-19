package net.mcreator.deathletter.procedures;

import java.util.concurrent.ThreadLocalRandom;

public class SelectLetterProcedure {
	private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private static char selectedLetter = 'A';
	private static boolean letterSelected = false;

	public static void execute() {
		selectedLetter = LETTERS.charAt(ThreadLocalRandom.current().nextInt(LETTERS.length()));
		letterSelected = true;
	}

	public static char getSelectedLetter() {
		return selectedLetter;
	}

	public static boolean isLetterSelected() {
		return letterSelected;
	}

	public static String getSelectedLetterString() {
		return String.valueOf(selectedLetter);
	}

	public static void reset() {
		letterSelected = false;
	}
}
