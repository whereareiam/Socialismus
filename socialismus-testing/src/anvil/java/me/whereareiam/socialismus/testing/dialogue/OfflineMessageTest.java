package me.whereareiam.socialismus.testing.dialogue;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Dialogue's messages to players who are away.
 */
@Tag("dialogue")
class OfflineMessageTest {
	@Test
	@Socialismus(modules = Module.DIALOGUE)
	void aMessageWaitsForAPlayerWhoIsAwayUntilTheyOpenIt(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		bob.leaves();

		alice.command("message Bob are you there");
		alice.sees("Alice -> Bob: are you there");
		alice.sees("Bob is not online and can read your message when they return.");

		bob.returns();
		bob.sees("PM | 1 unread from Alice 1");
		bob.command("unread Alice");
		bob.sees("Alice -> Bob: are you there just now");
		bob.command("unread");
		bob.sees("You have no unread messages.");
	}

	@Test
	@Socialismus(modules = Module.DIALOGUE)
	void writingBackReadsWhatWaited(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		bob.leaves();
		alice.command("message Bob one");
		alice.sees("Bob is not online");
		alice.command("message Bob two");
		alice.sees("Bob is not online");

		bob.returns();
		bob.sees("PM | 2 unread from Alice 2");
		bob.command("reply here I am");
		bob.sees("Alice -> Bob: one");
		bob.sees("Alice -> Bob: two");
		bob.sees("Bob -> Alice: here I am");
		alice.sees("Bob -> Alice: here I am");
		bob.command("unread");
		bob.sees("You have no unread messages.");
	}

	@Test
	@Socialismus(modules = Module.DIALOGUE, configure = NoOfflineMessages.class)
	void turnedOffTheSenderIsToldThatThePlayerIsNotOnline(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		bob.leaves();

		alice.command("message Bob are you there");

		alice.sees("Bob is not online.");
		bob.returns();
		bob.neverSees("unread");
	}

	static final class NoOfflineMessages implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(DialogueFiles.SETTINGS, Map.of("messaging", Map.of("offline", Map.of("enabled", false))));
		}
	}
}
