package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Finds whom a player means by a name: someone online whom they may see, or else someone the message system knows.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Recipients {
	private final PlayerRegistry players;
	private final Participants participants;
	private final CurrentMessaging messaging;

	/**
	 * Finds a recipient by name.
	 *
	 * @param viewer the player who names them
	 * @param name   the name, in any casing
	 * @return the recipient, empty when nobody known has that name
	 */
	public @NotNull CompletableFuture<Optional<Recipient>> find(@NotNull SocialismusPlayer viewer, @NotNull String name) {
		Optional<SocialismusPlayer> online = players.findPlayer(name).filter(viewer::canSee);
		if (online.isPresent()) return CompletableFuture.completedFuture(online.map(Recipients::online));

		return messaging.provider().find(name).thenApply(found -> found.map(participant -> of(viewer, participant)));
	}

	/**
	 * Returns a participant as a recipient.
	 *
	 * @param viewer      the player who writes to them
	 * @param participant the participant
	 * @return the recipient, by their current name
	 */
	public @NotNull Recipient of(@NotNull SocialismusPlayer viewer, @NotNull Participant participant) {
		Optional<SocialismusPlayer> online = players.findPlayer(participant.getUniqueId());
		if (online.filter(viewer::canSee).isPresent()) return online(online.get());

		return new Recipient(participants.named(participant), null, online.isPresent());
	}

	private static Recipient online(SocialismusPlayer player) {
		return new Recipient(Participant.of(player), player, false);
	}
}
