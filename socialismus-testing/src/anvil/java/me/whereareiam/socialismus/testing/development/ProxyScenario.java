package me.whereareiam.socialismus.testing.development;

import me.whereareiam.anvil.api.model.scenario.AnvilScenario;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import org.jetbrains.annotations.NotNull;

/**
 * A Velocity proxy with the VELOCITY jar in front of the Paper backends lobby and survival with the PAPER jar.
 */
@Socialismus(network = Network.PROXY_AND_BACKENDS, plugins = Plugin.PLACEHOLDERAPI)
public final class ProxyScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		return DevelopmentScenarios.of(getClass(), "proxy", "Proxy and backends",
				"A Velocity proxy with the VELOCITY jar in front of the Paper backends lobby and survival with the PAPER "
						+ "jar and PlaceholderAPI; join through the proxy and switch with /server.");
	}
}
