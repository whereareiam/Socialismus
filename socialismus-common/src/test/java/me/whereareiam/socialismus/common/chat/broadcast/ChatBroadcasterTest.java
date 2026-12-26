package me.whereareiam.socialismus.common.chat.broadcast;

import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatBroadcasterTest {
	@Test
	void aMessageIsDeliveredOnceEveryRecipientHasTheirLine() {
		SocialismusPlayer alice = mock(SocialismusPlayer.class);
		SocialismusPlayer bob = mock(SocialismusPlayer.class);
		EventManager events = mock(EventManager.class);
		ChatRenderService renders = mock(ChatRenderService.class);
		Component line = Component.text("hi");
		when(renders.render(any(), any())).thenReturn(line);

		FormattedChatMessage message = FormattedChatMessage.builder().sender(alice).recipients(List.of(alice, bob)).build();
		new ChatBroadcaster(mock(PlatformInteractor.class), renders, events).broadcast(message);

		InOrder order = inOrder(alice, bob, events);
		order.verify(alice).sendMessage(line);
		order.verify(bob).sendMessage(line);
		order.verify(events).call(any(ChatDeliveredEvent.class));
	}
}
