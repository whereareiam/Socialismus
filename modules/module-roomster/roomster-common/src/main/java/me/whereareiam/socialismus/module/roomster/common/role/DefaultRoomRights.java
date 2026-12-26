package me.whereareiam.socialismus.module.roomster.common.role;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The rights: Roomster's own and those other modules added.
 */
@Singleton
public class DefaultRoomRights implements RoomRights {
	private final RoomRoles roles;
	private final Provider<RolesConfig> config;
	private final Map<String, RoomRight> rights = new ConcurrentHashMap<>();

	@Inject
	public DefaultRoomRights(@NotNull RoomRoles roles, @NotNull Provider<RolesConfig> config) {
		this.roles = roles;
		this.config = config;
		List.of(
				RoomRight.WRITE,
				RoomRight.INVITE,
				RoomRight.KICK,
				RoomRight.BAN,
				RoomRight.ROLE,
				RoomRight.RENAME,
				RoomRight.VISIBILITY,
				RoomRight.DELETE
		).forEach(this::add);
	}

	@Override
	public void add(@NotNull RoomRight right) {
		rights.put(right.getId(), right);
	}

	@Override
	public void remove(@NotNull RoomRight right) {
		rights.remove(right.getId());
	}

	@Override
	public @NotNull Collection<RoomRight> all() {
		return List.copyOf(rights.values());
	}

	@Override
	public boolean holds(@NotNull RoomMember member, @NotNull RoomRight right) {
		RoomRole role = roles.of(member);
		if (role.getId().equals(RoomRole.OWNER) || names(role, RoomRole.EVERY_RIGHT) || names(role, right.getId())) return true;

		return right.getRoles().contains(role.getId())
				&& config.get().getRoles().stream().noneMatch(written -> names(written, right.getId()));
	}

	private static boolean names(RoomRole role, String right) {
		return role.getRights() != null && role.getRights().contains(right);
	}
}
