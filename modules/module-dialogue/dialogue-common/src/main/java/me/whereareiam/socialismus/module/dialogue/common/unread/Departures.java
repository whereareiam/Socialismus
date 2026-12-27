package me.whereareiam.socialismus.module.dialogue.common.unread;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.UUID;

/**
 * Tells a player who joined from one who came over from another server of the network. A server notes who leaves it, for
 * a moment; the server they are on next finds the note of another one.
 */
@Singleton
public class Departures implements EventListener {
	static final StoreKey<UUID, UUID> STORE = StoreKey.of("dialogue:departures", UUID.class, UUID.class).replicated();
	/**
	 * How long a switch may take.
	 */
	private static final Duration SWITCH = Duration.ofSeconds(10);

	private final UUID thisServer = UUID.randomUUID();
	private final Store<UUID, UUID> leftFrom;
	private final ChatOwnershipService ownership;
	private final Provider<DialogueSettings> settings;

	@Inject
	public Departures(@NotNull Stores stores, @NotNull ChatOwnershipService ownership, @NotNull Provider<DialogueSettings> settings) {
		this.leftFrom = stores.of(STORE);
		this.ownership = ownership;
		this.settings = settings;
	}

	@SocialisticEvent
	public void onPlayerRemoved(SocialismusPlayerRemovedEvent event) {
		if (!ownership.handles(event.getPlayer())) return;

		Duration delay = settings.get().getMessaging().getOffline().getSummaryDelay();
		leftFrom.put(event.getPlayer().getUniqueId(), thisServer, SWITCH.plus(delay));
	}

	/**
	 * Returns whether a player who just appeared here was on another server a moment ago.
	 *
	 * @param player the player
	 * @return whether they switched instead of joining
	 */
	public boolean switched(@NotNull SocialismusPlayer player) {
		return leftFrom.get(player.getUniqueId()).filter(server -> !server.equals(thisServer)).isPresent();
	}
}
