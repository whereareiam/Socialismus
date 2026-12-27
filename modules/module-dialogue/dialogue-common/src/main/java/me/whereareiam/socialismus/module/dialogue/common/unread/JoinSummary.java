package me.whereareiam.socialismus.module.dialogue.common.unread;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shows players who wrote to them while they were away, shortly after they join.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class JoinSummary implements EventListener {
	private final PlayerRegistry players;
	private final ChatOwnershipService ownership;
	private final Departures departures;
	private final UnreadMessages unread;
	private final UnreadSummary summary;
	private final ProviderCalls calls;
	private final Scheduler scheduler;
	private final Provider<DialogueSettings> settings;
	/**
	 * The latest join of each player who is to be told, so one who leaves and comes back in the meantime is told once.
	 */
	private final Map<UUID, UUID> joins = new ConcurrentHashMap<>();

	@SocialisticEvent
	public void onPlayerAdded(SocialismusPlayerAddedEvent event) {
		UUID player = event.getPlayer().getUniqueId();
		UUID join = UUID.randomUUID();
		joins.put(player, join);

		scheduler.schedule(DelayedRunnableTask.builder()
				.module("dialogue")
				.delay(settings.get().getMessaging().getOffline().getSummaryDelay().toMillis())
				.runnable(() -> {
					if (joins.remove(player, join)) players.getPlayerData(player).ifPresent(this::greet);
				})
				.build(), true);
	}

	// Where a proxy and a server both host the player, the one that handles their chat tells them, and only on their
	// first server.
	private void greet(SocialismusPlayer player) {
		if (!ownership.handles(player) || departures.switched(player)) return;

		calls.ask(player, () -> unread.of(player), waiting -> {
			if (!waiting.isEmpty()) player.send(summary.onJoin(waiting));
		});
	}
}
