package me.whereareiam.socialismus.module.chatter.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;

import java.util.List;
import java.util.Map;

@Singleton
public class ChatterCommandsDefaults implements DefaultsProvider<ChatterCommands> {
	@Override
	public ChatterCommands supply(ChatterCommands commands) {
		CommandDefinition ask = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("ask"))
				.permission("")
				.description("{@chatter.help.descriptions.ask}")
				.usage("{alias} <question>")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(Map.of("question", "{@chatter.help.arguments.question}"))
				.build();

		commands.getCommands().put("ask", ask);

		return commands;
	}
}
