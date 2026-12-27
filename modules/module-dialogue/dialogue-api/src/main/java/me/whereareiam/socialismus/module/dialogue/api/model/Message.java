package me.whereareiam.socialismus.module.dialogue.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;
import net.kyori.adventure.text.Component;

import java.time.Instant;

/**
 * A private message as it is delivered, sent to other servers and kept for a recipient who is away. What the sender's
 * conditions allow it was decided where they wrote it and travels with it, since only that server can check them.
 *
 * <pre>{@code
 * Message message = Message.builder()
 *         .id("site-4711")
 *         .sender(new Participant(account, "Alice"))
 *         .recipient(bob)
 *         .content(Component.text("Are you there?"))
 *         .timestamp(Instant.now())
 *         .build();
 * }</pre>
 */
@Getter
@With
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Message {
	/**
	 * Unique identifier of the message.
	 */
	private String id;

	/**
	 * Who wrote the message.
	 */
	private Participant sender;

	/**
	 * Whom the message is for.
	 */
	private Participant recipient;

	/**
	 * What the sender wrote, as the recipient reads it.
	 */
	private Component content;

	/**
	 * When the message was sent.
	 */
	private Instant timestamp;

	/**
	 * Whether the message reaches a recipient who turned private messages off, {@code control.toggle.bypass}.
	 */
	private boolean bypassesToggle;

	/**
	 * Whether the message reaches a recipient who ignores its sender, {@code control.ignore.exempt}.
	 */
	private boolean exemptFromIgnore;

	/**
	 * Whether the message is never shown to staff, {@code spy.exempt}.
	 */
	private boolean hiddenFromSpies;

	/**
	 * Whether the recipient is online but hidden from the sender, such as by a vanish plugin. The message is treated as
	 * one to a player who is away, so the sender does not learn that they are online.
	 */
	private boolean recipientHidden;
}
