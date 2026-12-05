package me.whereareiam.socialismus.testing.development;

import me.whereareiam.anvil.api.model.scenario.AnvilScenario;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import org.jetbrains.annotations.NotNull;

/**
 * A Paper server with the PAPER jar and PlaceholderAPI.
 */
@Socialismus(network = Network.PAPER, plugins = Plugin.PLACEHOLDERAPI)
public final class PaperScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		return DevelopmentScenarios.of(getClass(), "paper", "Paper",
				"A Paper server with the PAPER jar and PlaceholderAPI, joined directly.");
	}
}
