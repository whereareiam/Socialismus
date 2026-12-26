package me.whereareiam.socialismus.module.roomster.common.member;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * An invite to a room.
 *
 * @param room    the room's id
 * @param player  the invited player's unique id
 * @param inviter the unique id of who invited them
 * @param name    the name of who invited them
 */
public record RoomInvite(@NotNull UUID room, @NotNull UUID player, @NotNull UUID inviter, @NotNull String name) {
}
