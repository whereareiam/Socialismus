package me.whereareiam.socialismus.module.roomster.api;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.resource.ResourceKey;

/**
 * What Roomster offers other modules. A module that depends on {@code roomster} finds it in Socialismus's resources:
 *
 * <pre>{@code
 * RoomRoles roles = resources.get(RoomsterResources.ROLES).orElseThrow();
 * roles.add(new RoomRole("bridger:guest", "Guest", List.of("roomster:write")), RolePlace.below("member"));
 * }</pre>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoomsterResources {
	/**
	 * The rooms and who is in them.
	 */
	public static final ResourceKey<Rooms> ROOMS = ResourceKey.create("roomster", "rooms", Rooms.class);

	/**
	 * The roles of the rooms.
	 */
	public static final ResourceKey<RoomRoles> ROLES = ResourceKey.create("roomster", "roles", RoomRoles.class);

	/**
	 * The rights the roles give.
	 */
	public static final ResourceKey<RoomRights> RIGHTS = ResourceKey.create("roomster", "rights", RoomRights.class);

	/**
	 * What players do with rooms.
	 */
	public static final ResourceKey<RoomActions> ACTIONS = ResourceKey.create("roomster", "actions", RoomActions.class);
}
