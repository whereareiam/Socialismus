package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.model.player.AbsentPlayer;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.NotNull;

/**
 * Who participants are now: the name they have today, whatever they were called when something was kept about them, and
 * the player behind them. Remembers everyone who joins, so they can be written to while they are away.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Participants implements EventListener {
	private final CurrentMessaging messaging;
	private final PlayerRegistry players;

	/**
	 * Remembers those who were online before Dialogue started.
	 */
	public void start() {
		players.getPlayers().forEach(this::remember);
	}

	@SocialisticEvent
	public void onPlayerAdded(SocialismusPlayerAddedEvent event) {
		remember(event.getPlayer());
	}

	/**
	 * Returns a participant under the name they have now.
	 *
	 * @param participant the participant, as they were kept
	 * @return them with their current name, or as they are when nothing newer is known
	 */
	public @NotNull Participant named(@NotNull Participant participant) {
		return players.findPlayer(participant.getUniqueId())
				.map(Participant::of)
				.or(() -> messaging.stores().participants().find(participant.getUniqueId()))
				.orElse(participant);
	}

	/**
	 * Returns the player behind a participant, for conditions about them.
	 *
	 * @param participant the participant
	 * @return the player, one who meets no condition when they are not online
	 */
	public @NotNull SocialismusPlayer player(@NotNull Participant participant) {
		return players.findPlayer(participant.getUniqueId())
				.orElseGet(() -> new AbsentPlayer(participant.getUniqueId(), participant.getName()));
	}

	private void remember(SocialismusPlayer player) {
		messaging.stores().participants().remember(Participant.of(player));
	}
}
