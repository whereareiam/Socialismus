package me.whereareiam.socialismus.integration.statistics;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.integration.statistics.error.LoggedErrors;
import me.whereareiam.socialismus.integration.statistics.error.StatisticsErrors;
import me.whereareiam.socialismus.integration.statistics.metric.ChatActivity;
import me.whereareiam.socialismus.integration.statistics.metric.StatisticsMetrics;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.statistica.Statistica;
import me.whereareiam.statistica.common.StatisticaBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Starts Socialismus's statistics once everything they describe runs, and stops them first, so the last submission
 * still describes the running server.
 * <p>
 * Statistics never keep Socialismus from running: when they cannot start, Socialismus logs why and carries on
 * without them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class StatisticsLifecycle implements RuntimeLifecycle {
	/** Socialismus's FastStats project. The token ships with every copy of Socialismus and is not a secret. */
	static final String FASTSTATS_TOKEN = "c588967ab0ab4339830e167b36e4bf09";

	private final @NotNull StatisticsPlatform platform;
	private final @NotNull StatisticsMetrics metrics;
	private final @NotNull StatisticsErrors errors;
	private final @NotNull ChatActivity activity;
	private @Nullable Statistica statistica;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.CONNECTIONS;
	}

	@Override
	public synchronized void initialize() {
		if (statistica != null) return;

		try {
			StatisticaBuilder<?> builder = platform.builder()
					.faststats(FASTSTATS_TOKEN)
					.errors(errors.policy());
			metrics.declare(builder);

			Statistica statistica = builder.build();
			statistica.start();

			activity.start();
			Logger.setErrorListener(new LoggedErrors(statistica.errors()));
			this.statistica = statistica;
		} catch (RuntimeException | LinkageError failure) {
			Logger.warn("Usage statistics are off: %s", failure);
		}
	}

	@Override
	public synchronized void shutdown() {
		if (statistica == null) return;

		Logger.setErrorListener(null);
		activity.stop();
		statistica.stop();
		statistica = null;
	}
}
