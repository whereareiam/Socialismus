package me.whereareiam.socialismus.testing.environment;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

import java.lang.reflect.AnnotatedElement;
import java.util.Arrays;
import java.util.List;

/**
 * Skips a journey that does not apply to the platform of this run: its {@link Platforms} leave the platform out, or
 * its {@link Network} has a proxy that cannot have backends of it.
 */
final class PlatformCondition implements ExecutionCondition {
	@Override
	public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
		return context.getElement()
				.filter(element -> !runsOn(element, Platform.CURRENT))
				.map(element -> ConditionEvaluationResult.disabled("Does not run on " + Platform.CURRENT))
				.orElse(ConditionEvaluationResult.enabled("Runs on " + Platform.CURRENT));
	}

	/**
	 * Returns whether what a journey or its class declares applies to a platform.
	 *
	 * @param element  the journey or its class
	 * @param platform the platform
	 */
	static boolean runsOn(@NotNull AnnotatedElement element, @NotNull Platform platform) {
		List<Platform> declared = AnnotationSupport.findAnnotation(element, Platforms.class)
				.map(platforms -> Arrays.asList(platforms.value()))
				.orElse(List.of(Platform.values()));
		boolean reached = AnnotationSupport.findAnnotation(element, Socialismus.class)
				.map(socialismus -> socialismus.network().runsOn(platform))
				.orElse(true);

		return declared.contains(platform) && reached;
	}
}
