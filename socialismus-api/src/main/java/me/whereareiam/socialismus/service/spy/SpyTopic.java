package me.whereareiam.socialismus.service.spy;

import me.whereareiam.socialismus.model.attribute.AttributeKey;
import org.jetbrains.annotations.NotNull;

/**
 * What a chat message is to the staff who watch: the subject it belongs to and the part of it. A chat message without
 * one belongs to {@code chats}, as its chat; a module whose messages are something of their own sets it in a chat
 * worker, and Socialismus shows them to the staff who watch that subject:
 *
 * <pre>{@code
 * message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of("rooms", room.getName()));
 * }</pre>
 *
 * @param subject the id of the {@link SpySubject}
 * @param detail  the part of it, such as the room's name
 * @param hidden  whether staff never read the message, as Socialismus decides on the sender's server
 */
public record SpyTopic(@NotNull String subject, @NotNull String detail, boolean hidden) {
	/**
	 * The topic of a chat message, which goes with it to the other servers of a network.
	 */
	public static final AttributeKey<SpyTopic> ATTRIBUTE = AttributeKey.create("socialismus", "spy-topic", SpyTopic.class);

	/**
	 * Names the topic of a message.
	 *
	 * @param subject the subject's id
	 * @param detail  the part of it
	 * @return the topic
	 */
	public static @NotNull SpyTopic of(@NotNull String subject, @NotNull String detail) {
		return new SpyTopic(subject, detail, false);
	}

	/**
	 * Returns the topic with whether staff never read the message.
	 *
	 * @param hidden whether they never do
	 * @return the topic
	 */
	public @NotNull SpyTopic hidden(boolean hidden) {
		return new SpyTopic(subject, detail, hidden);
	}
}
