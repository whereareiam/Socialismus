package me.whereareiam.socialismus.testing.commands;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;


/**
 * The command help, which lists the commands the reader may use, and a cooldown of {@code commands.yml}.
 */
@Tag("commands")
class HelpCommandTest {
	@Test
	@Socialismus
	void listsTheCommandsThePlayerMayUse(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("socialismus help");

		alice.sees("Socialismus Command help");
		alice.sees("/socialismus help");
		alice.neverSees("/socialismus reload");
	}

	@Test
	@Socialismus(configure = HelpCooldown.class)
	void aCommandRunAgainWithinItsCooldownTellsThePlayerToWait(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("socialismus help");
		alice.sees("Socialismus Command help");
		alice.command("socialismus help");

		alice.sees("You must wait");
	}

	/**
	 * The help's cooldown, which is off by default, turned on.
	 */
	static final class HelpCooldown implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put("commands.yml", Map.of("commands", Map.of("help", Map.of("cooldown", Map.of("enabled", true)))));
		}
	}
}
