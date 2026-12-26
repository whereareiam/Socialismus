package me.whereareiam.socialismus.module.dialogue.api.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.type.DeliveryStatus;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

/**
 * A private message from one player to another, as it is delivered, sent to the other servers of the network and
 * kept in its conversation.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class Message implements Written {
	/**
	 * Private messages as a place where players write.
	 */
	public static final WritingPlace<Message> PLACE = WritingPlace.of("dialogue:private", Message.class).confidential();

	/**
	 * Unique identifier of the message, which a delivery confirmation names.
	 */
	private String id;

	/**
	 * The player who wrote the message.
	 */
	private SocialismusPlayer sender;

	/**
	 * The name of the player the message is for.
	 */
	private String recipientName;

	/**
	 * What the sender wrote, read with their style and as the {@linkplain Writings handlers} on their server left it.
	 */
	private Component content;

	/**
	 * When the message was sent.
	 */
	private Instant timestamp;

	/**
	 * How far the message got.
	 */
	private DeliveryStatus deliveryStatus;

	/**
	 * The identifier of the conversation the message belongs to.
	 */
	private String conversationId;

	/**
	 * Whether the sender reaches recipients who turned private messages off, as {@code control.toggle.bypass}
	 * decided on the sender's server, where the sender's conditions can be checked.
	 */
	private boolean bypassesToggle;

	/**
	 * Whether the sender cannot be ignored, as {@code control.ignore.exempt} decided on the sender's server.
	 */
	private boolean exemptFromIgnore;

	/**
	 * Whether the sender's messages are never shown to spies, as {@code moderation.spy.exempt} decided on the
	 * sender's server.
	 */
	private boolean hiddenFromSpies;

	/**
	 * What is recorded once the message was sent.
	 */
	@Builder.Default
	@Getter(AccessLevel.NONE)
	@Setter(AccessLevel.NONE)
	private Recordings recordings = new Recordings();

	@Override
	public @NotNull Recordings recordings() {
		return recordings;
	}
}
