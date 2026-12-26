package me.whereareiam.socialismus.module.roomster.api;

import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * The rights roles give: Roomster's own and those other modules add. A role has a right when its list names it. As
 * long as {@code roles.yml} names an added right in no role, the {@linkplain RoomRight#getRoles() roles it was made for} have
 * it, so it works before an admin has looked at it.
 */
public interface RoomRights {
	/**
	 * Adds a right, in place of one added under the same id. A module takes it back when it stops.
	 *
	 * @param right the right
	 */
	void add(@NotNull RoomRight right);

	/**
	 * Takes an added right away.
	 *
	 * @param right the right
	 */
	void remove(@NotNull RoomRight right);

	/**
	 * Returns every right.
	 *
	 * @return Roomster's rights and those added
	 */
	@NotNull Collection<RoomRight> all();

	/**
	 * Tells whether a member may do something in their room.
	 *
	 * @param member the member
	 * @param right  the right
	 * @return whether their role gives it; always for the owner
	 */
	boolean holds(@NotNull RoomMember member, @NotNull RoomRight right);
}
