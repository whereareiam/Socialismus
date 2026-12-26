package me.whereareiam.socialismus.testing.colorizer;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ProxyOwnsChat;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.ThroughRedis;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static me.whereareiam.socialismus.testing.colorizer.ColorizerFiles.colours;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A choice across a network, through SocialismusNetwork over Redis.
 */
@Tag("colorizer")
class CrossServerColorTest {
	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.COLORIZER},
			configure = {ColorizerFiles.GlobalChat.class, ThroughRedis.class}
	)
	void aPlayerKeepsTheirColorOnAnotherBackend(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		alice.command("color gold");
		alice.sees("You now write in gold.");

		alice.switchesTo(Network.SURVIVAL);
		alice.chat("from here too");

		assertEquals(Collections.nCopies(13, "#ffaa00"), colours(bob.seesFormatted("[G] Alice: from here too"), "from here too"));
	}

	@Test
	@Socialismus(
			network = Network.PROXY_AND_BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.COLORIZER},
			configure = {ColorizerFiles.GlobalChat.class, ThroughRedis.class, ProxyOwnsChat.class}
	)
	void aProxyThatOwnsChatColorsWhatPlayersWriteOnItsBackends(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").switchesTo(Network.SURVIVAL);
		alice.command("color gold");
		alice.sees("You now write in gold.");

		alice.chat("through the proxy");

		assertEquals(Collections.nCopies(17, "#ffaa00"), colours(bob.seesFormatted("[G] Alice: through the proxy"), "through the proxy"));
	}
}
