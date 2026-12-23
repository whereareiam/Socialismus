package me.whereareiam.socialismus.testing.development;

import me.whereareiam.anvil.api.presentation.model.PresentationMetadata;
import me.whereareiam.anvil.api.presentation.model.ScenarioCategory;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.environment.SocialismusScenarios;
import org.jetbrains.annotations.NotNull;

/**
 * Builds a development scenario, a network to join with your own client, from the {@link Socialismus} declaration
 * on its definition, the way a journey declares its network.
 *
 * <pre>{@code
 * ./gradlew :socialismus-testing:anvilRun --scenario=paper
 * }</pre>
 */
final class DevelopmentScenarios {
	private DevelopmentScenarios() {
	}

	/**
	 * Returns the network declared on a definition, under a short name to start it by.
	 *
	 * @param definition  the definition carrying the declaration
	 * @param name        the name {@code anvilRun --scenario} takes
	 * @param displayName what the runner and the IDE show
	 * @param description what to check in it
	 */
	@NotNull
	static AnvilScenario of(
			@NotNull Class<? extends AnvilScenarioDefinition> definition,
			@NotNull String name,
			@NotNull String displayName,
			@NotNull String description
	) {
		Socialismus socialismus = definition.getAnnotation(Socialismus.class);
		if (socialismus == null) throw new IllegalStateException(definition.getName() + " declares no @Socialismus network");

		return SocialismusScenarios.scenario(socialismus).toBuilder()
				.name(name)
				.manual(true)
				.metadata(PresentationMetadata.builder()
						.displayName(displayName)
						.description(description)
						.category(ScenarioCategory.of("Development"))
						.build())
				.build();
	}
}
