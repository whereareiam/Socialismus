package me.whereareiam.socialismus.module.roomster.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.event.base.Event;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import org.jetbrains.annotations.NotNull;

/**
 * Told on the server a room was deleted on, once it is gone, also when its last member left.
 */
@Getter
@ToString
@RequiredArgsConstructor
public class RoomDeletedEvent implements Event {
	/**
	 * The room.
	 */
	private final @NotNull Room room;
}
