package me.whereareiam.socialismus.testing.platform;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.MinecraftVersions;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.permission;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What Socialismus does in a way of its own on NeoForge: it loads the modules every platform shares, has NeoForge
 * answer the permissions its files name, and hides the game's messages about players who join and leave.
 */
@Tag("platform")
@Tag("compatibility")
@MinecraftVersions(since = "1.21.1", before = "1.21.2")
class NeoForgeTest {
	@Test
	@Socialismus(network = Network.NEOFORGE, modules = {Module.CHIRPER, Module.DIALOGUE, Module.MENTIONATOR, Module.DATABASE})
	void modulesRun(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		String log = Console.of(anvil).log();
		for (String module : new String[]{"Chirper", "Dialogue", "Mentionator", "SocialismusDatabase"})
			assertTrue(log.contains("Enabled module " + module), module + " did not start:\n" + log);

		alice.command("message Bob hello");
		alice.sees("Alice -> Bob: hello");
		bob.sees("Alice -> Bob: hello");
		bob.hears("minecraft:entity.experience_orb.pickup");
	}

	@Test
	@Socialismus(network = Network.NEOFORGE, configure = StaffChat.class)
	void operatorsHoldThePermissionsTheFilesName(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("#for staff");
		alice.sees("[S] Alice: for staff");
		bob.neverSees("for staff");

		bob.op();
		bob.chat("#me too");
		alice.sees("[S] Bob: me too");

		String log = Console.of(anvil).log();
		assertFalse(log.contains("NeoForge does not know the permission"), "A permission of the files was not registered:\n" + log);
	}

	@Test
	@Socialismus(network = Network.NEOFORGE)
	void theGamesJoinMessageIsHidden(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player.joins(anvil, "Bob");

		alice.neverSees("joined the game");
	}

	/**
	 * A message starting with {@code #} goes to staff chat, which only the holders of its permission use and see.
	 */
	static final class StaffChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("staff", 1, "#", "[S] {playerName}: {message}").toBuilder()
							.requires(permission("socialismus.chat.staff"))
							.reaches(permission("socialismus.chat.staff"))
							.build(),
					chat("global", 0, "", "[G] {playerName}: {message}")
			);
		}
	}
}
