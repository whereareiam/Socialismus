package me.whereareiam.socialismus.module.roomster.api;

import me.whereareiam.socialismus.module.roomster.api.model.RolePlace;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The roles of the rooms: those of {@code roles.yml} and those other modules add. A role of {@code roles.yml}
 * replaces an added one of the same id.
 *
 * <pre>{@code
 * roles.add(new RoomRole("bridger:guest", "Guest", List.of("roomster:write")), RolePlace.below("member"));
 * }</pre>
 */
public interface RoomRoles {
	/**
	 * Adds a role, in place of one added under the same id. A module takes it back when it stops.
	 *
	 * @param role  the role
	 * @param place where it stands among the others; the lowest place when the role it names is missing
	 */
	void add(@NotNull RoomRole role, @NotNull RolePlace place);

	/**
	 * Takes an added role away. Its members count as members of the {@linkplain #standard() standard role} until it is back.
	 *
	 * @param id the role's id
	 */
	void remove(@NotNull String id);

	/**
	 * Returns every role.
	 *
	 * @return the roles, the highest first, which is always the owner's
	 */
	@NotNull List<RoomRole> all();

	/**
	 * Finds a role.
	 *
	 * @param id the role's id
	 * @return the role, empty when nobody defines it
	 */
	@NotNull Optional<RoomRole> find(@NotNull String id);

	/**
	 * Returns the role new members get: the last one of {@code roles.yml}.
	 *
	 * @return the role
	 */
	@NotNull RoomRole standard();

	/**
	 * Returns the role a member has.
	 *
	 * @param member the member
	 * @return the role, the {@linkplain #standard() standard one} when nobody defines theirs anymore
	 */
	@NotNull RoomRole of(@NotNull RoomMember member);

	/**
	 * Compares the roles of two members.
	 *
	 * @param member the member
	 * @param other  the other member
	 * @return whether the member's role is higher than the other's
	 */
	boolean outranks(@NotNull RoomMember member, @NotNull RoomMember other);
}
