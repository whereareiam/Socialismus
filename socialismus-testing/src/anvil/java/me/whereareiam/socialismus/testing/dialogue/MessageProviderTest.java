package me.whereareiam.socialismus.testing.dialogue;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ModuleFixture;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Another module's message system behind Dialogue.
 */
@Tag("dialogue")
class MessageProviderTest {
	@Test
	@Socialismus(modules = Module.DIALOGUE, moduleFixtures = ModuleFixture.JOURNEY_MESSENGER)
	void anotherModuleHandlesTheMessagesUntilItWithdraws(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("message Webster hello");
		alice.sees("Webster -> Alice: Read on the website");
		alice.chat("post");
		bob.sees("post");
		alice.command("unread");
		alice.sees("1 unread from Webster 1");
		alice.command("reply thanks");
		alice.sees("Webster -> Alice: Written on the website just now");
		alice.sees("Alice -> Webster: thanks");
		alice.command("message Bob in the game");
		bob.sees("Alice -> Bob: in the game");

		alice.chat("withdraw");
		bob.sees("withdraw");
		alice.command("message Webster are you there");
		alice.sees("Recipient not found");
		alice.command("message Bob without the website");
		bob.sees("Alice -> Bob: without the website");
	}
}
