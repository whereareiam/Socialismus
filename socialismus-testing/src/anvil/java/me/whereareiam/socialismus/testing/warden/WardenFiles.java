package me.whereareiam.socialismus.testing.warden;

import me.whereareiam.socialismus.testing.environment.ServerFiles;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * The chat the journeys of Warden write in, and the rules that watch it.
 */
final class WardenFiles implements Consumer<ServerFiles> {
	static final String LINKS = "WARDEN No links, Alice";
	static final String FIRST = "WARDEN Mind your words";
	static final String SECOND = "WARDEN That was the second time";
	static final String COMMAND = "Muted Alice for slurs";

	/**
	 * Global chat for every message, and three rules: {@code insults} takes {@code badword} out of every text,
	 * {@code links} refuses addresses and shows the staff, and {@code slurs} refuses {@code worseword}, from the second
	 * time on with a command of the console. The spam rules stay Warden's own.
	 */
	@Override
	public void accept(ServerFiles files) {
		files.chats(chat("global", 0, "", "[G] {playerName}: {message}"));
		files.put("modules/warden/dictionaries/insults.yml", Map.of("id", "insults", "disguised", true, "entries", List.of("badword")));
		files.put("modules/warden/dictionaries/slurs.yml", Map.of("id", "slurs", "entries", List.of("worseword")));
		files.put("modules/warden/rules/journey.yml", Map.of("rules", List.of(
				rule("insults", words("insults"), Map.of("outcome", "censor")),
				rule("links", "links", Map.of("notify", Map.of(
						"sender", "WARDEN No links, {player}",
						"staff", "STAFF {player} {rules} {place}: {message}"
				))),
				Map.of(
						"id", "slurs",
						"check", words("slurs"),
						"reaction", Map.of("notify", Map.of("sender", FIRST)),
						"escalation", List.of(Map.of(
								"offences", 2,
								"within", "1h",
								"reaction", Map.of("notify", Map.of("sender", SECOND), "commands", List.of("say Muted {player} for {rule}"))
						))
				)
		)));
	}

	private static Map<String, Object> rule(String id, Object check, Map<String, Object> reaction) {
		return Map.of("id", id, "check", check, "reaction", reaction);
	}

	private static Map<String, Object> words(String dictionary) {
		return Map.of("words", Map.of("in", List.of(dictionary)));
	}
}
