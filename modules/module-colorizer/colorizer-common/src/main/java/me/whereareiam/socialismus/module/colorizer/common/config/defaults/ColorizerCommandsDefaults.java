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
				"Choose the color your messages are written in.",
				"{alias} [palette]",
				Map.of("palette", "Color")
		));
		definitions.put("color-list", definition(
				List.of("color list", "colour list"),
				"",
				"See the colors or the gradients.",
				"{alias} <kind> [page]",
				Map.of("kind", "Colors or gradients", "page", "Page number")
		));
		definitions.put("color-preview", definition(
				List.of("color preview", "colour preview"),
				"",
				"See how your messages look in a color.",
				"{alias} <palette>",
				Map.of("palette", "Color")
		));
		definitions.put("color-off", definition(
				List.of("color off", "colour off"),
				"",
				"Write without a color of your own again.",
				"{alias}",
				Map.of()
		));
		definitions.put("color-set", definition(
				List.of("color set", "colour set"),
				"socialismus.admin",
				"Choose the color a player's messages are written in, whatever it requires.",
				"{alias} <player> <palette>",
				Map.of("player", "Player", "palette", "Color")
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
