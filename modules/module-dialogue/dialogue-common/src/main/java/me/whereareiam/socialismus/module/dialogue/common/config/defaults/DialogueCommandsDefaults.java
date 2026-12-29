package me.whereareiam.socialismus.module.dialogue.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueCommands;

import java.util.List;
import java.util.Map;

@Singleton
public class DialogueCommandsDefaults implements DefaultsProvider<DialogueCommands> {
	@Override
	public DialogueCommands supply(DialogueCommands dialogueCommands) {
		// Default values
		CommandDefinition msg = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("message", "msg", "w", "tell", "whisper"))
				.permission("")
				.description("{@dialogue.help.descriptions.message}")
				.usage("{alias} <recipient> [message]")
				.arguments(Map.of("recipient", "{@dialogue.help.arguments.recipient}", "message", "{@socialismus.help.arguments.message}"))
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build()
				).build();

		CommandDefinition reply = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("reply", "r"))
				.permission("")
				.description("{@dialogue.help.descriptions.reply}")
				.usage("{alias} <message>")
				.arguments(Map.of("message", "{@socialismus.help.arguments.message}"))
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build()
				).build();

		CommandDefinition toggle = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("msgtoggle", "pmtoggle"))
				.permission("")
				.description("{@dialogue.help.descriptions.toggle}")
				.usage("{alias}")
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build()
				).build();

		CommandDefinition ignore = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("ignore"))
				.permission("")
				.description("{@dialogue.help.descriptions.ignore}")
				.usage("{alias} [player]")
				.arguments(Map.of("player", "{@socialismus.help.arguments.player}"))
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build()
				).build();

		CommandDefinition unread = CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of("unread"))
				.permission("")
				.description("{@dialogue.help.descriptions.unread}")
				.usage("{alias} [player]")
				.arguments(Map.of("player", "{@socialismus.help.arguments.player}"))
				.cooldown(CommandDefinition.Cooldown.builder()
						.enabled(false)
						.duration(2)
						.group("global")
						.build()
				).build();

		dialogueCommands.getCommands().put("message", msg);
		dialogueCommands.getCommands().put("toggle", toggle);
		dialogueCommands.getCommands().put("ignore", ignore);
		dialogueCommands.getCommands().put("reply", reply);
		dialogueCommands.getCommands().put("unread", unread);

		return dialogueCommands;
	}
}
