package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;

import java.time.Instant;
import java.util.UUID;

/**
 * A player in a room, online or not.
 */
@Getter
@With
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class RoomMember {
	/**
	 * The room's id.
	 */
	private UUID room;
	/**
	 * The player's unique id.
	 */
	private UUID player;
	/**
	 * The player's name, as it was when they joined.
	 */
	private String name;
	/**
	 * The id of the member's role, {@link RoomRole#OWNER} for the owner. A role nobody defines anymore counts as the role new members get.
	 */
	private String role;
	/**
	 * When the player joined.
	 */
	private Instant joined;
}
