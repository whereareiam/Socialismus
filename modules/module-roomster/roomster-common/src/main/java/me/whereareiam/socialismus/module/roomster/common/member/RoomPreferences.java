package me.whereareiam.socialismus.module.roomster.common.member;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/**
 * What a player chose for themselves.
 */
@With
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RoomPreferences {
	/**
	 * The preferences of a player who chose nothing.
	 */
	public static final RoomPreferences NONE = new RoomPreferences(null, false, Set.of());

	/**
	 * The id of the room they write to, {@code null} for the one they joined last.
	 */
	private @Nullable UUID current;
	/**
	 * Whether nobody may invite them.
	 */
	private boolean invitesOff;
	/**
	 * The ids of the rooms whose messages they do not see.
	 */
	private Set<UUID> muted = Set.of();
}
