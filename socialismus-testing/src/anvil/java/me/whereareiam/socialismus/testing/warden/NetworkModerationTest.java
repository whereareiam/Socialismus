package me.whereareiam.socialismus.testing.warden;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.ThroughRedis;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Warden on a network: across the backends through SocialismusNetwork over Redis, and on the proxy.
 */
@Tag("warden")
@Tag("compatibility")
class NetworkModerationTest {
	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.WARDEN},
			configure = {ThroughRedis.class, WardenFiles.class}
	)
	void theStaffOnAnotherBackendIsTold_AndOffencesFollowThePlayer(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player staff = Player.joins(anvil, "Staff").switchesTo(Network.SURVIVAL);
		Console.of(anvil, Network.SURVIVAL).run("op Staff").printed("Made Staff a server operator");

		alice.chat("join evil.net");
		alice.sees(WardenFiles.LINKS);
		staff.sees("STAFF Alice links chat global: join evil.net");

		alice.chat("you badword");
		staff.sees("[G] Alice: you ***");

		alice.chat("worseword");
		alice.sees(WardenFiles.FIRST);
		staff.command("socialismus offences Alice");
		staff.sees("- slurs: 1");
		alice.switchesTo(Network.SURVIVAL).chat("worseword");
		alice.sees(WardenFiles.SECOND);
	}

	@Test
	@Socialismus(network = Network.VELOCITY, modules = Module.WARDEN, configure = WardenFiles.class)
	void aProxyModeratesToo(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("you badword");
		bob.sees("[G] Alice: you ***");

		alice.chat("join evil.net");
		alice.sees(WardenFiles.LINKS);
		bob.neverSees("evil.net");
	}
}
