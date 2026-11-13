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
import me.whereareiam.socialismus.model.chat.history.HistorySelection;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatHistoryConditions;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ClearCommand {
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
			actor.send(messages.clear().notEnoughHistory());
			return;
		}

		int count = chatHistory.remove(HistorySelection.oldest(number));
		tell(actor, count, messages.clear().noHistory());
	}

	private void handleInvalidNumber(@NotNull SocialismusSender actor, int number) {
		if (hasMinimumMessages()) {
			actor.send(messages.clear().notEnoughHistory());
			return;
		}

		boolean removed = chatHistory.remove(HistorySelection.message(number)) > 0;
		if (removed) Logger.info("Deleted message from chat history by %s", actor.getUsername());
		actor.send(removed ? messages.clear().cleared() : messages.clear().noIdHistory(number));
	}

	private void handleNonNumericContext(@NotNull SocialismusSender actor, String context) {
		if (hasMinimumMessages()) {
			actor.send(messages.clear().notEnoughHistory());
			return;
		}

		Optional<SocialismusPlayer> player = playerRegistry.getPlayerData(context);
		if (player.map(historyConditions::keeps).orElse(false)) {
			actor.send(messages.clear().bypassUser());
			return;
		}

		HistorySelection selection = player.map(HistorySelection::of).orElseGet(() -> HistorySelection.byName(context));
		int count = chatHistory.remove(selection);
		tell(actor, count, messages.clear().noUserHistory(context));
	}

	private boolean hasMinimumMessages() {
		return containerService.getMessages().size() < 5;
	}

	private void tell(@NotNull SocialismusSender actor, int count, @NotNull Message nothing) {
		if (count > 0) Logger.info("Deleted %s messages from chat history by %s", count, actor.getUsername());
		actor.send(count > 0 ? messages.clear().clearedAmount(count) : nothing);
	}
}
