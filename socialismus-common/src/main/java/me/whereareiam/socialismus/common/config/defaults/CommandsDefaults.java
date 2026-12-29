package me.whereareiam.socialismus.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.config.Commands;

import java.util.List;
import java.util.Map;

@Singleton
public class CommandsDefaults implements DefaultsProvider<Commands> {
	@Override
	public Commands supply(Commands commands) {
		Commands.Behavior behavior = new Commands.Behavior();
		behavior.setUseBrigadier(false);
		behavior.setUseAsyncCompletions(true);

		Commands.Behavior.Help helpBehavior = new Commands.Behavior.Help();
		helpBehavior.setCommandsPerPage(7);
		behavior.setHelp(helpBehavior);

		Commands.Behavior.Pagination pagination = new Commands.Behavior.Pagination();
		pagination.setShowIfOnePage(false);
		pagination.setShowPreviousOnFirst(false);
		pagination.setShowNextOnLast(false);
		behavior.setPagination(pagination);
		commands.setBehavior(behavior);

		CommandDefinition main = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("socialismus", "social"))
				.permission("")
				.description("{@socialismus.help.descriptions.help}")
				.usage("{alias}")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.build();

		CommandDefinition help = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("help"))
				.permission("")
				.description("{@socialismus.help.descriptions.help}")
				.usage("{command} {alias} [page]")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(Map.of("page", "{@socialismus.help.arguments.page}"))
				.build();

		CommandDefinition debug = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("debug"))
				.permission("socialismus.admin")
				.description("{@socialismus.help.descriptions.debug}")
				.usage("{command} {alias}")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.build();

		CommandDefinition reload = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("reload"))
				.permission("socialismus.admin")
				.description("{@socialismus.help.descriptions.reload}")
				.usage("{command} {alias}")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.build();

		CommandDefinition clear = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("clear", "clearchat"))
				.permission("socialismus.admin")
				.description("{@socialismus.help.descriptions.clear}")
				.usage("{command} {alias} [context]")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(Map.of("context", "{@socialismus.help.arguments.context}"))
				.build();

		commands.getCommands().put("main", main);
		commands.getCommands().put("help", help);
		commands.getCommands().put("debug", debug);
		commands.getCommands().put("reload", reload);
		CommandDefinition toggle = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("toggle"))
				.permission("")
				.description("{@socialismus.help.descriptions.toggle}")
				.usage("{command} {alias} <chat>")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build())
				.arguments(Map.of("chat", "{@socialismus.help.arguments.chat}"))
				.build();

		CommandDefinition spy = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("socialspy", "spy"))
				.permission("socialismus.spy")
				.description("{@socialismus.help.descriptions.spy}")
				.usage("{alias} [subject] [detail]")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(0)
						.group("global")
						.build())
				.arguments(Map.of("subject", "{@socialismus.help.arguments.subject}", "detail", "{@socialismus.help.arguments.detail}"))
				.build();

		commands.getCommands().put("spy", spy);
		commands.getCommands().put("clear", clear);
		commands.getCommands().put("toggle", toggle);
		return commands;
	}
}
