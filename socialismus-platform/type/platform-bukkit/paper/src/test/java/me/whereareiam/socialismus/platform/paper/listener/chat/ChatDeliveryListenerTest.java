package me.whereareiam.socialismus.platform.paper.listener.chat;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ChatDeliveryListenerTest {
	private final EventManager events = mock(EventManager.class);
	private final ChatDeliveryListener listener = new ChatDeliveryListener(events);
	private final FormattedChatMessage message = FormattedChatMessage.builder().build();
	private final AsyncChatEvent event = mock(AsyncChatEvent.class);
	private final Set<Audience> viewers = new LinkedHashSet<>(List.of(mock(Audience.class), mock(Audience.class)));

	@BeforeEach
	void setUp() {
		when(event.viewers()).thenReturn(viewers);
		when(event.renderer()).thenReturn((source, name, text, viewer) -> text);
	}

	@Test
	void aMessageIsDeliveredWithTheLineOfItsLastViewer() {
		listener.expect(event, message);
		listener.onEvent(event);
		ChatRenderer renderer = left();

		render(renderer);
		verifyNoInteractions(events);
		render(renderer);

		ArgumentCaptor<ChatDeliveredEvent> delivered = ArgumentCaptor.forClass(ChatDeliveredEvent.class);
		verify(events).call(delivered.capture());
		assertSame(message, delivered.getValue().getChatMessage());
	}

	@Test
	void aMessageWithoutViewersIsDeliveredAtOnce() {
		viewers.clear();
		listener.expect(event, message);

		listener.onEvent(event);

		verify(events).call(any(ChatDeliveredEvent.class));
		verify(event, never()).renderer(any());
	}

	@Test
	void aMessageAnotherPluginCancelledIsNotDelivered() {
		when(event.isCancelled()).thenReturn(true);
		listener.expect(event, message);

		listener.onEvent(event);

		verifyNoInteractions(events);
		verify(event, never()).renderer(any());
	}

	@Test
	void aMessageThatIsNotSocialismussIsLeftAlone() {
		listener.onEvent(event);

		verifyNoInteractions(events);
		verify(event, never()).renderer(any());
	}

	private ChatRenderer left() {
		ArgumentCaptor<ChatRenderer> renderer = ArgumentCaptor.forClass(ChatRenderer.class);
		verify(event).renderer(renderer.capture());

		return renderer.getValue();
	}

	private static void render(ChatRenderer renderer) {
		Component text = Component.text("hi");

		assertEquals(text, renderer.render(mock(Player.class), Component.text("Alice"), text, mock(Audience.class)));
	}
}
