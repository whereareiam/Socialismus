package me.whereareiam.socialismus.testing.development;

import me.whereareiam.anvil.api.model.scenario.AnvilScenario;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.sync.GlobalAndLocalChat;
import org.jetbrains.annotations.NotNull;

/**
 * A Velocity proxy without Socialismus in front of the Paper backends lobby and survival, which share their chat
 * through SocialismusNetwork and SocialismusChannelizer.
 */
@Socialismus(
		network = Network.BACKENDS,
		plugins = Plugin.PLACEHOLDERAPI,
		modules = {Module.NETWORK, Module.CHANNELIZER},
		configure = GlobalAndLocalChat.class
)
public final class SyncScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		return DevelopmentScenarios.of(getClass(), "sync", "Synchronized backends",
				"The Paper backends lobby and survival behind a Velocity proxy without Socialismus, sharing chat through "
						+ "SocialismusNetwork and SocialismusChannelizer: a message starting with ! reaches both, any other "
						+ "stays on its server.");
	}
}
