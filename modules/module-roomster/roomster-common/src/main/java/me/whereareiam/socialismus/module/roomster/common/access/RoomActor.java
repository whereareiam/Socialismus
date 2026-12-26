package me.whereareiam.socialismus.module.roomster.common.access;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A player who does something with a room.
 *
 * @param player  the player
 * @param room    the room
 * @param member  the player as a member of it, {@code null} when they are none
 * @param manages whether they may do everything in every room
 */
public record RoomActor(@NotNull SocialismusPlayer player, @NotNull Room room, @Nullable RoomMember member, boolean manages) {
	public @NotNull String name() {
		return player.getUsername();
	}
}
