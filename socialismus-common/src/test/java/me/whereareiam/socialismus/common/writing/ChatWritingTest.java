package me.whereareiam.socialismus.common.writing;

import me.whereareiam.socialismus.common.chat.processor.ChatMessageProcessor;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.Writings;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatWritingTest {
	private final Writings writings = mock(Writings.class);
	private final ChatMessageProcessor processor = new ChatMessageProcessor();
	private final ChatWriting chatWriting = new ChatWriting(processor, writings);

	@Test
	void aRefusedMessageIsCancelled() {
		ChatMessage message = message(true);
		Writing refused = new Writing(ChatMessage.PLACE, message);
		refused.refuse();
		when(writings.process(eq(ChatMessage.PLACE), any())).thenReturn(refused);

		assertTrue(chatWriting.process(message).isCancelled());
	}

	@Test
	void theMessageOfASenderHostedElsewhereWentThroughThere() {
		chatWriting.process(message(false));

		verify(writings, never()).process(any(), any());
	}

	@Test
	void chatIsAPlaceFromTheStart() {
		verify(writings).addPlace(ChatMessage.PLACE);
	}

	@Test
	void twoWorkersOfTheSamePriorityBothRun() {
		StringBuilder ran = new StringBuilder();
		processor.addWorker(new Worker<>(message -> append(ran, "a", message), 10, true, false));
		processor.addWorker(new Worker<>(message -> append(ran, "b", message), 10, true, false));

		processor.process(message(false));

		assertEquals("ab", ran.toString());
	}

	private static ChatMessage append(StringBuilder ran, String name, ChatMessage message) {
		ran.append(name);

		return message;
	}

	private static ChatMessage message(boolean hostedHere) {
		SocialismusPlayer sender = mock(SocialismusPlayer.class);
		when(sender.isHostedHere()).thenReturn(hostedHere);

		return ChatMessage.builder()
				.sender(sender)
				.content(Component.text("hi"))
				.chat(Chat.builder().id("global").build())
				.build();
	}
}
