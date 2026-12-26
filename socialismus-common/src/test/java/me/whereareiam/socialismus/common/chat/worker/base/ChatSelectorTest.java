package me.whereareiam.socialismus.common.chat.worker.base;

import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.common.chat.processor.ChatMessageProcessor;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.trigger.SymbolChatTrigger;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.condition.WaitingReason;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.ChatPlaces;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.type.chat.TriggerType;
import me.whereareiam.socialismus.util.ComponentUtil;
import me.whereareiam.socialismus.util.EventUtil;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatSelectorTest {
	private static final String NO_CHAT = "ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | No chat matching criteria found.";
	private static final String EMPTY = "ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | You need to write a message.";

	@Mock
	private ChatContainerService containerService;
	@Mock
	private ChatConditions conditions;
	@Mock
	private SocialismusPlayer sender;
	private final TestTexts texts = TestTexts.of();
	private final RecordingAudience audience = new RecordingAudience();

	private final Map<String, Verdict> verdicts = new HashMap<>();

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		// A chat whose verdict a test does not set takes everyone.
		when(conditions.of(any())).thenAnswer(invocation -> {
			String id = invocation.<Chat>getArgument(0).getId();
			ChatPlaces places = mock(ChatPlaces.class);
			when(places.writes(any())).thenAnswer(writes -> verdicts.getOrDefault(id, new Verdict.Passed()));

			return Optional.of(places);
		});
		Logger.init(mock(LoggingHelper.class));
		EventUtil.initialize(mock(EventManager.class));
		when(sender.getUsername()).thenReturn("TestPlayer");
		when(sender.getAudience()).thenReturn(audience);
		when(sender.getUniqueId()).thenReturn(UUID.randomUUID());
		texts.sending(sender);
	}

	@Test
	void selectChatCancelsMessageWhenSymbolTriggerConsumesEntireMessageAndNotifiesSender() {
		ChatMessage result = createSelector(true).selectChat(createTriggeredMessage("!"));

		assertTrue(result.isCancelled());
		assertNull(result.getChat());
		assertTrue(ComponentUtil.toPlain(result.getContent()).isEmpty());
		assertEquals(List.of(EMPTY), audience.shown());
	}

	@Test
	void selectChatCancelsMessageWhenSymbolTriggerConsumesEntireMessageWithoutNotificationWhenDisabled() {
		ChatMessage result = createSelector(false).selectChat(createTriggeredMessage("!"));

		assertTrue(result.isCancelled());
		assertNull(result.getChat());
		assertTrue(ComponentUtil.toPlain(result.getContent()).isEmpty());
		assertEquals(List.of(), audience.shown());
	}

	@Test
	void selectChatTellsTheSenderWhyTheChatTheyWroteForRefusedThem() {
		verdicts.put("staff", failedBy("staff"));

		ChatMessage result = createSelector(symbolChat("staff", "#"), false).selectChat(createTriggeredMessage("#hello"));

		assertTrue(result.isCancelled());
		assertEquals(List.of("Only staff write in staff chat."), audience.shown());
	}

	@Test
	void selectChatSendsTheNoChatNoticeWhenTheRefusalGivesNoReason() {
		verdicts.put("staff", new Verdict.Failed("chats.staff.requires[0].any", "any", List.of(ConditionParts.SENDER), Optional.empty()));

		ChatMessage result = createSelector(symbolChat("staff", "#"), false).selectChat(createTriggeredMessage("#hello"));

		assertTrue(result.isCancelled());
		assertEquals(List.of(NO_CHAT), audience.shown());
	}

	@Test
	void selectChatSendsARefusedMessageToTheFallbackWithoutTellingTheReason() {
		verdicts.put("staff", failedBy("staff"));
		InternalChat fallback = symbolChat("fallback", "");
		when(containerService.getChat("fallback")).thenReturn(Optional.of(fallback));

		ChatMessage result = createSelector(symbolChat("staff", "#"), true).selectChat(createTriggeredMessage("#hello"));

		assertFalse(result.isCancelled());
		assertEquals(fallback, result.getChat());
		assertEquals(List.of(), audience.shown());
	}

	@Test
	void selectChatTellsTheReasonOfTheFallbackWhenNoChatMatched() {
		verdicts.put("fallback", failedBy("overworld"));
		when(containerService.getChat("fallback")).thenReturn(Optional.of(symbolChat("fallback", "")));

		ChatMessage result = createSelector(symbolChat("staff", "#"), true).selectChat(createTriggeredMessage("hello"));

		assertTrue(result.isCancelled());
		assertEquals(List.of("fallback chat only works in the overworld."), audience.shown());
	}

	@Test
	void selectChatKeepsAMessageItsChatMakesWaitFor_OutOfTheFallback() {
		verdicts.put("global", waiting("Wait for {chat}."));
		when(containerService.getChat("fallback")).thenReturn(Optional.of(symbolChat("fallback", "")));

		ChatMessage result = createSelector(symbolChat("global", "!"), true).selectChat(createTriggeredMessage("!again"));

		assertTrue(result.isCancelled());
		assertNull(result.getChat());
		assertEquals(List.of("Wait for global."), audience.shown());
	}

	@Test
	void selectChatKeepsAMessageAnotherChatOfTheSymbolMakesWaitFor_OutOfTheFallback() {
		verdicts.put("staff", failedBy("staff"));
		verdicts.put("global", waiting("Wait for {chat}."));
		InternalChat staff = symbolChat("staff", "!");
		ChatSelector selector = createSelector(staff, true);
		when(containerService.getChatBySymbol("!")).thenReturn(List.of(staff, symbolChat("global", "!")));
		when(containerService.getChat("fallback")).thenReturn(Optional.of(symbolChat("fallback", "")));

		ChatMessage result = selector.selectChat(createTriggeredMessage("!again"));

		assertTrue(result.isCancelled());
		assertEquals(List.of("Wait for global."), audience.shown());
	}

	@Test
	void selectChatTellsHowLongTheFallbackMakesTheSenderWait_NotWhyTheChatBeforeRefused() {
		verdicts.put("staff", failedBy("staff"));
		verdicts.put("fallback", waiting("Wait for {chat}."));
		when(containerService.getChat("fallback")).thenReturn(Optional.of(symbolChat("fallback", "")));

		ChatMessage result = createSelector(symbolChat("staff", "#"), true).selectChat(createTriggeredMessage("#hello"));

		assertTrue(result.isCancelled());
		assertEquals(List.of("Wait for fallback."), audience.shown());
	}

	@Test
	void selectChatRefusesTheSenderOfAMessageThatNamesItsChat() {
		when(sender.isHostedHere()).thenReturn(true);
		verdicts.put("staff", failedBy("staff"));
		ChatMessage message = createTriggeredMessage("hello");
		message.setChat(symbolChat("staff", "#"));

		ChatMessage result = createSelector(symbolChat("staff", "#"), true).selectChat(message);

		assertTrue(result.isCancelled());
		assertEquals(List.of("Only staff write in staff chat."), audience.shown());
	}

	@Test
	void selectChatLeavesWhatAnotherServerSentAlone() {
		when(sender.isHostedHere()).thenReturn(false);
		verdicts.put("staff", failedBy("staff"));
		ChatMessage message = createTriggeredMessage("hello");
		message.setChat(symbolChat("staff", "#"));

		assertFalse(createSelector(symbolChat("staff", "#"), true).selectChat(message).isCancelled());
		assertEquals(List.of(), audience.shown());
	}

	private ChatSelector createSelector(InternalChat chat, boolean fallbackEnabled) {
		String symbol = ((SymbolChatTrigger) chat.getTriggers().getFirst()).getSymbol();
		when(containerService.hasChatBySymbol(symbol)).thenReturn(true);
		when(containerService.getChatBySymbol(symbol)).thenReturn(List.of(chat));
		when(containerService.getChats()).thenReturn(Set.of(chat));

		ChatSettings settings = new ChatSettings();
		ChatSettings.Notifications notifications = new ChatSettings.Notifications();
		notifications.setNoChat(true);
		settings.setNotifications(notifications);
		ChatSettings.FallbackChatSettings fallback = new ChatSettings.FallbackChatSettings();
		fallback.setEnabled(fallbackEnabled);
		fallback.setChat("fallback");
		settings.setFallback(fallback);

		return new ChatSelector(
				containerService,
				conditions,
				new DefaultConditionTexts(texts),
				new GeneratedChatMessages(),
				() -> settings,
				new ChatMessageProcessor()
		);
	}

	private static Verdict failedBy(String type) {
		String denied = switch (type) {
			case "staff" -> "Only staff write in {chat} chat.";
			default -> "{chat} chat only works in the overworld.";
		};

		return new Verdict.Failed("chats.test.requires[0]." + type, type, List.of(ConditionParts.SENDER), Optional.of(new Refusal()),
				Map.of("denied", denied));
	}

	private static Verdict waiting(String denied) {
		return new Verdict.Failed("chats.test.requires[0].cooldown", "cooldown", List.of(ConditionParts.SENDER),
				Optional.of(new Wait(Duration.ofSeconds(12))), Map.of("denied", denied));
	}

	private static InternalChat symbolChat(String id, String symbol) {
		return InternalChat.builder()
				.id(id)
				.priority(1)
				.enabled(true)
				.triggers(List.of(SymbolChatTrigger.builder()
						.type(TriggerType.SYMBOL)
						.strip(true)
						.symbol(symbol)
						.build()))
				.formats(List.of())
				.vanillaSending(true)
				.build();
	}

	private ChatSelector createSelector(boolean notifyEmptyMessage) {
		InternalChat chat = InternalChat.builder()
				.id("local")
				.priority(100)
				.enabled(true)
				.triggers(List.of(SymbolChatTrigger.builder()
						.type(TriggerType.SYMBOL)
						.strip(true)
						.symbol("!")
						.build()))
				.formats(List.of())
				.vanillaSending(true)
				.build();

		when(containerService.hasChatBySymbol("!")).thenReturn(true);
		when(containerService.getChatBySymbol("!")).thenReturn(List.of(chat));

		ChatSettings settings = new ChatSettings();
		ChatSettings.Notifications notifications = new ChatSettings.Notifications();
		notifications.setEmptyMessage(notifyEmptyMessage);
		settings.setNotifications(notifications);
		ChatSettings.FallbackChatSettings fallback = new ChatSettings.FallbackChatSettings();
		fallback.setEnabled(false);
		settings.setFallback(fallback);

		return new ChatSelector(
				containerService,
				conditions,
				new DefaultConditionTexts(texts),
				new GeneratedChatMessages(),
				() -> settings,
				new ChatMessageProcessor()
		);
	}

	private ChatMessage createTriggeredMessage(String content) {
		return ChatMessage.builder()
				.id(1)
				.sender(sender)
				.recipients(Set.of())
				.content(Component.text(content))
				.cancelled(false)
				.vanillaSending(false)
				.build();
	}

	private record Refusal() implements Reason {
	}

	private record Wait(@NotNull Duration remaining) implements WaitingReason {
	}
}
