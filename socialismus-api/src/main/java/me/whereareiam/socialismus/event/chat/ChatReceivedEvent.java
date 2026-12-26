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
 * Fired when a player on this server writes in chat, before Socialismus chooses a chat for the message. Cancelling
 * it takes the message out of chat altogether: no chat is chosen, nobody receives it as chat, and the server's own
 * chat event is cancelled. A listener that cancels it handles the message itself.
 *
 * <p>This is how a module answers some messages itself:
 * <pre>{@code
 * @SocialisticEvent
 * public void onChat(ChatReceivedEvent event) {
 *     if (!isPinCode(event.getChatMessage())) return;
 *
 *     event.setCancelled(true);
 *     unlock(event.getChatMessage().getSender());
 * }
 * }</pre>
 *
 * <p>A module that lets players switch their chat to something else, such as a private conversation, uses
 * {@link me.whereareiam.socialismus.service.chat.focus.ChatFocus}, so a player's chat goes to one place at a time.
 *
 * <p>Messages {@linkplain me.whereareiam.socialismus.service.chat.ChatCoordinationService#relay relayed} from
 * elsewhere, such as another server of a network, do not fire it.
 */
@Getter
@Setter
@ToString
public class ChatReceivedEvent implements Event, CancellableEvent, SynchronousEvent {
	/**
	 * The message as the player wrote it, before a chat is chosen.
	 */
	private final @NotNull ChatMessage chatMessage;

	/**
	 * Whether the message is taken out of chat.
	 */
	private boolean cancelled;

	public ChatReceivedEvent(@NotNull ChatMessage chatMessage) {
		this.chatMessage = chatMessage;
	}
}
