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
			"name", "{@roomster.help.arguments.name}",
			"player", "{@socialismus.help.arguments.player}",
			"room", "{@roomster.help.arguments.room}",
			"role", "{@roomster.help.arguments.role}",
			"message", "{@socialismus.help.arguments.message}",
			"visibility", "{@roomster.help.arguments.visibility}"
	);

	@Override
	public RoomsterCommands supply(RoomsterCommands commands) {
		add(commands, RoomsterCommands.CREATE, "create", " <name> [visibility]");
		add(commands, RoomsterCommands.INVITE, "invite", " <player> [room]");
		add(commands, RoomsterCommands.JOIN, "join", " <room>");
		add(commands, RoomsterCommands.DECLINE, "decline", " <room>");
		add(commands, RoomsterCommands.LEAVE, "leave", " [room]");
		add(commands, RoomsterCommands.USE, "use", " <room>");
		add(commands, RoomsterCommands.LIST, "list", "");
		add(commands, RoomsterCommands.MEMBERS, "members", " [room]");
		add(commands, RoomsterCommands.MUTE, "mute", " [room]");
		add(commands, RoomsterCommands.INVITES, "invites", "");
		add(commands, RoomsterCommands.KICK, "kick", " <player> [room]");
		add(commands, RoomsterCommands.BAN, "ban", " <player> [room]");
		add(commands, RoomsterCommands.UNBAN, "unban", " <player> [room]");
		add(commands, RoomsterCommands.ROLE, "role", " <player> <role> [room]");
		add(commands, RoomsterCommands.PROMOTE, "promote", " <player> [room]");
		add(commands, RoomsterCommands.DEMOTE, "demote", " <player> [room]");
		add(commands, RoomsterCommands.RENAME, "rename", " <name> [room]");
		add(commands, RoomsterCommands.PUBLIC, "public", " [room]");
		add(commands, RoomsterCommands.PRIVATE, "private", " [room]");
		add(commands, RoomsterCommands.TRANSFER, "transfer", " <player> [room]");
		add(commands, RoomsterCommands.DELETE, "delete", " <room>");
		put(commands, RoomsterCommands.WRITE, "g", " [message]");

		return commands;
	}

	private static void add(RoomsterCommands commands, String key, String name, String arguments) {
		put(commands, key, "room " + name, arguments);
	}

	private static void put(RoomsterCommands commands, String key, String name, String arguments) {
		commands.getCommands().put(key, CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of(name))
				.permission("")
				.description("{@roomster.help.descriptions." + key + "}")
				.usage("{alias}" + arguments)
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(ARGUMENTS.entrySet().stream()
						.filter(argument -> arguments.contains("<" + argument.getKey() + ">") || arguments.contains("[" + argument.getKey() + "]"))
						.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
				.build());
	}
}
