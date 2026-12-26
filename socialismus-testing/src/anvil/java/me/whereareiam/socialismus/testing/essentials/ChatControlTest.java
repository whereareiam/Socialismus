package me.whereareiam.socialismus.testing.essentials;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Container;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.ThroughRedis;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * Locking a chat and slowing it down, on one server and across a network.
 */
@Tag("essentials")
class ChatControlTest {
	@Test
	@Tag("compatibility")
	@Socialismus(modules = Module.ESSENTIALS, configure = GlobalAndTrade.class)
	void nobodyButStaffWritesInALockedChatUntilItIsUnlocked(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		alice.command("chat lock global");
		alice.sees("You locked global chat");
		bob.chat("am I locked out");
		bob.sees("global chat is locked at the moment");
		alice.neverSees("am I locked out");
		alice.chat("only staff now");
		bob.sees("[G] Alice: only staff now");
		bob.chat("$still trading");
		alice.sees("[T] Bob: still trading");

		alice.command("chat unlock global");
		alice.sees("You unlocked global chat");
		bob.chat("back again");
		alice.sees("[G] Bob: back again");
	}

	@Test
	@Socialismus(modules = Module.ESSENTIALS, configure = GlobalAndTrade.class)
	void aSlowChatMakesEachPlayerWait(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		Console.of(anvil).run("chat slow global 5m").printed("Players now wait");
		bob.chat("first");
		alice.sees("[G] Bob: first");
		bob.chat("second");
		bob.sees("global chat is slow at the moment, wait");
		alice.neverSees("second");
		alice.chat("my first");
		bob.sees("[G] Alice: my first");

		Console.of(anvil).run("chat slow global").printed("is no longer slow");
		bob.chat("third");
		alice.sees("[G] Bob: third");
	}

	@Test
	@Socialismus(
			network = Network.BACKENDS,
			containers = Container.REDIS,
			modules = {Module.ESSENTIALS, Module.NETWORK, Module.REDIS},
			configure = {GlobalAndTrade.class, ThroughRedis.class}
	)
	void aChatLockedOnOneBackendIsLockedOnAnother(ScenarioContext anvil) {
		Player bob = Player.joins(anvil, "Bob").switchesTo(Network.SURVIVAL);

		Console.of(anvil, Network.LOBBY).run("chat lock global").printed("You locked");

		bob.chat("from survival");
		bob.sees("global chat is locked at the moment");
		bob.neverSees("[G] Bob");
	}

	@Test
	@Socialismus(network = Network.VELOCITY, modules = Module.ESSENTIALS, configure = GlobalAndTrade.class)
	void theProxyLocksAChat(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		Console.of(anvil, Network.PROXY).run("chat lock global").printed("You locked");

		bob.chat("through the proxy");
		bob.sees("global chat is locked at the moment");
		alice.neverSees("through the proxy");
	}

	static final class GlobalAndTrade implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("global", 0, "", "[G] {playerName}: {message}"),
					chat("trade", 1, "$", "[T] {playerName}: {message}"));
		}
	}
}
