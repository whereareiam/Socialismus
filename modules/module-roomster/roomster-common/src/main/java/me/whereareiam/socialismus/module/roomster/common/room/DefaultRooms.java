package me.whereareiam.socialismus.module.roomster.common.room;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.event.RoomCreatedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomDeletedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomJoinedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomLeftEvent;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.RoomsterStores;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Changes the rooms in Roomster's stores. The changes of this server go one after another.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultRooms implements Rooms {
	private final Stores stores;
	private final RoomDirectory directory;
	private final RoomRoles roles;
	private final Capacity capacity;
	private final Admissions admissions;
	private final EventManager events;
	private final Clock clock;

	@Override
	public @NotNull Optional<Room> find(@NotNull UUID id) {
		return directory.find(id);
	}

	@Override
	public @NotNull Optional<Room> find(@NotNull String name) {
		return directory.find(name);
	}

	@Override
	public @NotNull List<Room> all() {
		return directory.all();
	}

	@Override
	public @NotNull List<Room> of(@NotNull UUID player) {
		return directory.of(player);
	}

	@Override
	public @NotNull List<RoomMember> members(@NotNull Room room) {
		List<String> order = roles.all().stream().map(RoomRole::getId).toList();

		return directory.members(room.getId()).stream()
				.sorted(Comparator.comparingInt(member -> order.indexOf(roles.of(member).getId())))
				.toList();
	}

	@Override
	public @NotNull Optional<RoomMember> member(@NotNull UUID room, @NotNull UUID player) {
		return directory.member(room, player);
	}

	@Override
	public synchronized @NotNull Optional<Room> create(@NotNull String name, @NotNull RoomVisibility visibility, @NotNull SocialismusPlayer owner) {
		if (directory.find(name).isPresent()) return Optional.empty();

		Room room = Room.builder()
				.id(UUID.randomUUID())
				.name(name)
				.owner(owner.getUniqueId())
				.visibility(visibility)
				.capacity(capacity.of(owner))
				.created(clock.instant())
				.build();
		put(room);
		put(new RoomMember(room.getId(), owner.getUniqueId(), owner.getUsername(), RoomRole.OWNER, clock.instant()));
		events.call(new RoomCreatedEvent(room));

		return Optional.of(room);
	}

	@Override
	public synchronized boolean rename(@NotNull Room room, @NotNull String name) {
		boolean taken = directory.find(name).filter(other -> !other.getId().equals(room.getId())).isPresent();
		if (taken) return false;

		return change(room, current -> current.withName(name));
	}

	@Override
	public synchronized boolean show(@NotNull Room room, @NotNull RoomVisibility visibility) {
		return change(room, current -> current.withVisibility(visibility));
	}

	@Override
	public synchronized boolean transfer(@NotNull Room room, @NotNull UUID player) {
		Optional<RoomMember> next = directory.member(room.getId(), player);
		Optional<Room> current = directory.find(room.getId());
		if (next.isEmpty() || current.isEmpty() || current.get().getOwner().equals(player)) return false;

		directory.member(room.getId(), current.get().getOwner()).ifPresent(before -> put(before.withRole(belowOwner())));
		put(next.get().withRole(RoomRole.OWNER));
		put(capacity.refreshed(current.get().withOwner(player)));

		return true;
	}

	@Override
	public synchronized boolean delete(@NotNull Room room) {
		if (directory.find(room.getId()).isEmpty()) return false;

		stores.of(RoomsterStores.ROOMS).remove(room.getId());
		stores.of(RoomsterStores.ACTIVITY).remove(room.getId());
		directory.members(room.getId()).forEach(this::remove);
		admissions.forget(room.getId());
		events.call(new RoomDeletedEvent(room));

		return true;
	}

	@Override
	public synchronized boolean join(@NotNull Room room, @NotNull SocialismusPlayer player) {
		Optional<Room> current = directory.find(room.getId());
		if (current.isEmpty() || directory.member(room.getId(), player.getUniqueId()).isPresent()) return false;

		RoomMember member = new RoomMember(room.getId(), player.getUniqueId(), player.getUsername(), roles.standard().getId(), clock.instant());
		put(member);
		admissions.withdraw(room.getId(), player.getUniqueId());
		events.call(new RoomJoinedEvent(current.get(), member));

		return true;
	}

	@Override
	public synchronized boolean leave(@NotNull Room room, @NotNull UUID player) {
		Optional<Room> current = directory.find(room.getId());
		Optional<RoomMember> member = directory.member(room.getId(), player);
		if (current.isEmpty() || member.isEmpty()) return false;

		if (current.get().getOwner().equals(player)) heir(current.get()).ifPresent(heir -> transfer(current.get(), heir.getPlayer()));
		remove(member.get());
		events.call(new RoomLeftEvent(current.get(), member.get()));
		if (directory.members(room.getId()).isEmpty()) delete(room);

		return true;
	}

	@Override
	public synchronized boolean assign(@NotNull Room room, @NotNull UUID player, @NotNull String role) {
		if (role.equals(RoomRole.OWNER) || roles.find(role).isEmpty()) return false;

		Optional<RoomMember> member = directory.member(room.getId(), player);
		if (member.isEmpty() || member.get().getRole().equals(RoomRole.OWNER)) return false;

		put(member.get().withRole(role));

		return true;
	}

	private Optional<RoomMember> heir(Room room) {
		return members(room).stream().filter(member -> !member.getPlayer().equals(room.getOwner())).findFirst();
	}

	private String belowOwner() {
		return roles.all().stream()
				.map(RoomRole::getId)
				.filter(id -> !id.equals(RoomRole.OWNER))
				.findFirst()
				.orElse(roles.standard().getId());
	}

	private boolean change(Room room, UnaryOperator<Room> change) {
		Optional<Room> current = directory.find(room.getId());
		current.map(change).ifPresent(this::put);

		return current.isPresent();
	}

	private void put(Room room) {
		stores.of(RoomsterStores.ROOMS).put(room.getId(), room);
	}

	private void put(RoomMember member) {
		stores.of(RoomsterStores.MEMBERS).put(RoomsterStores.key(member.getRoom(), member.getPlayer()), member);
	}

	private void remove(RoomMember member) {
		stores.of(RoomsterStores.MEMBERS).remove(RoomsterStores.key(member.getRoom(), member.getPlayer()));
	}
}
