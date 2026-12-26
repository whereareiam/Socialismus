package me.whereareiam.socialismus.testing.warden;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The rules Warden comes with.
 */
@Tag("warden")
class DefaultRulesTest {
	@Test
	@Socialismus(modules = Module.WARDEN)
	void spamCapitalsAndLinksAreHeldBack(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("WHY ARE YOU LIKE THIS");
		bob.sees("why are you like this");

		alice.chat("join evil.net");
		alice.sees("You may not send links or addresses.");

		bob.chat("buy my diamonds");
		bob.chat("Buy my diamonds!");
		bob.chat("BUY MY DIAMONDS");
		bob.sees("Please do not repeat yourself.");
	}

	@Test
	@Socialismus(modules = Module.WARDEN)
	void aFloodOfMessagesIsStopped(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		for (String message : new String[]{"first", "second", "third", "fourth", "fifth"}) alice.chat(message);

		alice.sees("You write too fast, wait a moment.");
		bob.sees("fourth");
		bob.neverSees("fifth");
	}
}
