package me.whereareiam.socialismus.module.roomster.api.type;

/**
 * Who finds a room and may join it.
 */
public enum RoomVisibility {
	/**
	 * Only its members know of the room, and players join by invite.
	 */
	PRIVATE,
	/**
	 * Everyone sees the room in the list and may join it.
	 */
	PUBLIC
}
