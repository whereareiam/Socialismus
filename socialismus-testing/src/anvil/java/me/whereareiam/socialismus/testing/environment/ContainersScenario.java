package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.api.presentation.model.PresentationMetadata;
import me.whereareiam.anvil.api.presentation.model.ScenarioCategory;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import org.jetbrains.annotations.NotNull;

/**
 * Every {@link Container} of the journeys. It is there to be downloaded, not started: Docker keeps images outside
 * Anvil's cache, so each journey job on GitHub gets them itself before it runs Anvil offline.
 *
 * <pre>{@code
 * ./gradlew :socialismus-testing:anvilDownload --scenario=containers
 * }</pre>
 */
public final class ContainersScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		AnvilScenario.AnvilScenarioBuilder scenario = AnvilScenario.builder()
				.name("containers")
				.manual(true)
				.metadata(PresentationMetadata.builder()
						.displayName("Containers")
						.description("Every container of the journeys, to download with anvilDownload rather than to start.")
						.category(ScenarioCategory.of("Development"))
						.build());
		for (Container container : Container.values())
			scenario.container(container.process());

		// A scenario needs a server; this one is in Anvil's cache for the journeys anyway.
		return scenario.server(Platform.PAPER.server(Network.SERVER, Servers.PINNED.getMinecraft()).build())
				.entrypoint(Network.SERVER)
				.build();
	}
}
