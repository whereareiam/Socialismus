package me.whereareiam.socialismus.common.chat.spy;

import me.whereareiam.socialismus.common.chat.processor.FormattedChatMessageProcessor;
import me.whereareiam.socialismus.common.text.GeneratedSpyMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatBroadcastEvent;
import me.whereareiam.socialismus.event.chat.ChatDeliveredEvent;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatParameters;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.service.spy.SpyTopic;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.semantica.Content;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatSpyingTest {
	private final TestTexts texts = TestTexts.of();
	private final Spying spying = mock(Spying.class);
	private final ChatRenderService renderer = mock(ChatRenderService.class);
	private final SocialismusPlayer alice = player();
	private final SocialismusPlayer staff = player();
	private final ChatSpying chatSpying = new ChatSpying(
			spying,
			renderer,
			mock(FormattedChatMessageProcessor.class),
			texts,
			new GeneratedSpyMessages(),
			mock(EventManager.class)
	);

	@BeforeEach
	void setUp() {
		when(alice.isHostedHere()).thenReturn(true);
		when(renderer.render(any(), eq(staff))).thenReturn(Component.text("[L] Alice: psst"));
		when(spying.watching("chats", List.of("local"))).thenReturn(List.of(staff));
	}

	@Test
	void staffReadAMarkedLineOfWhatDidNotReachThem() {
		deliver(message(true, staff));

		assertEquals(List.of("[Spy] [L] Alice: psst"), shown(staff));
	}

	@Test
	void whatReachedThemOrWhatTheyTurnedOffIsNotShownAgain() {
		deliver(message(true));

		assertTrue(shown(staff).isEmpty());
	}

	@Test
	void theMessagesOfAHiddenSenderAndOfAChatThatIsNotSpyableAreNotShown() {
		deliver(message(false, staff));
		when(spying.hides("chats", alice)).thenReturn(true);
		deliver(message(true, staff));

		assertTrue(shown(staff).isEmpty());
	}

	@Test
	void aModulesOwnTopicDecidesWhoReadsIt() {
		when(spying.watching("rooms", List.of("raid"))).thenReturn(List.of(staff));
		FormattedChatMessage message = message(true, staff);
		message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of("rooms", "raid"));

		deliver(message);

		assertEquals(1, shown(staff).size());
		verify(spying, never()).notify(any(), any(), any());
	}

	@Test
	void aMessageOfAnotherServerThatReachedNobodyHereIsShown_AsItsServerDecided() {
		when(alice.isHostedHere()).thenReturn(false);
		FormattedChatMessage message = message(true, staff);
		message.setCancelled(true);
		message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of("chats", "local").hidden(true));
		chatSpying.missed(message);
		assertTrue(shown(staff).isEmpty());

		message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of("chats", "local"));
		chatSpying.missed(message);
		assertEquals(1, shown(staff).size());
		assertTrue(message.isCancelled());
	}

	@Test
	void aMessageOfThisServerThatWasStoppedIsNotShown() {
		FormattedChatMessage message = message(true, staff);
		message.setAttribute(SpyTopic.ATTRIBUTE, SpyTopic.of("chats", "local"));

		chatSpying.missed(message);

		assertTrue(shown(staff).isEmpty());
	}

	@Test
	void whoWritesInAChatThatDoesNotReachEveryoneIsTold() {
		deliver(message(true, staff));

		verify(spying).notify(eq("chats"), eq(alice), any());
	}

	private void deliver(FormattedChatMessage message) {
		chatSpying.onBroadcast(new ChatBroadcastEvent(message, false));
		chatSpying.onDelivered(new ChatDeliveredEvent(message));
	}

	private FormattedChatMessage message(boolean spyable, SocialismusPlayer... unreached) {
		FormattedChatMessage message = FormattedChatMessage.builder()
				.sender(alice)
				.recipients(Set.of(alice))
				.format(Content.of("{message}"))
				.chat(InternalChat.from(Chat.builder()
						.id("local")
						.enabled(true)
						.triggers(List.of())
						.formats(List.of())
						.parameters(ChatParameters.builder().spyable(spyable).build())
						.reaches(ConditionLists.of("nearby", "50"))
						.build()))
				.build();
		if (unreached.length > 0) message.setAttribute(Unreached.ATTRIBUTE, new Unreached(Set.of(unreached)));

		return message;
	}

	private SocialismusPlayer player() {
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.randomUUID());
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	private static List<String> shown(SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown();
	}
}
