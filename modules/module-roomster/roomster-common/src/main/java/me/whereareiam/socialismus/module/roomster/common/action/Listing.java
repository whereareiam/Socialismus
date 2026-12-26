package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.access.RoomAccess;
import me.whereareiam.socialismus.module.roomster.common.access.RoomActor;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.member.RoomInvite;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Shows players the rooms and who is in them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
final class Listing {
	private final Rooms rooms;
	private final RoomRoles roles;
	private final RoomAccess access;
	private final Admissions admissions;
	private final Preferences preferences;
	private final PlayerRegistry players;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	void rooms(SocialismusPlayer player) {
		UUID id = player.getUniqueId();
		List<Room> own = rooms.of(id);
		Optional<UUID> current = preferences.current(id).map(Room::getId);
		Map<UUID, RoomInvite> invites = admissions.invitesOf(id).stream().collect(Collectors.toMap(RoomInvite::room, invite -> invite));

		List<Message> entries = new ArrayList<>();
		for (Room room : own) entries.add(own(room, current.filter(room.getId()::equals).isPresent()));
		rooms.all().stream()
				.filter(room -> !own.contains(room))
				.flatMap(room -> joinable(room, invites.get(room.getId())).stream())
				.forEach(entries::add);

		player.send(entries.isEmpty()
				? messages.listing().noRooms(commands.line(RoomsterCommands.CREATE))
				: messages.listing().rooms(lines(entries)));
	}

	void members(SocialismusPlayer player, @Nullable String name) {
		access.enter(player, name).map(RoomActor::room).ifPresent(room -> {
			Set<UUID> online = players.getKnownPlayers().stream()
					.filter(player::canSee)
					.map(SocialismusPlayer::getUniqueId)
					.collect(Collectors.toSet());
			List<Message> entries = rooms.members(room).stream().map(member -> member(member, online)).toList();

			player.send(messages.listing().members(room.getName(), lines(entries)));
		});
	}

	private Message own(Room room, boolean current) {
		if (current) return messages.listing().current(room.getName(), count(room));

		return messages.listing().joined(room.getName(), count(room), commands.button(messages.listing().use(), RoomsterCommands.USE, room.getName()));
	}

	private Optional<Message> joinable(Room room, @Nullable RoomInvite invite) {
		if (invite != null) return Optional.of(messages.listing().invited(room.getName(), invite.name(), join(room)));
		if (room.getVisibility() != RoomVisibility.PUBLIC) return Optional.empty();

		return Optional.of(messages.listing().open(room.getName(), count(room), join(room)));
	}

	private Message member(RoomMember member, Set<UUID> online) {
		String role = roles.of(member).getName();
		if (online.contains(member.getPlayer())) return messages.listing().online(member.getName(), role);

		return messages.listing().offline(member.getName(), role);
	}

	private Value join(Room room) {
		return commands.button(messages.invites().join(), RoomsterCommands.JOIN, room.getName());
	}

	private long count(Room room) {
		return rooms.members(room).size();
	}

	private static Value lines(List<Message> entries) {
		List<Value> lines = new ArrayList<>();
		for (Message entry : entries) {
			if (!lines.isEmpty()) lines.add(Value.text("\n"));
			lines.add(Value.nested(entry));
		}

		return Value.joined(lines);
	}
}
