package me.whereareiam.socialismus.testing.dialogue;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * What Dialogue keeps in SocialismusDatabase.
 */
@Tag("dialogue")
class RestartTest {
	@Test
	@Socialismus(modules = {Module.DATABASE, Module.DIALOGUE})
	void whatWaitsAndWhoIsIgnoredOutliveARestart(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player carol = Player.joins(anvil, "Carol");
		Player bob = Player.joins(anvil, "Bob");
		bob.command("ignore Carol");
		bob.sees("You now ignore Carol");
		bob.leaves();
		alice.command("message Bob still here tomorrow");
		alice.sees("Bob is not online");
		alice.command("msgtoggle");
		alice.sees("You no longer receive private messages");
		alice.leaves();
		carol.leaves();

		anvil.processes().restart(Network.of(anvil).entryServer());

		bob.returns();
		bob.sees("PM | 1 unread from Alice 1");
		bob.command("unread Alice");
		bob.sees("Alice -> Bob: still here tomorrow");
		carol.returns();
		carol.command("message Bob let me in");
		carol.sees("Bob does not receive your private messages");
		alice.returns();
		carol.command("message Alice are you there");
		carol.sees("Alice does not receive private messages");
	}
}
