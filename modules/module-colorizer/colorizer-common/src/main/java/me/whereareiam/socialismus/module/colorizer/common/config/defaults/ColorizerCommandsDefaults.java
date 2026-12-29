package me.whereareiam.socialismus.module.colorizer.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;

import java.util.List;
import java.util.Map;

@Singleton
public class ColorizerCommandsDefaults implements DefaultsProvider<ColorizerCommands> {
	@Override
	public ColorizerCommands supply(ColorizerCommands commands) {
		commands.getBehavior().setListPageSize(20);

		Map<String, CommandDefinition> definitions = commands.getCommands();
		definitions.put("color", definition(
				List.of("color", "colour"),
				"",
				"{@colorizer.help.descriptions.color}",
				"{alias} [palette]",
				Map.of("palette", "{@colorizer.help.arguments.palette}")
		));
		definitions.put("color-list", definition(
				List.of("color list", "colour list"),
				"",
				"{@colorizer.help.descriptions.color-list}",
				"{alias} <kind> [page]",
				Map.of("kind", "{@colorizer.help.arguments.kind}", "page", "{@socialismus.help.arguments.page}")
		));
		definitions.put("color-preview", definition(
				List.of("color preview", "colour preview"),
				"",
				"{@colorizer.help.descriptions.color-preview}",
				"{alias} <palette>",
				Map.of("palette", "{@colorizer.help.arguments.palette}")
		));
		definitions.put("color-off", definition(
				List.of("color off", "colour off"),
				"",
				"{@colorizer.help.descriptions.color-off}",
				"{alias}",
				Map.of()
		));
		definitions.put("color-set", definition(
				List.of("color set", "colour set"),
				"socialismus.admin",
				"{@colorizer.help.descriptions.color-set}",
				"{alias} <player> <palette>",
				Map.of("player", "{@socialismus.help.arguments.player}", "palette", "{@colorizer.help.arguments.palette}")
		));

		return commands;
	}

	private static CommandDefinition definition(
			List<String> aliases,
			String permission,
			String description,
			String usage,
			Map<String, String> arguments
	) {
		return CommandDefinition.builder()
				.enabled(true)
				.aliases(aliases)
				.permission(permission)
				.description(description)
				.usage(usage)
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(arguments)
				.build();
	}
}
