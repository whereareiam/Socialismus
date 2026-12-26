package me.whereareiam.socialismus.module.essentials.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsCommands;

import java.util.List;
import java.util.Map;

@Singleton
public class EssentialsCommandsDefaults implements DefaultsProvider<EssentialsCommands> {
	@Override
	public EssentialsCommands supply(EssentialsCommands config) {
		// Default values
		config.getCommands().put("features", command("features", "{command} {alias}", "socialismus.admin",
				"Shows which features of Essentials are on.", Map.of()));
		config.getCommands().put("chat-lock", command("chat lock", "{alias} <chat>", "socialismus.essentials.lock",
				"Stop everyone from writing in a chat.", Map.of("chat", "Chat")));
		config.getCommands().put("chat-unlock", command("chat unlock", "{alias} <chat>", "socialismus.essentials.lock",
				"Let players write in a locked chat again.", Map.of("chat", "Chat")));
		config.getCommands().put("chat-slow", command("chat slow", "{alias} <chat> [duration]", "socialismus.essentials.slow-mode",
				"Let players write in a chat only every so often, or stop that.", Map.of("chat", "Chat", "duration", "Duration, such as 30s")));

		return config;
	}

	private static CommandDefinition command(String alias, String usage, String permission, String description, Map<String, String> arguments) {
		return CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of(alias))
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
