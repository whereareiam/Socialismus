package me.whereareiam.socialismus.testing.essentials;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.ThroughRedis;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * The rules of Essentials' restrictions and its {@code essentials:playtime}, which newcomers do not meet yet.
 */
@Tag("essentials")
class RestrictionsTest {
	private static final int ENOUGH_SECONDS = 20;

	@Test
	@Tag("compatibility")
	@Socialismus(modules = {Module.ESSENTIALS, Module.DIALOGUE}, configure = NewcomersWait.class)
	void newcomersNeitherChatNorSendPrivateMessages(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		bob.chat("hello everyone");
		bob.sees("You have to play for another");
		alice.neverSees("hello everyone");

		bob.command("message Alice hello you");
		bob.sees("You have to play for another");
		alice.neverSees("hello you");
	}

	@Test
	@Socialismus(modules = Module.ESSENTIALS, configure = ShortWait.class)
	void aPlayerWhoPlayedLongEnoughChats(ScenarioContext anvil) throws InterruptedException {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		bob.chat("too early");
		bob.sees("You have to play for another");

		Thread.sleep(ENOUGH_SECONDS * 1000L);

		bob.chat("now I may");
		alice.sees("[G] Bob: now I may");
	}

	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.ESSENTIALS, Module.NETWORK, Module.REDIS},
			configure = {ShortWait.class, ThroughRedis.class}
	)
	void timeOnOneBackendCountsOnAnother_UnlessOnlyThatServerCounts(ScenarioContext anvil) throws InterruptedException {
		Player bob = Player.joins(anvil, "Bob");
		Thread.sleep(ENOUGH_SECONDS * 1000L);

		bob.switchesTo(Network.SURVIVAL);

		bob.chat("played in the lobby");
		bob.sees("[G] Bob: played in the lobby");
		bob.chat("!played here");
		bob.sees("You have to play for another");
	}

	@Test
	@Socialismus(network = Network.VELOCITY, modules = Module.ESSENTIALS, configure = ShortWait.class)
	void theProxyCountsTheTimePlayersAreConnected(ScenarioContext anvil) throws InterruptedException {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		bob.chat("too early");
		bob.sees("You have to play for another");

		Thread.sleep(ENOUGH_SECONDS * 1000L);

		bob.chat("now I may");
		alice.sees("[G] Bob: now I may");
	}

	static final class NewcomersWait implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "[G] {playerName}: {message}"));
			files.put("modules/essentials/features/restrictions.yml", Map.of("enabled", true));
		}
	}

	/**
	 * Global chat asks for time on any server, the chat behind {@code !} for time on this one.
	 */
	static final class ShortWait implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("global", 0, "", "[G] {playerName}: {message}"),
					chat("veterans", 1, "!", "[V] {playerName}: {message}"));
			files.text("modules/essentials/features/restrictions.yml", """
					enabled: true
					rules:
					  - id: anywhere
					    chats: ["*"]
					    requires:
					      - essentials:playtime: %1$ds
					  - id: here
					    chats: [veterans]
					    requires:
					      - essentials:playtime: { duration: %1$ds, on: server }
					""".formatted(ENOUGH_SECONDS));
		}
	}
}
