package me.whereareiam.socialismus.testing.chatter;

import me.whereareiam.socialismus.testing.environment.ServerFiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * The chat the journeys of Chatter ask in, and the answers they get.
 */
final class ChatterFiles implements Consumer<ServerFiles> {
	static final String ANSWERS = "modules/chatter/answers/journey.yml";
	static final String CLAIM_ANSWER = "HELPER Use a golden shovel";
	static final String ADDRESS_ANSWER = "HELPER play.example.com";
	static final String KIT_ANSWER = "HELPER Have fun, Alice";
	static final String KIT_COMMAND = "Kit for Alice";
	static final String SECRET_ANSWER = "HELPER It is a secret";

	/**
	 * Global chat for every message, and four answers: {@code claim land} to its asker, {@code server address} to the
	 * chat once a minute for all, {@code starter kit} with a command of the console, and {@code secret} to a question
	 * the others never see.
	 */
	@Override
	public void accept(ServerFiles files) {
		files.chats(chat("global", 0, "", "[G] {playerName}: {message}"));
		files.put(ANSWERS, Map.of("answers", List.of(
				answer("claim", "how claim*|protect* land", Map.of("display", says(CLAIM_ANSWER))),
				answer("kit", "starter kit", Map.of("display", says("HELPER Have fun, {player}"), "commands", List.of("say Kit for {player}"))),
				answer("secret", "secret", Map.of("question", "HIDE", "display", says(SECRET_ANSWER))),
				Map.of(
						"id", "address",
						"audience", "CHAT",
						"requires", List.of(
								Map.of("content", Map.of("words", "server ip|address")),
								Map.of("cooldown", Map.of("duration", "1m", "shared", true))
						),
						"display", says(ADDRESS_ANSWER)
				)
		)));
	}

	private static Map<String, Object> answer(String id, String words, Map<String, Object> fields) {
		Map<String, Object> answer = new HashMap<>(fields);
		answer.put("id", id);
		answer.put("requires", List.of(Map.of("content", Map.of("words", words))));

		return answer;
	}

	private static Map<String, String> says(String text) {
		return Map.of("chat", text);
	}
}
