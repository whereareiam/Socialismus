package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * One thing a role lets a member do. Roomster's own rights are the constants here; another module adds its own
 * through {@link me.whereareiam.socialismus.module.roomster.api.RoomRights} and asks for it where it matters:
 *
 * <pre>{@code
 * RoomRight link = RoomRight.of("bridger:link", "moderator");
 * rights.add(link);
 *
 * if (rights.holds(member, link)) connect(room);
 * }</pre>
 */
@Getter
@ToString
@EqualsAndHashCode(of = "id")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoomRight {
	private static final Pattern ID = Pattern.compile("[a-z0-9-]+:[a-z0-9-]+");

	/**
	 * Writing in the room.
	 */
	public static final RoomRight WRITE = of("roomster:write", "moderator", "member");
	/**
	 * Inviting players.
	 */
	public static final RoomRight INVITE = of("roomster:invite", "moderator");
	/**
	 * Removing members of a lower role.
	 */
	public static final RoomRight KICK = of("roomster:kick", "moderator");
	/**
	 * Keeping players out of the room, and letting them back in.
	 */
	public static final RoomRight BAN = of("roomster:ban", "moderator");
	/**
	 * Giving members of a lower role another role below one's own.
	 */
	public static final RoomRight ROLE = of("roomster:role");
	/**
	 * Renaming the room.
	 */
	public static final RoomRight RENAME = of("roomster:rename");
	/**
	 * Making the room public or private.
	 */
	public static final RoomRight VISIBILITY = of("roomster:visibility");
	/**
	 * Deleting the room.
	 */
	public static final RoomRight DELETE = of("roomster:delete");

	/**
	 * The right's id: its module and its name, such as {@code roomster:invite}, as {@code roles.yml} names it.
	 */
	private final @NotNull String id;
	/**
	 * The ids of the roles that have the right as long as {@code roles.yml} names it in no role.
	 */
	private final @NotNull Set<String> roles;

	/**
	 * Names a right.
	 *
	 * @param id    its module and its name, such as {@code bridger:link}
	 * @param roles the ids of the roles that have it until an admin names it in {@code roles.yml}; the owner always
	 *              has it
	 * @return the right
	 * @throws IllegalArgumentException when the id is not lowercase {@code module:name}
	 */
	public static @NotNull RoomRight of(@NotNull String id, @NotNull String... roles) {
		if (!ID.matcher(id).matches())
			throw new IllegalArgumentException("A right's id is its module and its name in lower case, such as bridger:link, not " + id);

		return new RoomRight(id, Set.of(roles));
	}
}
