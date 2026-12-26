package me.whereareiam.socialismus.module.roomster.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.event.base.Event;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import org.jetbrains.annotations.NotNull;

/**
 * Told on the server a room was made on, once it exists.
 */
@Getter
@ToString
@RequiredArgsConstructor
public class RoomCreatedEvent implements Event {
	/**
	 * The room.
	 */
	private final @NotNull Room room;
}
