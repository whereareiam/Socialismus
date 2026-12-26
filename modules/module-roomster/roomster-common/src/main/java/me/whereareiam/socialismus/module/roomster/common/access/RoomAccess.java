package me.whereareiam.socialismus.module.roomster.common.access;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.room.RoomDirectory;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Finds the rooms players name and says what they may do there, telling them when it is refused.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class RoomAccess {
	private final RoomDirectory directory;
	private final RoomRoles roles;
	private final RoomRights rights;
	private final RoomsterConditions conditions;
	private final Preferences preferences;
	private final Admissions admissions;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	/**
	 * Finds the room a player names, or their current one, when they may know of it.
	 *
	 * @param player the player, who is told when there is none
	 * @param name   the room's name, {@code null} for the current one
	 * @return the player in the room, empty when there is none for them
	 */
	public Optional<RoomActor> enter(SocialismusPlayer player, @Nullable String name) {
		if (name == null) {
			Optional<Room> current = preferences.current(player.getUniqueId());
			if (current.isEmpty()) player.send(messages.rooms().none(commands.line(RoomsterCommands.LIST)));

			return current.map(room -> actor(player, room));
		}

		Optional<RoomActor> found = directory.find(name).map(room -> actor(player, room)).filter(this::knows);
		if (found.isEmpty()) player.send(messages.rooms().unknown(name));

		return found;
	}

	/**
	 * Finds a room the player is a member of.
	 *
	 * @param player the player, who is told when they are not
	 * @param name   the room's name, {@code null} for the current one
	 * @return the player in the room, empty when they are not its member
	 */
	public Optional<RoomActor> member(SocialismusPlayer player, @Nullable String name) {
		Optional<RoomActor> actor = enter(player, name);
		if (actor.isPresent() && actor.get().member() == null) {
			player.send(messages.entry().notInRoom(actor.get().room().getName()));
			return Optional.empty();
		}

		return actor;
	}

	/**
	 * Finds a room the player has a right in.
	 *
	 * @param player the player, who is told when they do not
	 * @param name   the room's name, {@code null} for the current one
	 * @param right  the right
	 * @return the player in the room, empty when they may not do it there
	 */
	public Optional<RoomActor> with(SocialismusPlayer player, @Nullable String name, RoomRight right) {
		Optional<RoomActor> actor = enter(player, name);
		if (actor.isPresent() && !holds(actor.get(), right)) {
			player.send(messages.rooms().refused(actor.get().room().getName()));
			return Optional.empty();
		}

		return actor;
	}

	/**
	 * Finds a member by name whom the player may act on, which are those of a lower role; never the owner.
	 *
	 * @param actor who acts, and is told when there is none
	 * @param name  the member's name
	 * @return the member, empty when there is none the player may act on
	 */
	public Optional<RoomMember> target(RoomActor actor, String name) {
		Optional<RoomMember> member = named(actor.room(), name);
		if (member.isEmpty()) {
			actor.player().send(messages.members().notInRoom(name, actor.room().getName()));
			return member;
		}

		if (mayActOn(actor, member.get())) return member;

		actor.player().send(messages.members().higher());

		return Optional.empty();
	}

	/**
	 * Finds a member by name.
	 *
	 * @param room the room
	 * @param name the member's name, ignoring case
	 * @return the member, empty when nobody of that name is in the room
	 */
	public Optional<RoomMember> named(Room room, String name) {
		return directory.members(room.getId()).stream().filter(member -> member.getName().equalsIgnoreCase(name)).findFirst();
	}

	/**
	 * Tells whether a player may act on a member.
	 *
	 * @param actor  who acts
	 * @param target the member
	 * @return whether the member's role is lower, or the player manages the room and the member does not own it
	 */
	public boolean mayActOn(RoomActor actor, RoomMember target) {
		if (target.getRole().equals(RoomRole.OWNER)) return false;

		return actor.manages() || actor.member() != null && roles.outranks(actor.member(), target);
	}

	private boolean holds(RoomActor actor, RoomRight right) {
		return actor.manages() || actor.member() != null && rights.holds(actor.member(), right);
	}

	private boolean knows(RoomActor actor) {
		return actor.room().getVisibility() == RoomVisibility.PUBLIC
				|| actor.member() != null
				|| actor.manages()
				|| admissions.invite(actor.room().getId(), actor.player().getUniqueId()).isPresent();
	}

	private RoomActor actor(SocialismusPlayer player, Room room) {
		return new RoomActor(
				player,
				room,
				directory.member(room.getId(), player.getUniqueId()).orElse(null),
				conditions.manages(player)
		);
	}
}
