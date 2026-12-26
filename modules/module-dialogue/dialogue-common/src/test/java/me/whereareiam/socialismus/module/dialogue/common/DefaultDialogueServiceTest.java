package me.whereareiam.socialismus.module.dialogue.common;

import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.common.chat.DefaultChatFocus;
import me.whereareiam.socialismus.common.event.EventController;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.text.GeneratedDialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.conversation.ConversationMode;
import me.whereareiam.socialismus.module.dialogue.common.conversation.ConversationService;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageDeliveryCoordinator;
import me.whereareiam.socialismus.module.dialogue.common.store.InMemoryConversationStore;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DefaultDialogueServiceTest {
	private final MessagingConditions conditions = mock(MessagingConditions.class);
	private final MessageDeliveryCoordinator deliveryCoordinator = mock(MessageDeliveryCoordinator.class);
	private final DialogueNotices notices = mock(DialogueNotices.class);
	private final PlayerRegistry playerRegistry = mock(PlayerRegistry.class);
	private final PrivateWriting writing = mock(PrivateWriting.class);
	private final EventController events = new EventController();
	private final ConversationMode conversationMode =
			new ConversationMode(new DefaultChatFocus(playerRegistry, events), new GeneratedDialogueMessages());
	private final DialogueSettings settings = TestDataBuilder.defaultSettings();
	private final ConversationService conversationService =
			new ConversationService(new InMemoryConversationStore(), () -> settings);

	private final SocialismusPlayer alice = TestDataBuilder.mockPlayer("Alice");
	private final SocialismusPlayer bob = TestDataBuilder.mockPlayer("Bob");

	private DefaultDialogueService dialogueService;

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		when(playerRegistry.getPlayerData(anyString())).thenReturn(Optional.empty());
		when(conditions.judge(any(), any(), any())).thenReturn(MessagingConditions.Judgement.ALLOWED);
		when(writing.write(any(), anyString(), anyString())).thenAnswer(call -> Optional.of(TestDataBuilder
				.messageFrom(call.getArgument(0), call.getArgument(1))
				.content(Component.text(call.getArgument(2, String.class)))
				.build()));

		dialogueService = new DefaultDialogueService(
				conversationService,
				writing,
				conditions,
				deliveryCoordinator,
				notices,
				playerRegistry,
				() -> settings,
				conversationMode,
				mock(SenderPrivileges.class)
		);
	}

	@Test
	void sendsAMessageAndKeepsItInTheConversation() {
		online(bob);

		dialogueService.send(alice, "bob", "hello");

		Message message = delivered();
		assertEquals("Bob", message.getRecipientName());
		assertEquals(Component.text("hello"), message.getContent());
		assertEquals(List.of(message), conversationService.getOrCreateConversation("Alice", "Bob").getMessages());
	}

	@Test
	void aRefusedMessageReachesNobodyAndStartsNoConversation() {
		online(bob);
		when(writing.write(alice, "Bob", "hello")).thenReturn(Optional.empty());

		dialogueService.send(alice, "bob", "hello");

		verifyNoInteractions(deliveryCoordinator);
		assertTrue(conversationService.getPlayerConversations("Alice").isEmpty());
	}

	@Test
	void whatAHandlerKeptForASentMessageHappensOnceItIsSent() {
		online(bob);
		Runnable sent = mock(Runnable.class);
		Message message = TestDataBuilder.messageFrom(alice, "Bob").build();
		message.recordings().add(sent);
		when(writing.write(alice, "Bob", "hello")).thenReturn(Optional.of(message));

		dialogueService.send(alice, "bob", "hello");

		verify(sent).run();
		assertEquals(conversationService.getOrCreateConversation("Alice", "Bob").getId(), delivered().getConversationId());
	}

	@Test
	void namingAPartnerWithoutAMessageStartsAConversationAndNamingThemAgainEndsIt() {
		online(bob);

		dialogueService.converse(alice, "bob");
		assertEquals(Optional.of("Bob"), dialogueService.conversationPartner(alice));

		dialogueService.converse(alice, "BOB");
		assertEquals(Optional.empty(), dialogueService.conversationPartner(alice));
	}

	@Test
	void theChatOfAPlayerInConversationModeGoesToTheirPartner() {
		online(bob);
		dialogueService.converse(alice, "bob");
		ChatReceivedEvent event = new ChatReceivedEvent(ChatMessage.builder().sender(alice).content(Component.text("hi there")).build());

		events.call(event);

		assertTrue(event.isCancelled());
		assertEquals("Bob", delivered().getRecipientName());
		assertEquals(Component.text("hi there"), delivered().getContent());
	}

	@Test
	void namingAnotherPartnerMovesTheConversation() {
		SocialismusPlayer carol = TestDataBuilder.mockPlayer("Carol");
		online(bob);
		online(carol);

		dialogueService.converse(alice, "bob");
		dialogueService.converse(alice, "carol");

		assertEquals(Optional.of("Carol"), dialogueService.conversationPartner(alice));
	}

	@Test
	void conversationModeCanBeTurnedOff() {
		settings.getMessaging().setConversationMode(false);

		dialogueService.converse(alice, "bob");

		verify(notices).noConversationMode(alice);
		assertEquals(Optional.empty(), dialogueService.conversationPartner(alice));
	}

	@Test
	void noConversationWithOneself() {
		online(alice);

		dialogueService.converse(alice, "alice");

		verify(notices).samePlayer(alice);
		assertEquals(Optional.empty(), dialogueService.conversationPartner(alice));
	}

	@Test
	void aRecipientHiddenFromTheSenderLooksOffline() {
		online(bob);
		when(alice.canSee(bob)).thenReturn(false);

		dialogueService.send(alice, "bob", "hello");

		verify(notices).noRecipient(alice, "bob");
		verifyNoInteractions(deliveryCoordinator);
	}

	@Test
	void refusesAMessageToOneself() {
		online(alice);

		dialogueService.send(alice, "alice", "hello");

		verify(notices).samePlayer(alice);
		verifyNoInteractions(deliveryCoordinator);
	}

	@Test
	void refusesAMessageTheConditionsDoNotAllow() {
		online(bob);
		Display reason = Display.chat(Content.of("Bob is elsewhere"));
		when(conditions.judge(alice, bob, "Bob")).thenReturn(new MessagingConditions.Judgement(false, reason, null));

		dialogueService.send(alice, "bob", "hello");

		verify(notices).notAllowed(alice, "Bob", reason);
		verifyNoInteractions(deliveryCoordinator);
	}

	@Test
	void replyNamesThePartnerAsTheySpellThemselves() {
		SocialismusPlayer carol = TestDataBuilder.mockPlayer("Carol");
		Conversation conversation = conversationService.getOrCreateConversation("Bob", "carol");
		conversationService.addMessage(conversation, TestDataBuilder.messageFrom(bob, "carol").build());
		online(carol);
		when(deliveryCoordinator.mayReach("carol")).thenReturn(true);

		dialogueService.reply(bob, "thanks");

		assertEquals("Carol", delivered().getRecipientName());
	}

	@Test
	void replyAnswersTheMostRecentConversation() {
		SocialismusPlayer carol = TestDataBuilder.mockPlayer("Carol");
		online(carol);
		when(deliveryCoordinator.mayReach(anyString())).thenReturn(true);
		addMessage(alice, "Bob", Instant.now().minusSeconds(2));
		addMessage(carol, "Bob", Instant.now().minusSeconds(1));

		dialogueService.reply(bob, "thanks");

		assertEquals("Carol", delivered().getRecipientName());
	}

	@Test
	void replyWithoutConversationsSaysSo() {
		dialogueService.reply(alice, "hello");

		verify(notices).noConversations(alice);
		verifyNoInteractions(deliveryCoordinator);
	}

	@Test
	void replyToAConversationOlderThanTheTimeoutListsTheConversations() {
		Conversation conversation = conversationService.getOrCreateConversation("Alice", "Bob");
		Instant longAgo = Instant.now().minus(settings.getMessaging().getReply().getTimeout()).minus(Duration.ofMinutes(1));
		conversationService.addMessage(conversation, TestDataBuilder.messageFrom(alice, "Bob").timestamp(longAgo).build());

		dialogueService.reply(alice, "hello");

		verify(notices).noPartner(alice, List.of(conversation));
		verifyNoInteractions(deliveryCoordinator);
	}

	@Test
	void replyToAnOfflinePartnerIsRefusedUnlessAllowed() {
		Conversation conversation = conversationService.getOrCreateConversation("Alice", "Bob");
		conversationService.addMessage(conversation, TestDataBuilder.messageFrom(alice, "Bob").build());

		dialogueService.reply(alice, "hello");
		verify(notices).partnerOffline(alice, "Bob");
		verify(deliveryCoordinator, never()).processMessageDelivery(any());

		settings.getMessaging().getReply().setToOffline(true);
		dialogueService.reply(alice, "hello");
		assertEquals("Bob", delivered().getRecipientName());
	}

	private void addMessage(SocialismusPlayer sender, String recipient, Instant timestamp) {
		Conversation conversation = conversationService.getOrCreateConversation(sender.getUsername(), recipient);
		conversationService.addMessage(conversation, TestDataBuilder.messageFrom(sender, recipient).timestamp(timestamp).build());
	}

	private void online(SocialismusPlayer player) {
		when(playerRegistry.getPlayerData(player.getUsername().toLowerCase())).thenReturn(Optional.of(player));
		when(playerRegistry.getPlayerData(player.getUsername())).thenReturn(Optional.of(player));
	}

	private Message delivered() {
		ArgumentCaptor<Message> message = ArgumentCaptor.forClass(Message.class);
		verify(deliveryCoordinator, atLeastOnce()).processMessageDelivery(message.capture());

		return message.getValue();
	}
}
