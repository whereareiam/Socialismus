package me.whereareiam.socialismus.module.roomster.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Completes the names of rooms, members and roles, only those the player may know of.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomSuggestions {
	/**
	 * The rooms the player is in.
	 */
	public static final String OWN = "roomsterOwn";
	/**
	 * The rooms the player may join: public ones and those they are invited to.
	 */
	public static final String JOINABLE = "roomsterJoinable";
	/**
	 * The members of the player's current room.
	 */
	public static final String MEMBERS = "roomsterMembers";
	/**
	 * The roles a member may be given.
	 */
	public static final String ROLES = "roomsterRoles";

	private final Rooms rooms;
	private final RoomRoles roles;
	private final Preferences preferences;
	private final Admissions admissions;

	@Suggestions(OWN)
	public Collection<String> own(@NotNull CommandContext<SocialismusSender> context) {
		return player(context)
				.map(player -> rooms.of(player.getUniqueId()).stream().map(Room::getName).toList())
				.orElse(List.of());
	}

	@Suggestions(JOINABLE)
	public Collection<String> joinable(@NotNull CommandContext<SocialismusSender> context) {
		return player(context)
				.map(player -> rooms.all().stream().filter(room -> mayJoin(player, room)).map(Room::getName).toList())
				.orElse(List.of());
	}

	@Suggestions(MEMBERS)
	public Collection<String> members(@NotNull CommandContext<SocialismusSender> context) {
		return player(context)
				.flatMap(player -> preferences.current(player.getUniqueId()))
				.map(room -> rooms.members(room).stream().map(RoomMember::getName).toList())
				.orElse(List.of());
	}

	@Suggestions(ROLES)
	public Collection<String> roles(@NotNull CommandContext<SocialismusSender> context) {
		return roles.all().stream().skip(1).map(RoomRole::getId).toList();
	}

	private boolean mayJoin(SocialismusPlayer player, Room room) {
		if (rooms.member(room.getId(), player.getUniqueId()).isPresent()) return false;

		return room.getVisibility() == RoomVisibility.PUBLIC || admissions.invite(room.getId(), player.getUniqueId()).isPresent();
	}

	private static Optional<SocialismusPlayer> player(CommandContext<SocialismusSender> context) {
		return context.sender() instanceof SocialismusPlayer player ? Optional.of(player) : Optional.empty();
	}
}
