package me.whereareiam.socialismus.module.roomster.api.model.config;

import lombok.Getter;
import lombok.ToString;
import me.whereareiam.socialismus.model.CommandDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * The commands of Roomster, {@code commands} in its working directory, by the keys here.
 */
@Getter
@ToString
public class RoomsterCommands {
	public static final String CREATE = "room-create";
	public static final String INVITE = "room-invite";
	public static final String JOIN = "room-join";
	public static final String DECLINE = "room-decline";
	public static final String LEAVE = "room-leave";
	public static final String USE = "room-use";
	public static final String LIST = "room-list";
	public static final String MEMBERS = "room-members";
	public static final String MUTE = "room-mute";
	public static final String INVITES = "room-invites";
	public static final String KICK = "room-kick";
	public static final String BAN = "room-ban";
	public static final String UNBAN = "room-unban";
	public static final String ROLE = "room-role";
	public static final String PROMOTE = "room-promote";
	public static final String DEMOTE = "room-demote";
	public static final String RENAME = "room-rename";
	public static final String PUBLIC = "room-public";
	public static final String PRIVATE = "room-private";
	public static final String TRANSFER = "room-transfer";
	public static final String DELETE = "room-delete";
	public static final String WRITE = "room-write";

	/**
	 * The definition of each command, by its name.
	 */
	private final @NotNull Map<String, CommandDefinition> commands = new HashMap<>();
}
