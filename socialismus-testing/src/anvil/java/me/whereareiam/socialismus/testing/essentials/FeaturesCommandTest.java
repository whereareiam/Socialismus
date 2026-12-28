package me.whereareiam.socialismus.testing.essentials;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Essentials' {@code /socialismus features}, and turning a feature on and off while the server runs.
 */
@Tag("essentials")
class FeaturesCommandTest {
	private static final String LOCK = "modules/essentials/features/lock.yml";
	private static final String RESTRICTIONS = "modules/essentials/features/restrictions.yml";

	@Test
	@Tag("compatibility")
	@Socialismus(modules = Module.ESSENTIALS, configure = KnownTexts.class)
	void aReloadTurnsFeaturesOnAndOff(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();

		alice.command("socialismus features");
		alice.seesAll("Features:", "lock on", "restrictions off", "slow-mode on");

		ServerFiles.replace(anvil, LOCK, Map.of("enabled", false));
		ServerFiles.replace(anvil, RESTRICTIONS, Map.of("enabled", true, "rules", List.of()));
		Console.of(anvil).run("socialismus reload").printed("The configuration is reloaded");

		alice.command("socialismus features");
		alice.seesAll("Features:", "lock off", "restrictions on", "slow-mode on");
		alice.command("chat lock fallback");
		alice.sees("lock is off here");
	}

	static final class KnownTexts implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.moduleTexts("essentials", Map.of("features", Map.of(
					"list", List.of("Features:", "{features}"),
					"on", "{feature} on",
					"off", "{feature} off",
					"unavailable", "{feature} is off here")));
		}
	}
}
