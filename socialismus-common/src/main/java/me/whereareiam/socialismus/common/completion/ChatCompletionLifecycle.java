package me.whereareiam.socialismus.common.completion;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.type.PlatformType;
import org.jetbrains.annotations.NotNull;

/**
 * Offers chat completions while Socialismus handles players: as they join, after a reload and every few seconds, since
 * what a player may write changes with their permissions and with who is online. A proxy's players get none.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ChatCompletionLifecycle implements RuntimeLifecycle {
	private static final String TASKS = "chat-completions";
	private static final long REFRESH_MILLIS = 5_000;

	private final DefaultChatCompletions completions;
	private final EventManager eventManager;
	private final Scheduler scheduler;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.CONNECTIONS;
	}

	@Override
	public void initialize() {
		if (!PlatformType.isGameServer()) return;

		eventManager.register(completions);
		scheduler.schedule(PeriodicalRunnableTask.builder()
				.module(TASKS)
				.delay(REFRESH_MILLIS)
				.period(REFRESH_MILLIS)
				.runnable(completions::refresh)
				.build());
	}

	@Override
	public void shutdown() {
		if (!PlatformType.isGameServer()) return;

		scheduler.cancelByModule(TASKS);
		eventManager.unregister(completions);
		completions.clear();
	}
}
