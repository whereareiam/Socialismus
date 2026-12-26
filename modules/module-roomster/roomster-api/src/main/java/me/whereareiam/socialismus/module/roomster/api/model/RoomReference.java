package me.whereareiam.socialismus.module.roomster.api.model;

import me.whereareiam.socialismus.model.attribute.AttributeKey;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * The room a chat message is written in, carried by the message as its {@link #ATTRIBUTE} from the server it was
 * written on to every server that shows it.
 *
 * <pre>{@code
 * boolean inRoom = message.getAttribute(RoomReference.ATTRIBUTE).isPresent();
 * }</pre>
 *
 * @param room the room's id
 * @param name the room's name when the message was written
 */
public record RoomReference(@NotNull UUID room, @NotNull String name) {
	/**
	 * The room of a chat message.
	 */
	public static final AttributeKey<RoomReference> ATTRIBUTE = AttributeKey.create("roomster", "room", RoomReference.class);

	/**
	 * Refers to a room.
	 *
	 * @param room the room
	 * @return the reference
	 */
	public static @NotNull RoomReference to(@NotNull Room room) {
		return new RoomReference(room.getId(), room.getName());
	}
}
