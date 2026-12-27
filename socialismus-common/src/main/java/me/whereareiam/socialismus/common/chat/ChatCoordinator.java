package me.whereareiam.socialismus.common.chat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.chat.broadcast.ChatBroadcastPolicy;
import me.whereareiam.socialismus.common.chat.broadcast.ChatBroadcaster;
import me.whereareiam.socialismus.common.chat.processor.ChatMessageProcessor;
import me.whereareiam.socialismus.common.chat.processor.FormattedChatMessageProcessor;
import me.whereareiam.socialismus.common.chat.spy.ChatSpying;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.util.EventUtil;
import org.jetbrains.annotations.NotNull;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class ChatCoordinator implements ChatCoordinationService {
	private final FormattedChatMessageProcessor formattedChatMessageProcessor;
	private final ChatHistoryContainerService chatHistoryContainer;
	private final ChatMessageProcessor chatMessageProcessor;
	private final ChatBroadcaster chatBroadcaster;
	private final ChatBroadcastPolicy policy;
	private final EventManager eventManager;
	private final ChatSpying spying;

	@Override
	public FormattedChatMessage coordinate(ChatMessage raw) {
		ChatReceivedEvent received = new ChatReceivedEvent(raw);
		eventManager.call(received);
		if (received.isCancelled()) return FormattedChatMessage.builder().cancelled(true).build();

		return processAndBroadcast(raw);
	}

	@Override
	public FormattedChatMessage relay(@NotNull ChatMessage message) {
		return processAndBroadcast(message);
	}

	@Override
	public void relay(@NotNull FormattedChatMessage formatted) {
		if (formatted.isCancelled()) return;

		FormattedChatMessage processed = (FormattedChatMessage) chatMessageProcessor.process(formatted);
		processed.setFormat(formatted.getFormat());

		if (processed.isCancelled()) {
			spying.missed(processed);
			return;
		}

		broadcastAndStore(processed);
	}

	private FormattedChatMessage processAndBroadcast(ChatMessage raw) {
		raw = chatMessageProcessor.process(raw);
		if (raw.isCancelled()) {
			spying.missed(raw);
			return FormattedChatMessage.builder().cancelled(true).build();
		}

		FormattedChatMessage formatted = formattedChatMessageProcessor.process(raw);
		broadcastAndStore(formatted);

		return formatted;
	}

	private void broadcastAndStore(FormattedChatMessage msg) {
		boolean broadcast = EventUtil.callEvent(
				new ChatBroadcastEvent(msg, msg.isCancelled()),
				() -> {
					if (policy.allows(msg))
						chatBroadcaster.broadcast(msg);
					chatHistoryContainer.addMessage(msg.getId(), msg);
					msg.getAttribute(Recordings.ATTRIBUTE).ifPresent(Recordings::record);
				}
		);

		// A message left to the server's own chat is sent by the platform, which reads here whether it still goes out.
		if (!broadcast) msg.setCancelled(true);
	}
}
