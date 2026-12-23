package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.player.api.text.model.Text;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Chat history: who is offered to clear a message from it.
 */
@Tag("chat")
class ChatHistoryTest {
	private static final String CLEAR = "[clear]";

	@Test
	@Socialismus(configure = OverworldClearers.class)
	void onlyThePlayersWhoMeetTheHistoryConditionsSeeTheClearButton(ScenarioContext anvil) {
		onlyTheOverworldSeesTheClearButton(anvil);
	}

	@Test
	@Socialismus(configure = {OverworldClearers.class, SentBySocialismus.class})
	void onlyThePlayersWhoMeetTheHistoryConditionsSeeTheClearButton_WhenSocialismusSendsTheMessage(ScenarioContext anvil) {
		onlyTheOverworldSeesTheClearButton(anvil);
	}

	private static void onlyTheOverworldSeesTheClearButton(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol").travelsTo("minecraft:the_nether");

		bob.chat("hello");

		Text seenByAlice = alice.seesFormatted(CLEAR + " [G] Bob: hello");
		String seenByCarol = carol.sees("[G] Bob: hello");
		assertTrue(
				seenByAlice.spans().stream().anyMatch(part -> part.style().click() != null),
				"Alice cannot click her clear button: " + seenByAlice.spans()
		);
		assertFalse(seenByCarol.contains(CLEAR), "Carol is in the nether but has a clear button: " + seenByCarol);
	}

	/**
	 * Global chat offers its messages for clearing to the players of the overworld.
	 */
	static final class OverworldClearers implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "{clear}[G] {playerName}: {message}"));
			files.put(CHAT_SETTINGS, Map.of("history", Map.of("requires", world(Platform.CURRENT.overworld()))));
			files.texts(CHAT_TEXTS, Map.of("clear-button", CLEAR + " "));
		}
	}

	/**
	 * Socialismus sends the messages itself instead of handing them back to the server's chat.
	 */
	static final class SentBySocialismus implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(SETTINGS, Map.of("vanilla", Map.of("sending", false)));
		}
	}
}
