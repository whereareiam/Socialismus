package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Moderation plugins, which edit, cancel and limit messages in the server's own chat event: {@link Plugin#MODERATOR}.
 */
@Tag("chat")
@Tag("compatibility")
@Platforms({Platform.PAPER, Platform.SPIGOT})
class ModerationTest {
	@Test
	@Socialismus(plugins = Plugin.MODERATOR, configure = GlobalChat.class)
	void whatAModerationPluginDecidesHolds(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol");

		// The history is only cleared from five messages on.
		for (String message : new String[]{"first", "second"}) {
			alice.chat(message);
			bob.sees("[G] Alice: " + message);
		}

		alice.chat("a rude word");
		bob.sees("[G] Alice: a *** word");
		carol.sees("[G] Alice: a *** word");

		alice.chat("secret plan");
		bob.sees("[G] Alice: secret plan");
		carol.neverSees("secret plan");

		alice.chat("forbidden words");
		bob.neverSees("forbidden words");

		alice.chat("spam");
		bob.sees("[G] Alice: spam");

		// Clearing shows everyone what is left of the history.
		alice.command("socialismus clear 1");
		bob.sees("[G] Alice: a *** word");
		bob.sees("[G] Alice: secret plan");
		carol.sees("[G] Alice: spam");
		assertFalse(carol.chatLines().contains("secret"), "The history showed Carol a message kept from her");
		assertFalse(bob.chatLines().contains("forbidden"), "The cancelled message came back from the history");
		assertFalse(bob.chatLines().contains("rude"), "The edited message came back as it was written");
	}

	/**
	 * One chat everybody writes in.
	 */
	static final class GlobalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "<gray>[G] {playerName}: <white>{message}"));
		}
	}
}
