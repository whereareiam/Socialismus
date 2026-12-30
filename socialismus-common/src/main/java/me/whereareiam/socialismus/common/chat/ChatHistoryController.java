package me.whereareiam.socialismus.common.chat;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.common.chat.broadcast.ChatBroadcaster;
import me.whereareiam.socialismus.event.chat.history.ChatHistoryRemoveByAmountEvent;
import me.whereareiam.socialismus.event.chat.history.ChatHistoryRemoveByIdEvent;
import me.whereareiam.socialismus.event.chat.history.ChatHistoryRemoveByPlayerEvent;
import me.whereareiam.socialismus.event.chat.history.ChatHistoryRemoveEvent;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.history.HistorySelection;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.chat.MessageRetractor;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.type.BroadcastTarget;
import me.whereareiam.socialismus.util.EventUtil;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class ChatHistoryController implements ChatHistoryService {
	private final ChatHistoryContainerService chatHistoryContainer;
	private final Provider<ChatSettings> chatSettings;
	private final ChatBroadcaster chatBroadcaster;
	private final PlatformInteractor interactor;

	private volatile @Nullable MessageRetractor retractor;

	@Override
	public void setRetractor(@Nullable MessageRetractor retractor) {
		this.retractor = retractor;
	}

	@Override
	public int remove(@NotNull HistorySelection selection) {
		List<Integer> removedIds = switch (selection) {
			case HistorySelection.Message message -> chatHistoryContainer.removeMessage(message.id()) ? List.of(message.id()) : List.of();
			case HistorySelection.Oldest oldest -> List.of();
			case HistorySelection.OfPlayer player -> removeAll(chatHistoryContainer.getMessages(player.player().getUniqueId()));
			case HistorySelection.ByName name -> removeAll(chatHistoryContainer.getMessages(name.username()));
		};
		int removed = selection instanceof HistorySelection.Oldest oldest
				? chatHistoryContainer.removeMessages(oldest.amount())
				: removedIds.size();
		if (removed == 0)
			return 0;

		EventUtil.callEvent(event(selection), () -> showRemoved(removedIds));

		return removed;
	}

	private List<Integer> removeAll(List<FormattedChatMessage> messages) {
		return messages.stream()
				.map(FormattedChatMessage::getId)
				.filter(chatHistoryContainer::removeMessage)
				.toList();
	}

	private void showRemoved(List<Integer> removedIds) {
		MessageRetractor active = retractor;
		if (active != null && !removedIds.isEmpty() && active.retract(removedIds))
			return;

		sendChatHistory();
	}

	private static ChatHistoryRemoveEvent event(HistorySelection selection) {
		return switch (selection) {
			case HistorySelection.Message message -> new ChatHistoryRemoveByIdEvent(message);
			case HistorySelection.Oldest oldest -> new ChatHistoryRemoveByAmountEvent(oldest);
			case HistorySelection.OfPlayer player -> new ChatHistoryRemoveByPlayerEvent(player);
			case HistorySelection.ByName name -> new ChatHistoryRemoveByPlayerEvent(name);
		};
	}

	private void sendChatHistory() {
		Component filler = Component.empty();
		for (int i = 0; i < chatSettings.get().getHistory().getFillerSize(); i++)
			filler = filler.append(Component.newline());

		Component finalFiller = filler;
		interactor.broadcast(finalFiller, BroadcastTarget.PLAYERS);
		chatHistoryContainer.getMessages()
				.forEach(chatBroadcaster::broadcast);
	}
}