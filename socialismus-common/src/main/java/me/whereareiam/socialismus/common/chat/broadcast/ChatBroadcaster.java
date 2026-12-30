package me.whereareiam.socialismus.common.chat.broadcast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.chat.ChatMessageDelivery;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.type.BroadcastTarget;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class ChatBroadcaster {
	private final PlatformInteractor platformInteractor;
	private final ChatRenderService chatRenderService;
	private final EventManager eventManager;

	private volatile @Nullable ChatMessageDelivery delivery;

	public void setDelivery(@Nullable ChatMessageDelivery delivery) {
		this.delivery = delivery;
	}

	public void broadcast(FormattedChatMessage chatMessage) {
		Component consoleMessage = chatRenderService.render(chatMessage, chatMessage.getSender());
		platformInteractor.broadcast(consoleMessage, BroadcastTarget.CONSOLE);

		ChatMessageDelivery active = delivery;
		chatMessage.getRecipients().forEach(recipient -> {
			Component rendered = chatRenderService.render(chatMessage, recipient);
			if (active == null || !active.send(recipient, chatMessage.getId(), rendered))
				recipient.sendMessage(rendered);
		});

		eventManager.call(new ChatDeliveredEvent(chatMessage));
	}
}
