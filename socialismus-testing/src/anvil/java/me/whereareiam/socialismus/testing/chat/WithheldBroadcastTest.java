package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.ModuleFixture;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * Modules that cancel the broadcast of a message: {@link ModuleFixture#JOURNEY_WITHHOLDER}. With the default settings
 * the message is left to the server's own chat, which must not show it either.
 */
@Tag("chat")
class WithheldBroadcastTest {
	@Test
	@Socialismus(moduleFixtures = ModuleFixture.JOURNEY_WITHHOLDER, configure = GlobalChat.class)
	void aMessageAModuleWithholdsReachesNobody(ScenarioContext anvil) {
		withholds(anvil);
	}

	@Test
	@Socialismus(network = Network.VELOCITY, moduleFixtures = ModuleFixture.JOURNEY_WITHHOLDER, configure = GlobalChat.class)
	void aMessageAModuleWithholdsOnAProxyReachesNobody(ScenarioContext anvil) {
		withholds(anvil);
	}

	private static void withholds(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("hello");
		alice.sees("[G] Alice: hello");
		bob.sees("[G] Alice: hello");

		alice.chat("withhold this");
		bob.neverSees("withhold this");
		alice.neverSees("withhold this");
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
