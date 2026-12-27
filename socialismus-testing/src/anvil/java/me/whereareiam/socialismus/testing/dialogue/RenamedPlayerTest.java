package me.whereareiam.socialismus.testing.dialogue;

import me.whereareiam.anvil.api.player.model.SessionIdentity;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Accounts;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Private messages follow the player, not the name.
 */
@Tag("dialogue")
@Tag("compatibility")
class RenamedPlayerTest {
	@Test
	@Socialismus(network = Network.BACKENDS, modules = Module.DIALOGUE, accounts = true)
	void aRenamedPlayerKeepsTheirMessagesAndWhoTookTheNameNeverReadsThem(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, Accounts.create("Alice"));
		SessionIdentity account = Accounts.create("Bob");
		Player.joins(anvil, account).leaves();
		alice.command("message Bob for your eyes only");
		alice.sees("Bob is not online");

		SessionIdentity renamed = Accounts.rename(account, "Robert");
		Player taker = Player.joins(anvil, Accounts.create("Bob"));
		taker.neverSees("unread");
		taker.command("unread Alice");
		taker.sees("You have no unread messages from Alice.");

		Player robert = Player.joins(anvil, renamed);
		robert.sees("PM | 1 unread from Alice 1");
		robert.command("unread Alice");
		robert.sees("Alice -> Robert: for your eyes only");
		alice.command("reply welcome back");
		robert.sees("Alice -> Robert: welcome back");
		taker.neverSees("welcome back");
	}
}
