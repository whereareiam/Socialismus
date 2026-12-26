package me.whereareiam.socialismus.module.roomster.common.role;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.model.RolePlace;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The roles of {@code roles.yml} with those other modules added in their places.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultRoomRoles implements RoomRoles {
	private static final RoomRole OWNER = new RoomRole(RoomRole.OWNER, "Owner", List.of(RoomRole.EVERY_RIGHT));
	private static final RoomRole MEMBER = new RoomRole("member", "Member", List.of(RoomRight.WRITE.getId()));

	private final Provider<RolesConfig> config;
	private final Map<String, Added> added = Collections.synchronizedMap(new LinkedHashMap<>());

	@Override
	public void add(@NotNull RoomRole role, @NotNull RolePlace place) {
		added.put(role.getId(), new Added(role, place));
	}

	@Override
	public void remove(@NotNull String id) {
		added.remove(id);
	}

	@Override
	public @NotNull List<RoomRole> all() {
		List<RoomRole> roles = written();
		List<Added> others;
		synchronized (added) {
			others = List.copyOf(added.values());
		}
		for (Added other : others)
			if (indexOf(roles, other.role().getId()) < 0) roles.add(placeOf(roles, other.place()), other.role());

		return List.copyOf(roles);
	}

	@Override
	public @NotNull Optional<RoomRole> find(@NotNull String id) {
		return all().stream().filter(role -> role.getId().equals(id)).findFirst();
	}

	@Override
	public @NotNull RoomRole standard() {
		return written().getLast();
	}

	@Override
	public @NotNull RoomRole of(@NotNull RoomMember member) {
		return find(member.getRole()).orElseGet(this::standard);
	}

	@Override
	public boolean outranks(@NotNull RoomMember member, @NotNull RoomMember other) {
		List<RoomRole> roles = all();

		return indexOf(roles, of(member).getId()) < indexOf(roles, of(other).getId());
	}

	// The owner's role is always there and the highest, and there is always one for new members.
	private List<RoomRole> written() {
		List<RoomRole> roles = new ArrayList<>();
		for (RoomRole role : config.get().getRoles())
			if (role.getId() != null && !role.getId().equals(RoomRole.OWNER) && indexOf(roles, role.getId()) < 0) roles.add(role);
		if (roles.isEmpty()) roles.add(MEMBER);

		roles.addFirst(config.get().getRoles().stream().filter(role -> RoomRole.OWNER.equals(role.getId())).findFirst().orElse(OWNER));

		return roles;
	}

	private static int placeOf(List<RoomRole> roles, RolePlace place) {
		int other = indexOf(roles, place.getRole());
		if (other < 0) return roles.size();

		return Math.max(1, place.isAbove() ? other : other + 1);
	}

	private static int indexOf(List<RoomRole> roles, String id) {
		for (int index = 0; index < roles.size(); index++)
			if (roles.get(index).getId().equals(id)) return index;

		return -1;
	}

	private record Added(RoomRole role, RolePlace place) {
	}
}
