package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

/**
 * One room across the backends of a network, through SocialismusNetwork over Redis.
 */
@Tag("roomster")
class CrossServerRoomTest {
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
