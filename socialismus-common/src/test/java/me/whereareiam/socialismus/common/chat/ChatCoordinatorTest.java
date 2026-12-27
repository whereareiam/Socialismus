package me.whereareiam.socialismus.common.chat;

import me.whereareiam.semantica.Content;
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
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import me.whereareiam.socialismus.util.EventUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChatCoordinatorTest {
	private final ChatMessageProcessor chatMessageProcessor = mock(ChatMessageProcessor.class);
	private final FormattedChatMessageProcessor formattedChatMessageProcessor = mock(FormattedChatMessageProcessor.class);
	private final ChatHistoryContainerService chatHistory = mock(ChatHistoryContainerService.class);
	private final ChatBroadcaster chatBroadcaster = mock(ChatBroadcaster.class);
	private final EventManager eventManager = mock(EventManager.class);
	private final ChatSpying spying = mock(ChatSpying.class);
	private final ChatCoordinator coordinator = new ChatCoordinator(
			formattedChatMessageProcessor,
			chatHistory,
			chatMessageProcessor,
			chatBroadcaster,
			mock(ChatBroadcastPolicy.class),
			eventManager,
			spying
	);

	@BeforeEach
	void useTheEventManager() {
		EventUtil.initialize(eventManager);
	}

	@Test
	void aCancelledReceivedEventTakesTheMessageOutOfChat() {
		doAnswer(call -> {
			call.getArgument(0, ChatReceivedEvent.class).setCancelled(true);
			return null;
		}).when(eventManager).call(any(ChatReceivedEvent.class));

		FormattedChatMessage result = coordinator.coordinate(ChatMessage.builder().build());

		assertTrue(result.isCancelled());
		verifyNoInteractions(chatMessageProcessor);
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	void aCancelledBroadcastTakesTheMessageOutOfChat(boolean vanillaSending) {
		processesTo(FormattedChatMessage.builder().vanillaSending(vanillaSending).build());
		doAnswer(call -> {
			call.getArgument(0, ChatBroadcastEvent.class).setCancelled(true);
			return null;
		}).when(eventManager).call(any(ChatBroadcastEvent.class));

		FormattedChatMessage result = coordinator.coordinate(ChatMessage.builder().build());

		assertTrue(result.isCancelled());
		verifyNoInteractions(chatBroadcaster, chatHistory);
	}

	@Test
	void aBroadcastNobodyCancelledLeavesTheMessageToTheServer() {
		processesTo(FormattedChatMessage.builder().vanillaSending(true).build());

		FormattedChatMessage result = coordinator.coordinate(ChatMessage.builder().build());

		assertFalse(result.isCancelled());
		verify(chatHistory).addMessage(result.getId(), result);
	}

	@Test
	void aRelayedMessageFiresNoReceivedEvent() {
		ChatMessage fromElsewhere = ChatMessage.builder().cancelled(true).build();
		when(chatMessageProcessor.process(fromElsewhere)).thenReturn(fromElsewhere);

		coordinator.relay(fromElsewhere);

		verify(eventManager, never()).call(any(ChatReceivedEvent.class));
	}

	@Test
	void aRelayedFormattedMessageKeepsItsFormat() {
		Content format = Content.of("[G] {playerName}: {message}");
		FormattedChatMessage relayed = FormattedChatMessage.builder().format(format).build();
		// Cancelled by the processor, so the test stops before the broadcast.
		FormattedChatMessage processed = FormattedChatMessage.builder().cancelled(true).build();
		when(chatMessageProcessor.process(relayed)).thenReturn(processed);

		coordinator.relay(relayed);

		assertEquals(format, processed.getFormat());
		verify(spying).missed(processed);
	}

	private void processesTo(FormattedChatMessage formatted) {
		when(chatMessageProcessor.process(any())).thenAnswer(call -> call.getArgument(0));
		when(formattedChatMessageProcessor.process(any())).thenReturn(formatted);
	}
}
