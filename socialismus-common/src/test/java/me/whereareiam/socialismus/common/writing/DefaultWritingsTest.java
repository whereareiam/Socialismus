package me.whereareiam.socialismus.common.writing;

import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.type.WritingStep;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DefaultWritingsTest {
	private final SocialismusPlayer sender = mock(SocialismusPlayer.class);
	private final DefaultWritings writings = new DefaultWritings(new GeneratedChatMessages());
	private final List<String> ran = new ArrayList<>();

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void handlersRunByStepThenOrderThenAsTheyWereAdded() {
		for (WritingStep step : WritingStep.values()) writings.add(noting(step.name(), step, 0));
		writings.add(noting("second admit", WritingStep.ADMIT, 0));
		writings.add(noting("early swap", WritingStep.SWAP, -1));

		process();

		assertEquals(List.of("ADMIT", "second admit", "MODERATE", "early swap", "SWAP", "TAG", "COLOUR"), ran);
	}

	@Test
	void nobodyElseSeesARefusedText() {
		writings.add(handler(WritingStep.MODERATE, 0, Writing::refuse));
		writings.add(noting("swap", WritingStep.SWAP, 0));

		assertTrue(process().isRefused());
		assertEquals(List.of(), ran);
	}

	@Test
	void aTextACheckFailedOnIsRefusedAndTheWriterTold() {
		writings.add(handler(WritingStep.MODERATE, 0, DefaultWritingsTest::fail));

		assertTrue(process().isRefused());
		verify(sender).send(any(me.whereareiam.semantica.Message.class));
	}

	@Test
	void aTextGoesOnWithoutASwapThatFailed() {
		writings.add(handler(WritingStep.SWAP, 0, DefaultWritingsTest::fail));
		writings.add(noting("tag", WritingStep.TAG, 0));

		assertFalse(process().isRefused());
		assertEquals(List.of("tag"), ran);
		verify(sender, never()).send(any(me.whereareiam.semantica.Message.class));
	}

	@Test
	void aRemovedHandlerAndPlaceAreGone() {
		WritingHandler handler = noting("tag", WritingStep.TAG, 0);
		writings.add(handler);
		writings.addPlace(ChatMessage.PLACE);
		assertEquals(Set.of(ChatMessage.PLACE), writings.places());

		writings.remove(handler);
		writings.removePlace(ChatMessage.PLACE);
		process();

		assertEquals(List.of(), ran);
		assertEquals(Set.of(), writings.places());
	}

	private Writing process() {
		return writings.process(ChatMessage.PLACE, ChatMessage.builder().sender(sender).content(Component.text("hi")).build());
	}

	private WritingHandler noting(String name, WritingStep step, int order) {
		return handler(step, order, writing -> ran.add(name));
	}

	private static void fail(Writing writing) {
		throw new IllegalStateException("failed");
	}

	private static WritingHandler handler(WritingStep step, int order, Consumer<Writing> action) {
		return new WritingHandler() {
			@Override
			public @NotNull WritingStep step() {
				return step;
			}

			@Override
			public int order() {
				return order;
			}

			@Override
			public void handle(@NotNull Writing writing) {
				action.accept(writing);
			}
		};
	}
}
