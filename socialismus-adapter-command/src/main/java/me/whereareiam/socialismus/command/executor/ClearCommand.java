package me.whereareiam.socialismus.command.executor;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.command.text.CommandMessages;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatHistoryConditions;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.service.text.TextService;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ClearCommand {
	private final TextService texts;
	private final CommandMessages messages;
	private final Provider<ChatSettings> chatSettings;

	private final ChatHistoryService chatHistory;
	private final ChatHistoryContainerService containerService;
	private final PlayerRegistry playerRegistry;
	private final ChatHistoryConditions historyConditions;

	@Definition("clear")
	@Command("socialismus clear [context]")
	public void command(@NotNull SocialismusSender actor, @Argument("context") String context) {
		if (context == null) {
			handleNumericContext(actor, chatSettings.get().getHistory().getHistorySize());
			return;
		}

		try {
			handleCommand(actor, context);
		} catch (NumberFormatException e) {
			handleNonNumericContext(actor, context);
		}
	}

	private void handleCommand(@NotNull SocialismusSender actor, String context) {
		try {
			int number = Integer.parseInt(context);
			if (number >= 1 && number <= chatSettings.get().getHistory().getHistorySize()) {
				handleNumericContext(actor, number);
				return;
			}

			handleInvalidNumber(actor, number);
		} catch (NumberFormatException e) {
			handleNonNumericContext(actor, context);
		}
	}

	private void handleNumericContext(@NotNull SocialismusSender actor, int number) {
		if (hasMinimumMessages()) {
			texts.messenger().send(actor, messages.clear().notEnoughHistory());
			return;
		}

		int count = chatHistory.removeMessages(number);
		tell(actor, count, messages.clear().noHistory());
	}

	private void handleInvalidNumber(@NotNull SocialismusSender actor, int number) {
		if (hasMinimumMessages()) {
			texts.messenger().send(actor, messages.clear().notEnoughHistory());
			return;
		}

		boolean removed = chatHistory.removeMessage(number);
		if (removed) Logger.info("Deleted message from chat history by %s", actor.getUsername());
		texts.messenger().send(actor, removed ? messages.clear().cleared() : messages.clear().noIdHistory(number));
	}

	private void handleNonNumericContext(@NotNull SocialismusSender actor, String context) {
		if (hasMinimumMessages()) {
			texts.messenger().send(actor, messages.clear().notEnoughHistory());
			return;
		}

		if (bypasses(context)) {
			texts.messenger().send(actor, messages.clear().bypassUser());
			return;
		}

		int count = chatHistory.removeMessages(context);
		tell(actor, count, messages.clear().noUserHistory(context));
	}

	/**
	 * Returns whether the messages of a player are kept from clearing; only an online player can meet the bypass
	 * conditions.
	 */
	private boolean bypasses(String username) {
		return playerRegistry.getPlayerData(username)
				.map(historyConditions::keeps)
				.orElse(false);
	}

	private boolean hasMinimumMessages() {
		return containerService.getMessages().size() < 5;
	}

	private void tell(@NotNull SocialismusSender actor, int count, @NotNull Message nothing) {
		if (count > 0) Logger.info("Deleted %s messages from chat history by %s", count, actor.getUsername());
		texts.messenger().send(actor, count > 0 ? messages.clear().clearedAmount(count) : nothing);
	}
}
