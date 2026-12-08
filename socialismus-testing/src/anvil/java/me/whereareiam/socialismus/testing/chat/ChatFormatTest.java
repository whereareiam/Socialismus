package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.chat.ChatFormat;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.*;

/**
 * How a chat message looks: the format a chat picks for its sender, and how the format is serialized.
 */
@Tag("chat")
class ChatFormatTest {
	private static final String NO_FORMAT = "No format fits this message";

	@Test
	@Socialismus(configure = StaffFormat.class)
	void messageTakesTheLastFormatWhoseConditionsTheSenderMeets(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("from the staff");
		bob.sees("[Staff] Alice: from the staff");

		bob.chat("from a player");
		alice.sees("[G] Bob: from a player");
	}

	@Test
	@Socialismus(configure = StaffOnlyFormat.class)
	void messageWhoseSenderMeetsNoFormatGetsTheNoFormatMessage(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("without a format");

		alice.sees(NO_FORMAT);
		bob.neverSees("without a format");
	}

	/**
	 * Global chat formats the messages of its staff, who hold the permission, differently.
	 */
	static final class StaffFormat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "[G] {playerName}: {message}").toBuilder()
					.formats(List.of(
							new ChatFormat(Content.of("[G] {playerName}: {message}"), Requirements.none()),
							new ChatFormat(Content.of("[Staff] {playerName}: {message}"), permission("socialismus.chat.staff"))
					))
					.build());
		}
	}

	/**
	 * Global chat has only a format for its staff, so a player without the permission meets none of its formats.
	 */
	static final class StaffOnlyFormat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "[Staff] {playerName}: {message}").toBuilder()
					.formats(List.of(new ChatFormat(Content.of("[Staff] {playerName}: {message}"), permission("socialismus.chat.staff"))))
					.build());
			files.texts(CHAT_TEXTS, Map.of("no-format-match", NO_FORMAT));
		}
	}
}
