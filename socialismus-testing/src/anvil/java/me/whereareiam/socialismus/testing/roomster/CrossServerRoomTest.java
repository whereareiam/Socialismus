package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

/**
 * One room across the backends of a network, through SocialismusNetwork over Redis.
 */
@Tag("roomster")
class CrossServerRoomTest {
	private static final String CHOSEN = "You write to the room %s now";

	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.ROOMSTER},
			configure = Redis.class
	)
	void aRoomReachesItsMembersOnAnotherBackend(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").switchesTo(Network.SURVIVAL);
		Player carol = Player.joins(anvil, "Carol").switchesTo(Network.SURVIVAL);

		alice.command("room create raid");
		alice.sees("You made the room raid.");
		alice.command("room invite Bob");
		bob.sees("Alice invites you to the room raid.");
		bob.command("room join raid");
		alice.sees("Bob joined the room raid.");

		alice.command("g over here");
		bob.sees("[raid] Alice: over here");
		bob.command("g coming");
		alice.sees("[raid] Bob: coming");
		carol.neverSees("over here");
	}

	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.NETWORK, Module.REDIS, Module.ROOMSTER},
			configure = Redis.class
	)
	void staffOnAnotherBackendReadTheRoomTheyWatch(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player staff = Player.joins(anvil, "Staff").switchesTo(Network.SURVIVAL);
		Console.of(anvil, Network.SURVIVAL).run("op Staff").printed("Made Staff a server operator");

		alice.command("room create raid");
		alice.sees("Staff can read what is written in the room raid.");
		alice.command("room create guild");
		alice.sees("You made the room guild.");
		staff.command("socialspy rooms raid");
		staff.sees("You now spy on rooms: raid.");

		alice.command("room use raid");
		alice.sees(CHOSEN.formatted("raid"));
		alice.command("g to the raid");
		staff.sees("[Spy] [X] [raid] Alice: to the raid");
		alice.command("room use guild");
		alice.sees(CHOSEN.formatted("guild"));
		alice.command("g to the guild");
		alice.sees("[guild] Alice: to the guild");
		staff.neverSees("to the guild");
	}

	/**
	 * SocialismusRedis at the Redis container of the network.
	 */
	static final class Redis implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.text("modules/socialismus-redis/settings.yml", """
					redis:
					  host: "${anvil.process.redis.host}"
					  port: ${anvil.process.redis.port}
					  password: ""
					  ssl: false
					  timeout: 2000
					""");
		}
	}
}
