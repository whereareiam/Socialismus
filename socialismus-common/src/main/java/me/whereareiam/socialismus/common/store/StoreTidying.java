package me.whereareiam.socialismus.common.store;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.service.Scheduler;
import org.jetbrains.annotations.NotNull;

/**
 * Tidies the stores up every few seconds while Socialismus runs, so listeners hear of a value that expired without
 * anyone reading it, and changes that may be forgotten free their memory.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class StoreTidying implements RuntimeLifecycle {
	private static final String TASKS = "stores";
	private static final long PERIOD_MILLIS = 5_000;

	private final DefaultStores stores;
	private final Scheduler scheduler;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.CONNECTIONS;
	}

	@Override
	public void initialize() {
		scheduler.schedule(PeriodicalRunnableTask.builder()
				.module(TASKS)
				.delay(PERIOD_MILLIS)
				.period(PERIOD_MILLIS)
				.runnable(stores::tidy)
				.build(), true);
	}

	@Override
	public void shutdown() {
		scheduler.cancelByModule(TASKS);
	}
}
