package me.whereareiam.socialismus.testing.environment;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Skips a journey that {@link JourneyParts} dealt to another part than the one of this run.
 */
final class JourneyPartCondition implements ExecutionCondition {
	private static final Map<Method, Integer> DEALT = JourneyParts.deal(Platform.CURRENT, JourneyParts.PARTS);

	@Override
	public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
		return context.getTestMethod()
				.map(DEALT::get)
				.filter(part -> part != JourneyParts.PART)
				.map(part -> ConditionEvaluationResult.disabled("Runs in part " + part + " of " + JourneyParts.PARTS))
				.orElse(ConditionEvaluationResult.enabled("Runs in part " + JourneyParts.PART + " of " + JourneyParts.PARTS));
	}
}
