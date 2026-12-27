package me.whereareiam.socialismus.testing.environment;

import me.whereareiam.anvil.api.presentation.model.PresentationMetadata;
import me.whereareiam.anvil.api.presentation.model.ScenarioCategory;
import me.whereareiam.anvil.api.process.model.MinecraftProxy;
import me.whereareiam.anvil.api.process.type.Platforms;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Every server and proxy {@link Servers} pins. It is there to be downloaded, not started: the workflows fill Anvil's
 * cache with it once, for all jobs of a run.
 *
 * <pre>{@code
 * ./gradlew :socialismus-testing:anvilDownload --scenario=pinned-servers
 * }</pre>
 */
public final class PinnedServersScenario implements AnvilScenarioDefinition {
	@Override
	public @NotNull AnvilScenario define() {
		AnvilScenario.AnvilScenarioBuilder scenario = AnvilScenario.builder()
				.name("pinned-servers")
				.manual(true)
				.metadata(PresentationMetadata.builder()
						.displayName("Pinned servers")
						.description("Every server the journeys can run on, to download with anvilDownload rather than to start.")
						.category(ScenarioCategory.of("Development"))
						.build());

		for (Platform platform : Platform.values())
			for (String version : Servers.PINNED.of(platform).getBuilds().keySet())
				scenario.server(platform.server(name(platform, version), version).build());

		List<String> proxies = new ArrayList<>();
		for (String version : Servers.PINNED.getVelocity().getBuilds().keySet()) {
			String backend = "backend-" + version;
			String proxy = "velocity-" + version;
			// A proxy needs a server of its own; this one is downloaded for the journeys anyway.
			scenario.server(Platform.PAPER.server(backend, Servers.PINNED.getMinecraft()).build());
			scenario.proxy(MinecraftProxy.builder()
					.name(proxy)
					.platform(Platforms.VELOCITY)
					.distribution(Versions.velocity(version))
					.server(backend)
					.defaultServer(backend)
					.build());
			proxies.add(proxy);
		}

		return scenario.entrypoint(proxies.getFirst()).build();
	}

	private static String name(Platform platform, String version) {
		return platform.name().toLowerCase(Locale.ROOT) + "-" + version;
	}
}
