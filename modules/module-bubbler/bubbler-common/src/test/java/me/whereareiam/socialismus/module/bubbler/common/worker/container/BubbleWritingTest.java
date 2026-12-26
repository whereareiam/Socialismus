package me.whereareiam.socialismus.module.bubbler.common.worker.container;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.BubbleMessage;
import me.whereareiam.socialismus.module.bubbler.api.type.ActivatorType;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.Writings;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BubbleWritingTest {
	private final Writings writings = mock(Writings.class);

	@SuppressWarnings("unchecked")
	private final BubbleWriting bubbleWriting = new BubbleWriting(mock(WorkerProcessor.class), writings);

	@Test
	void aRefusedBubbleOfTheCommandIsNotShown() {
		BubbleMessage message = message(ActivatorType.COMMAND);
		Writing refused = new Writing(BubbleMessage.PLACE, message);
		refused.refuse();
		when(writings.process(eq(BubbleMessage.PLACE), any())).thenReturn(refused);

		assertTrue(bubbleWriting.process(message).isCancelled());
	}

	@Test
	void theBubbleOfAChatMessageIsNotHandedInAgain() {
		assertFalse(bubbleWriting.process(message(ActivatorType.CHAT)).isCancelled());

		verify(writings, never()).process(any(), any());
	}

	private static BubbleMessage message(ActivatorType activator) {
		return BubbleMessage.builder()
				.sender(mock(SocialismusPlayer.class))
				.content(Component.text("hi"))
				.activatorType(activator)
				.build();
	}
}
