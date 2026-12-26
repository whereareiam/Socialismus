package me.whereareiam.socialismus.event.chat;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.event.base.Event;
import me.whereareiam.socialismus.event.base.SynchronousEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import org.jetbrains.annotations.NotNull;

/**
 * Fired once a chat message went out to its readers on this server, unlike {@link ChatBroadcastEvent}, which is fired
 * before. What has to follow the message, such as a reply to it, starts here:
 *
 * <pre>{@code
 * @SocialisticEvent
 * public void onDelivered(ChatDeliveredEvent event) {
 *     scheduler.schedule(replyTo(event.getChatMessage()));
 * }
 * }</pre>
 *
 * <p>A message another plugin cancels at the last moment is never delivered. Where the server sends the lines itself,
 * as Paper does, and Spigot for a line another plugin worded, the event comes right before the last of them, so
 * schedule what follows instead of sending it from the listener.</p>
 */
@Getter
@ToString
@RequiredArgsConstructor
public class ChatDeliveredEvent implements Event, SynchronousEvent {
	/**
	 * The message that went out.
	 */
	private final @NotNull FormattedChatMessage chatMessage;
}
