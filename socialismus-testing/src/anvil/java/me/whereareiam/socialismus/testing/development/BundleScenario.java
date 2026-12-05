package me.whereareiam.socialismus.testing.development;

import me.whereareiam.anvil.api.model.scenario.AnvilScenario;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import org.jetbrains.annotations.NotNull;

/**
 * The network of {@link ProxyScenario} with the bundle jar on the proxy and on both backends.
 */
@Socialismus(network = Network.PROXY_AND_BACKENDS, bundle = true, plugins = Plugin.PLACEHOLDERAPI)
public final class BundleScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		return DevelopmentScenarios.of(getClass(), "bundle", "Bundle",
				"A Velocity proxy and the Paper backends lobby and survival, all with the bundle jar.");
	}
}
