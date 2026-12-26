package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;

import java.time.Instant;
import java.util.UUID;

/**
 * A chat room a player made. Who is in it is asked of {@link me.whereareiam.socialismus.module.roomster.api.Rooms}.
 */
@Getter
@With
@Builder
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Room {
	/**
	 * The capacity of a room any number of players may join.
	 */
	public static final int UNLIMITED = -1;

	/**
	 * The room's id, which it keeps when it is renamed.
	 */
	private UUID id;
	/**
	 * The room's name, unique among the rooms regardless of case.
	 */
	private String name;
	/**
	 * The unique id of the member the room belongs to.
	 */
	private UUID owner;
	/**
	 * Who finds the room and may join it.
	 */
	private RoomVisibility visibility;
	/**
	 * How many members the room may have, {@link #UNLIMITED} for any number. It follows the limits of the owner, as
	 * they were when the owner was last seen.
	 */
	private int capacity;
	/**
	 * When the room was made.
	 */
	private Instant created;
}
