package me.whereareiam.socialismus.module.roomster.common.member;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A player who may not join a room.
 *
 * @param room   the room's id
 * @param player the player's unique id
 * @param name   the player's name when they were banned
 */
public record RoomBan(@NotNull UUID room, @NotNull UUID player, @NotNull String name) {
}
