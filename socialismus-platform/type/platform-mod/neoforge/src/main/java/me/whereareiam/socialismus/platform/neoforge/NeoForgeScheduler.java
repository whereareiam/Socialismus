package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Singleton;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.model.scheduler.RunnableTask;
import me.whereareiam.socialismus.platform.common.PlatformScheduler;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Runs tasks on a thread of Socialismus's own, since NeoForge has no scheduler; as on Paper and Velocity, every task
 * runs off the main thread.
 */
@Singleton
public class NeoForgeScheduler extends PlatformScheduler<Future<?>> {
	private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2, work -> {
		Thread thread = new Thread(work, "Socialismus Scheduler");
		thread.setDaemon(true);

		return thread;
	});

	@Override
	@NotNull
	protected Future<?> start(@NotNull RunnableTask runnableTask, boolean async) {
		return executor.submit(guarded(runnableTask));
	}

	@Override
	@NotNull
	protected Future<?> start(@NotNull DelayedRunnableTask runnableTask, boolean async) {
		return executor.schedule(guarded(runnableTask), runnableTask.getDelay(), TimeUnit.MILLISECONDS);
	}

	@Override
	@NotNull
	protected Future<?> start(@NotNull PeriodicalRunnableTask runnableTask, boolean async) {
		return executor.scheduleAtFixedRate(guarded(runnableTask), runnableTask.getDelay(), runnableTask.getPeriod(), TimeUnit.MILLISECONDS);
	}

	@Override
	protected void stop(@NotNull Future<?> task) {
		task.cancel(false);
	}

	// An executor drops a task that fails, and never repeats it, without a word.
	private static Runnable guarded(RunnableTask task) {
		return () -> {
			try {
				task.getRunnable().run();
			} catch (RuntimeException failure) {
				Logger.severe(failure, "A scheduled task failed");
			}
		};
	}
}
