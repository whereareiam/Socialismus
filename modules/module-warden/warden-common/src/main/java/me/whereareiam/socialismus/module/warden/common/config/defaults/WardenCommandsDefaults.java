package me.whereareiam.socialismus.module.warden.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;

import java.util.List;
import java.util.Map;

@Singleton
public class WardenCommandsDefaults implements DefaultsProvider<WardenCommands> {
	@Override
	public WardenCommands supply(WardenCommands commands) {
		commands.getCommands().put("offences", command("offences", "See which rules a player broke, how often and when."));
		commands.getCommands().put("forgive", command("forgive", "Forget the offences of a player."));

		return commands;
	}

	private static CommandDefinition command(String name, String description) {
		return CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of(name))
				.permission("socialismus.warden." + name)
				.description(description)
				.usage("{command} {alias} <player>")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(Map.of("player", "Player"))
				.build();
	}
}
