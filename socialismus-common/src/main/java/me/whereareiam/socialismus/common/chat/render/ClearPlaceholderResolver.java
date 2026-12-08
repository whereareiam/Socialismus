package me.whereareiam.socialismus.common.chat.render;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.common.text.ChatMessages;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.chat.render.ChatRenderContext;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.chat.ChatHistoryConditions;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;


@Singleton
public class ClearPlaceholderResolver implements ChatPlaceholderResolver {
	private final Provider<ChatSettings> chatSettings;
	private final TextService texts;
	private final ChatMessages chatMessages;
	private final Provider<Commands> commands;
	private final ChatHistoryConditions historyConditions;

	@Inject
	public ClearPlaceholderResolver(
			Provider<ChatSettings> chatSettings,
			TextService texts,
			ChatMessages chatMessages,
			Provider<Commands> commands,
			ChatHistoryConditions historyConditions,
			Registry<ChatPlaceholderResolver> registry
	) {
		this.chatSettings = chatSettings;
		this.texts = texts;
		this.chatMessages = chatMessages;
		this.commands = commands;
		this.historyConditions = historyConditions;
		registry.register(this);
	}

	@Override
	public String key() {
		return "clear";
	}

	@Override
	public Component resolve(ChatRenderContext context) {
		if (context == null) return Component.empty();

		SocialismusPlayer recipient = context.getRecipient();
		if (recipient == null) return Component.empty();

		ChatSettings settings = chatSettings.get();
		Commands commandConfig = commands.get();

		if (settings == null || settings.getHistory() == null) {
			return Component.empty();
		}

		SocialismusPlayer sender = context.getSender();
		if (!historyConditions.clears(recipient)) return Component.empty();
		if (sender != null && historyConditions.keeps(sender)) return Component.empty();

		if (commandConfig == null
				|| commandConfig.getCommands() == null
				|| !commandConfig.getCommands().containsKey("clear")
				|| !commandConfig.getCommands().containsKey("main")) {
			return Component.empty();
		}

		String usage = commandConfig.getCommands().get("clear").getUsage();
		String command = commandConfig.getCommands().get("main").getAliases().get(0);
		String alias = commandConfig.getCommands().get("clear").getAliases().get(0);

		FormattedChatMessage message = context.getMessage();
		int messageId = message != null ? message.getId() : 0;

		String clickCommand = "/" + usage
				.replace("{command}", command)
				.replace("{alias}", alias)
				.replace("[context]", String.valueOf(messageId));

		return texts.messenger().word(texts.recipient(recipient), chatMessages.clearButton())
				.clickEvent(ClickEvent.runCommand(clickCommand));
	}
}
