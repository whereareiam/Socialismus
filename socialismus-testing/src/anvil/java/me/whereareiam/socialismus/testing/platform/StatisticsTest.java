package me.whereareiam.socialismus.testing.platform;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ModuleFixture;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.StatisticsReceiver;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Socialismus describes how it is used and reports its own errors, and nothing of what players write or third-party
 * modules do leaves the server.
 */
@Tag("platform")
@Tag("compatibility")
class StatisticsTest {
	@Test
	@Socialismus(statistics = true, modules = Module.CHIRPER, moduleFixtures = ModuleFixture.JOURNEY_FAULTY, configure = SecretChat.class)
	void aServerSendsItsUsageAndItsOwnErrors(ScenarioContext anvil) {
		describesItself(anvil, Platform.CURRENT.jar());
	}

	@Test
	@Socialismus(network = Network.VELOCITY, statistics = true, modules = Module.CHIRPER,
			moduleFixtures = ModuleFixture.JOURNEY_FAULTY, configure = SecretChat.class)
	void aProxySendsItsUsageAndItsOwnErrors(ScenarioContext anvil) {
		describesItself(anvil, "VELOCITY");
	}

	private static void describesItself(ScenarioContext anvil, String jar) {
		Player alice = Player.joins(anvil, "Alice");
		alice.chat("hello");
		alice.sees("[S] Alice: hello");
		alice.chat("fail with my password");
		alice.sees("[S] Alice: fail with my password");

		String metrics = StatisticsReceiver.metrics(anvil);
		assertTrue(metrics.contains("\"plugin_type\":\"" + jar + "\""), metrics);
		assertTrue(metrics.contains("\"chat_count\":\"1\""), metrics);
		assertTrue(metrics.contains("\"messages_sent\":2"), metrics);
		assertTrue(metrics.contains("Chirper") && metrics.contains("custom"), metrics);

		String errors = StatisticsReceiver.errors(anvil);
		assertTrue(errors.contains("Failed to call event %s for listener %s"), errors);
		assertTrue(errors.contains("java.lang.NullPointerException"), errors);
		assertFalse(errors.contains("IllegalStateException"), "The error of a third-party module was reported: " + errors);

		for (String secret : new String[]{"Alice", "password", "secret-chat", "JourneyFaulty failed"})
			assertFalse((metrics + errors).contains(secret), secret + " left the server: " + metrics + errors);
		assertFalse(metrics.contains("JourneyFaulty"), metrics);
	}

	static final class SecretChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("secret-chat", 0, "", "[S] {playerName}: {message}"));
		}
	}
}
