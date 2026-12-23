package me.whereareiam.socialismus.testing.platform;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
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

/**
 * What only NeoForge does: it answers a permission only when it was registered while the server started, so Socialismus
 * registers the ones its files name. What every platform shares runs on NeoForge in the other journeys.
 */
@Tag("platform")
@Tag("compatibility")
@Platforms(Platform.NEOFORGE)
class NeoForgeTest {
	@Test
	@Socialismus(configure = StaffChat.class)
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
