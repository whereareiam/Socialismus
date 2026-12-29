package me.whereareiam.socialismus.command;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.command.executor.ChatCommand;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.trigger.CommandChatTrigger;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.chat.ChatCommandService;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Registers a command for each chat with {@code COMMAND} triggers, once the chats are loaded. A server takes commands
 * only while it starts, so one a reload changes applies after a restart.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ChatCommandRegistrar implements RuntimeLifecycle {
	private final ChatContainerService chats;
	private final ChatCommandService service;
	private final CommandService commands;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.RUNTIME;
	}

	@Override
	public void initialize() {
		Set<String> taken = new HashSet<>();
		List<InternalChat> ordered = chats.getChats().stream()
				.sorted(Comparator.comparingInt(Chat::getPriority).reversed().thenComparing(Chat::getId))
				.toList();
		for (InternalChat chat : ordered) {
			List<String> aliases = aliases(chat).stream().filter(alias -> isFree(alias, chat, taken)).toList();
			if (aliases.isEmpty()) continue;

			commands.registerCommandInstance("chat:" + chat.getId(), definition(chat, aliases), new ChatCommand(service, chat.getId()));
		}
	}

	/**
	 * Leaves the commands registered: the server removes them with the plugin.
	 */
	@Override
	public void shutdown() {
	}

	private static List<String> aliases(Chat chat) {
		if (chat.getTriggers() == null) return List.of();

		return chat.getTriggers().stream()
				.filter(CommandChatTrigger.class::isInstance)
				.map(trigger -> ((CommandChatTrigger) trigger).getCommand())
				.filter(command -> command != null && !command.isBlank())
				.map(command -> command.trim().toLowerCase(Locale.ROOT))
				.distinct()
				.toList();
	}

	private static boolean isFree(String alias, Chat chat, Set<String> taken) {
		if (taken.add(alias)) return true;

		Logger.warn("The chat %s gets no command /%s, as another chat has it", chat.getId(), alias);

		return false;
	}

	private static CommandDefinition definition(Chat chat, List<String> aliases) {
		return CommandDefinition.builder()
				.aliases(aliases)
				.description("{@socialismus.help.descriptions.chat}")
				.usage("{alias} [message]")
				.arguments(Map.of("message", "{@socialismus.help.arguments.message}"))
				.build();
	}
}
