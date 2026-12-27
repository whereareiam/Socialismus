package me.whereareiam.socialismus.module.dialogue.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * What a player of this server writes to someone, on its way through the {@linkplain Writings handlers} before a
 * {@link Message} is made of it.
 */
@Getter
@RequiredArgsConstructor
public class WrittenMessage implements Written {
	/**
	 * Private messages as a place where players write.
	 */
	public static final WritingPlace<WrittenMessage> PLACE = WritingPlace.of("dialogue:private", WrittenMessage.class).confidential();

	/**
	 * The player who writes.
	 */
	private final @NotNull SocialismusPlayer sender;

	/**
	 * Whom they write to.
	 */
	private final @NotNull Participant recipient;

	private final Recordings recordings = new Recordings();

	/**
	 * What they wrote, read with their style.
	 */
	@Setter
	private Component content;

	@Override
	public @NotNull Recordings recordings() {
		return recordings;
	}
}
