package me.whereareiam.socialismus.testing.swapper;

import me.whereareiam.socialismus.testing.environment.ServerFiles;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * The documents of Swapper's working directory that its journeys write, and the chat they write in.
 */
final class SwapperFiles {
	static final String SWAPPERS = "modules/swapper/swappers/journey.yml";
	static final String CATALOGS = "modules/swapper/catalogs/journey.yml";

	private SwapperFiles() {
	}

	/**
	 * One global chat for every message, in a format the journeys read.
	 */
	static void globalChat(ServerFiles files) {
		files.chats(chat("global", 0, "", "[G] {playerName}: {message}"));
	}
}
