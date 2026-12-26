package me.whereareiam.socialismus.module.roomster.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@code /room} with its subcommands, and {@code /g} to write.
 */
@Singleton
public class RoomsterCommandsDefaults implements DefaultsProvider<RoomsterCommands> {
	private static final Map<String, String> ARGUMENTS = Map.of(
			"name", "Name",
			"player", "Player",
			"room", "Room",
			"role", "Role",
			"message", "Message",
			"visibility", "Visibility"
	);

	@Override
	public RoomsterCommands supply(RoomsterCommands commands) {
		add(commands, RoomsterCommands.CREATE, "create", " <name> [visibility]", "Make a room, private or public.");
		add(commands, RoomsterCommands.INVITE, "invite", " <player> [room]", "Invite a player to a room.");
		add(commands, RoomsterCommands.JOIN, "join", " <room>", "Join a public room or one you are invited to.");
		add(commands, RoomsterCommands.DECLINE, "decline", " <room>", "Decline an invite.");
		add(commands, RoomsterCommands.LEAVE, "leave", " [room]", "Leave a room.");
		add(commands, RoomsterCommands.USE, "use", " <room>", "Choose the room you write to.");
		add(commands, RoomsterCommands.LIST, "list", "", "See your rooms, the public ones and your invites.");
		add(commands, RoomsterCommands.MEMBERS, "members", " [room]", "See who is in a room.");
		add(commands, RoomsterCommands.MUTE, "mute", " [room]", "Hide what is written in a room, or show it again.");
		add(commands, RoomsterCommands.INVITES, "invites", "", "Turn invites to rooms off, or on again.");
		add(commands, RoomsterCommands.KICK, "kick", " <player> [room]", "Remove a member from a room.");
		add(commands, RoomsterCommands.BAN, "ban", " <player> [room]", "Keep a player out of a room.");
		add(commands, RoomsterCommands.UNBAN, "unban", " <player> [room]", "Let a banned player join a room again.");
		add(commands, RoomsterCommands.ROLE, "role", " <player> <role> [room]", "Give a member a role.");
		add(commands, RoomsterCommands.PROMOTE, "promote", " <player> [room]", "Give a member the next higher role.");
		add(commands, RoomsterCommands.DEMOTE, "demote", " <player> [room]", "Give a member the next lower role.");
		add(commands, RoomsterCommands.RENAME, "rename", " <name> [room]", "Rename a room.");
		add(commands, RoomsterCommands.PUBLIC, "public", " [room]", "Let everyone find and join a room.");
		add(commands, RoomsterCommands.PRIVATE, "private", " [room]", "Let only invited players join a room.");
		add(commands, RoomsterCommands.TRANSFER, "transfer", " <player> [room]", "Hand your room over to a member.");
		add(commands, RoomsterCommands.DELETE, "delete", " <room>", "Delete a room.");
		commands.getCommands().put(RoomsterCommands.WRITE, command("g", " [message]", "Write to your current room, or switch your chat into it and back."));

		return commands;
	}

	private static void add(RoomsterCommands commands, String key, String name, String arguments, String description) {
		commands.getCommands().put(key, command("room " + name, arguments, description));
	}

	private static CommandDefinition command(String name, String arguments, String description) {
		return CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of(name))
				.permission("")
				.description(description)
				.usage("{alias}" + arguments)
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(ARGUMENTS.entrySet().stream()
						.filter(argument -> arguments.contains("<" + argument.getKey() + ">") || arguments.contains("[" + argument.getKey() + "]"))
						.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
				.build();
	}
}
