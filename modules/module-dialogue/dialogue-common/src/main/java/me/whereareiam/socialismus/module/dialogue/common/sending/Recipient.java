package me.whereareiam.socialismus.module.dialogue.common.sending;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Whom a player writes to, as that player sees them: online, or away, which someone hidden from them is too.
 */
@Getter
@RequiredArgsConstructor
public final class Recipient {
	/**
	 * Who they are, by their current name.
	 */
	private final @NotNull Participant participant;

	/**
	 * The player, {@code null} when they are away or hidden.
	 */
	private final @Nullable SocialismusPlayer player;

	/**
	 * Whether they are online but hidden from the one who writes.
	 */
	private final boolean hidden;

	/**
	 * Returns whether they are not online, as far as the one who writes may know.
	 */
	public boolean isAway() {
		return player == null;
	}

	/**
	 * Returns their name.
	 */
	public @NotNull String getName() {
		return participant.getName();
	}
}
