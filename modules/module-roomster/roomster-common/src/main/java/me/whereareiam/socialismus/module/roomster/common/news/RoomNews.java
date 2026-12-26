package me.whereareiam.socialismus.module.roomster.common.news;

import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Something members of a room are told, wherever they are: every server tells those it hosts.
 *
 * @param kind       what happened
 * @param room       the room's name, for {@link Kind#RENAMED} the one before
 * @param actor      the name of who did it, empty when nobody did
 * @param subject    the unique id of whom it was done to, {@code null} when it is about the room
 * @param name       the name of whom it was done to, the room's new name, or empty
 * @param role       the name of the role given, or empty
 * @param recipients the unique ids of who is told
 */
public record RoomNews(
		@NotNull Kind kind,
		@NotNull String room,
		@NotNull String actor,
		@Nullable UUID subject,
		@NotNull String name,
		@NotNull String role,
		@NotNull Set<UUID> recipients
) {
	/**
	 * News about a room for its members.
	 *
	 * @param kind    what happened
	 * @param room    the room
	 * @param members the members who are told
	 * @return the news
	 */
	public static @NotNull RoomNews of(@NotNull Kind kind, @NotNull Room room, @NotNull List<RoomMember> members) {
		Set<UUID> recipients = members.stream().map(RoomMember::getPlayer).collect(Collectors.toUnmodifiableSet());

		return new RoomNews(kind, room.getName(), "", null, "", "", recipients);
	}

	/**
	 * These news with who did it.
	 *
	 * @param actor their name
	 * @return the news
	 */
	public @NotNull RoomNews by(@NotNull String actor) {
		return new RoomNews(kind, room, actor, subject, name, role, recipients);
	}

	/**
	 * These news for one more player.
	 *
	 * @param player their unique id
	 * @return the news
	 */
	public @NotNull RoomNews telling(@NotNull UUID player) {
		Set<UUID> told = new HashSet<>(recipients);
		told.add(player);

		return new RoomNews(kind, room, actor, subject, name, role, told);
	}

	/**
	 * These news about a player, who is told too.
	 *
	 * @param subject their unique id
	 * @param name    their name
	 * @return the news
	 */
	public @NotNull RoomNews about(@NotNull UUID subject, @NotNull String name) {
		return new RoomNews(kind, room, actor, subject, name, role, recipients).telling(subject);
	}

	/**
	 * These news with the room's new name.
	 *
	 * @param name the new name
	 * @return the news
	 */
	public @NotNull RoomNews naming(@NotNull String name) {
		return new RoomNews(kind, room, actor, subject, name, role, recipients);
	}

	/**
	 * These news with the role given.
	 *
	 * @param role the role's name
	 * @return the news
	 */
	public @NotNull RoomNews giving(@NotNull String role) {
		return new RoomNews(kind, room, actor, subject, name, role, recipients);
	}

	/**
	 * These news without a player, who was told otherwise.
	 *
	 * @param player their unique id
	 * @return the news
	 */
	public @NotNull RoomNews except(@NotNull UUID player) {
		return new RoomNews(kind, room, actor, subject, name, role, recipients.stream()
				.filter(recipient -> !recipient.equals(player))
				.collect(Collectors.toUnmodifiableSet()));
	}

	/**
	 * What happened.
	 */
	public enum Kind {
		INVITED, DECLINED, JOINED, LEFT, KICKED, BANNED, ROLE, OWNER, RENAMED, PUBLIC, PRIVATE, DELETED, UNUSED
	}
}
