package me.whereareiam.socialismus.testing.chatter;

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
 * Chatter on a network: across the backends through SocialismusNetwork over Redis, and on the proxy.
 */
@Tag("chatter")
@Tag("compatibility")
class NetworkAnswerTest {
	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.CHATTER},
			configure = {ThroughRedis.class, ChatterFiles.class}
	)
	void readersOnAnotherBackendSeeAnAnswerForTheChat_AndNoHiddenQuestion(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").switchesTo(Network.SURVIVAL);

		alice.chat("what is the server address");
		alice.sees(ChatterFiles.ADDRESS_ANSWER);
		bob.sees("[G] Alice: what is the server address");
		bob.sees(ChatterFiles.ADDRESS_ANSWER);

		alice.chat("tell me the secret");
		alice.sees(ChatterFiles.SECRET_ANSWER);
		bob.neverSees("secret");
	}

	@Test
	@Socialismus(network = Network.VELOCITY, modules = Module.CHATTER, configure = ChatterFiles.class)
	void aProxyAnswersToo(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("what is the server address");
		alice.sees(ChatterFiles.ADDRESS_ANSWER);
		bob.sees("[G] Alice: what is the server address");
		bob.sees(ChatterFiles.ADDRESS_ANSWER);

		alice.chat("tell me the secret");
		alice.sees("[G] Alice: tell me the secret");
		alice.sees(ChatterFiles.SECRET_ANSWER);
		bob.neverSees("secret");

		alice.command("ask how do i claim land");
		alice.sees(ChatterFiles.CLAIM_ANSWER);
	}
}
