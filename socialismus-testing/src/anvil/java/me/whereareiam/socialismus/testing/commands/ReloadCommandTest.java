package me.whereareiam.socialismus.testing.commands;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.permission;

/**
 * Reloading the configuration while the server runs.
 */
@Tag("commands")
class ReloadCommandTest {
	@Test
	@Socialismus(configure = FirstFormat.class)
	void appliesAChangedFormatWithoutARestart(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		alice.chat("before");
		bob.sees("[first] Alice: before");

		ServerFiles.replace(anvil, ServerFiles.CHATS, Map.of("chats", List.of(chat("global", 0, "", "[second] {playerName}: {message}"))));
		Console.of(anvil).run("socialismus reload").printed("The configuration is reloaded");

		alice.chat("after");
		bob.sees("[second] Alice: after");
	}

	@Test
	@Tag("compatibility")
	@Socialismus(configure = FirstFormat.class)
	void aPermissionAReloadAddsDecidesWhoWritesAtOnce(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		ServerFiles.replace(anvil, ServerFiles.CHATS, Map.of("chats", List.of(
				chat("staff", 1, "#", "[S] {playerName}: {message}").toBuilder()
						.requires(permission("socialismus.chat.staff"))
						.reaches(permission("socialismus.chat.staff"))
						.build(),
				chat("global", 0, "", "[G] {playerName}: {message}"))));
		Console.of(anvil).run("socialismus reload").printed("The configuration is reloaded");

		alice.chat("#for staff");
		alice.sees("[S] Alice: for staff");
		bob.neverSees("for staff");

		bob.chat("#from a guest");
		alice.neverSees("[S] Bob");
	}

	static final class FirstFormat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "[first] {playerName}: {message}"));
		}
	}
}
