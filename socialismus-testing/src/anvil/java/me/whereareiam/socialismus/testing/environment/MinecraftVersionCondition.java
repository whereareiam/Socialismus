package me.whereareiam.socialismus.testing.environment;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

import java.lang.reflect.AnnotatedElement;

/**
 * Skips a journey whose {@link MinecraftVersions} leave out the Minecraft version of this run.
 */
final class MinecraftVersionCondition implements ExecutionCondition {
	@Override
	public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
		return context.getElement()
				.flatMap(element -> AnnotationSupport.findAnnotation(element, MinecraftVersions.class))
				.map(MinecraftVersionCondition::evaluate)
				.orElse(ConditionEvaluationResult.enabled("No Minecraft versions declared"));
	}

	/**
	 * Returns whether the versions a journey or its class declares include the one of this run.
	 *
	 * @param element the journey or its class
	 */
	static boolean runsAtThisVersion(@NotNull AnnotatedElement element) {
		return AnnotationSupport.findAnnotation(element, MinecraftVersions.class)
				.map(versions -> !evaluate(versions).isDisabled())
				.orElse(true);
	}

	private static ConditionEvaluationResult evaluate(MinecraftVersions versions) {
		if (!versions.since().isBlank() && !Versions.atLeast(versions.since()))
			return ConditionEvaluationResult.disabled("Runs from Minecraft " + versions.since() + ", not at " + Versions.MINECRAFT);
		if (!versions.before().isBlank() && Versions.atLeast(versions.before()))
			return ConditionEvaluationResult.disabled("Runs before Minecraft " + versions.before() + ", not at " + Versions.MINECRAFT);

		return ConditionEvaluationResult.enabled("Runs at Minecraft " + Versions.MINECRAFT);
	}
}
