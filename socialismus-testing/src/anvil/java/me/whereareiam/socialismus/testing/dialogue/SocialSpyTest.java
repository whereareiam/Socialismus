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
 * Staff who spy see the private messages of others, whose players are told that they can, unless spying is off.
 */
@Tag("dialogue")
class SocialSpyTest {
	private static final String NOTICE = "Staff can read private messages.";

	@Test
	@Socialismus(modules = Module.DIALOGUE)
	void spySeesThePrivateMessagesOfOthers(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();
		Player carol = Player.joins(anvil, "Carol");

		staff.command("socialspy");
		staff.sees("You now spy on");

		alice.command("message Bob between us");
		staff.sees("[Spy] Alice -> Bob: between us");
		alice.sees(NOTICE);
		bob.sees(NOTICE);
		carol.neverSees("between us");

		bob.command("reply still between us");
		alice.sees("still between us");
		alice.neverSees(NOTICE);
	}

	@Test
	@Socialismus(modules = Module.DIALOGUE)
	void spyWatchesThePrivateMessagesOfOnePlayer(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol");
		Player staff = Player.joins(anvil, "Staff").op();

		staff.command("socialspy messages Carol");
		staff.sees("You now spy on private messages: Carol.");

		alice.command("message Bob without her");
		bob.sees("without her");
		staff.neverSees("without her");
		alice.command("message Carol with her");
		staff.sees("[Spy] Alice -> Carol: with her");

		staff.command("socialspy");
		staff.sees("You no longer spy on private messages.");
		carol.command("message Bob unwatched");
		staff.neverSees("unwatched");
	}

	@Test
	@Socialismus(modules = Module.DIALOGUE, configure = SpyingOff.class)
	void nobodySpiesWhereItIsOff_AndNobodyIsTold(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();

		staff.command("socialspy messages");
		staff.sees("Spying on private messages is not possible here.");

		alice.command("message Bob between us");
		bob.sees("between us");
		bob.neverSees(NOTICE);
	}

	static final class SpyingOff implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(DialogueFiles.SETTINGS, Map.of("spy", Map.of("enabled", false)));
		}
	}
}
