package me.whereareiam.socialismus.module.roomster.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.event.base.Event;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import org.jetbrains.annotations.NotNull;

/**
 * Told on the server a player left a room on or was removed on, once they are no member anymore.
 */
@Getter
@ToString
@RequiredArgsConstructor
public class RoomLeftEvent implements Event {
	/**
	 * The room.
	 */
	private final @NotNull Room room;

	/**
	 * The member.
	 */
	private final @NotNull RoomMember member;
}
