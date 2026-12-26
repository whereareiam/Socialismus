package me.whereareiam.socialismus.event.chat;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.socialismus.event.base.CancellableEvent;
import me.whereareiam.socialismus.event.base.Event;
import me.whereareiam.socialismus.event.base.SynchronousEvent;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import org.jetbrains.annotations.NotNull;

/**
 * Fired on the sender's server when a message reaches nobody but its sender and {@code notifications.nobody} is about
 * to hold it back. Cancelling it lets the message go out to its sender after all, without the notice, because
 * something other than a player takes it, such as a module that answers questions:
 *
 * <pre>{@code
 * @SocialisticEvent
 * public void onHeldBack(ChatHeldBackEvent event) {
 *     if (answers.has(event.getChatMessage())) event.setCancelled(true);
 * }
 * }</pre>
 */
@Getter
@Setter
@ToString
public class ChatHeldBackEvent implements Event, CancellableEvent, SynchronousEvent {
	/**
	 * The message, its chat chosen and its sender the only recipient.
	 */
	private final @NotNull ChatMessage chatMessage;

	/**
	 * Whether the message goes out to its sender instead of being held back.
	 */
	private boolean cancelled;

	public ChatHeldBackEvent(@NotNull ChatMessage chatMessage) {
		this.chatMessage = chatMessage;
	}
}
