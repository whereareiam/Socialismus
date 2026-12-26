package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

/**
 * Where a role another module adds stands among the others: right above or below one of them. Nothing stands above the
 * owner.
 */
@Getter
@ToString
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class RolePlace {
	/**
	 * The id of the other role.
	 */
	private final @NotNull String role;
	/**
	 * Whether it stands above the other role, or else below it.
	 */
	private final boolean above;

	/**
	 * Right above another role.
	 *
	 * @param role the other role's id
	 * @return the place
	 */
	public static @NotNull RolePlace above(@NotNull String role) {
		return new RolePlace(role, true);
	}

	/**
	 * Right below another role.
	 *
	 * @param role the other role's id
	 * @return the place
	 */
	public static @NotNull RolePlace below(@NotNull String role) {
		return new RolePlace(role, false);
	}
}
