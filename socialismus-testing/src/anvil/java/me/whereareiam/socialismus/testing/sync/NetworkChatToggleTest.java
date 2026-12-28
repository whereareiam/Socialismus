package me.whereareiam.socialismus.testing.sync;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.ThroughRedis;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * A chat a player turned off follows them to the other backends, through SocialismusNetwork over Redis.
 */
@Tag("sync")
class NetworkChatToggleTest {
	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS},
			configure = {GlobalAndLocalChat.class, ThroughRedis.class}
	)
	void aChatTurnedOffOnOneBackendStaysOffOnAnother(ScenarioContext anvil) {
		Player bob = Player.joins(anvil, "Bob").switchesTo(Network.SURVIVAL);
		Player alice = Player.joins(anvil, "Alice");

		alice.command("socialismus toggle global");
		alice.sees("You no longer see the global chat");
		alice.switchesTo(Network.SURVIVAL);

		bob.chat("!anyone on survival");
		bob.sees("[G] Bob: anyone on survival");
		alice.neverSees("anyone on survival");

		alice.command("socialismus toggle global");
		alice.sees("You see the global chat again");
		bob.chat("!welcome back");
		alice.sees("[G] Bob: welcome back");
	}

	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.DATABASE},
			configure = {GlobalAndLocalChat.class, ThroughRedis.class}
	)
	void aChatTurnedBackOnWhileABackendWasOfflineStaysOnOnceItIsBack(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		alice.switchesTo(Network.SURVIVAL);
		alice.command("socialismus toggle global");
		alice.sees("You no longer see the global chat");
		alice.switchesTo(Network.LOBBY);
		bob.chat("!while it is off");
		bob.sees("[G] Bob: while it is off");
		alice.neverSees("while it is off");

		anvil.processes().kill(Network.SURVIVAL);
		alice.command("socialismus toggle global");
		alice.sees("You see the global chat again");
		anvil.processes().restart(Network.SURVIVAL);

		alice.switchesTo(Network.SURVIVAL);
		bob.chat("!it is back");
		alice.sees("[G] Bob: it is back");
	}
}
