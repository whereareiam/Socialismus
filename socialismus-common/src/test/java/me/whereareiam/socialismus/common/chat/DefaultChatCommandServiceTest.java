package me.whereareiam.socialismus.common.chat;

import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.common.condition.type.PermissionCondition;
import me.whereareiam.socialismus.common.condition.type.recording.CooldownCondition;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.trigger.CommandChatTrigger;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatConditions;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatPlaces;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.type.chat.TriggerType;
import me.whereareiam.socialismus.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultChatCommandServiceTest {
	private static final String PREFIX = "ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | ";
	private static final String SWITCHED = PREFIX + "You now write in staff chat. Type /staff again to stop.";
	private static final String SWITCHED_BACK = PREFIX + "You no longer write in staff chat.";

	private final TestTexts texts = TestTexts.of();
	private final RecordingAudience audience = new RecordingAudience();
	private final SocialismusPlayer alice = texts.sending(mock(SocialismusPlayer.class));
	private final InternalChat staff = InternalChat.builder()
			.id("staff")
			.triggers(List.of(command("staff"), command("sc")))
			.build();

	private final ChatContainerService chats = mock(ChatContainerService.class);
	private final ChatConditions conditions = mock(ChatConditions.class);
	private final ChatPlaces places = mock(ChatPlaces.class);
	private final ChatCoordinationService coordination = mock(ChatCoordinationService.class);
	private final DefaultChatFocus focus = new DefaultChatFocus(mock(PlayerRegistry.class), mock(EventManager.class));
	private final DefaultChatCommandService service = new DefaultChatCommandService(
			chats, conditions, new DefaultConditionTexts(texts), coordination, focus, new GeneratedChatMessages()
	);

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		when(alice.getUniqueId()).thenReturn(UUID.randomUUID());
		when(alice.getAudience()).thenReturn(audience);
		when(chats.getChat(any())).thenReturn(Optional.empty());
		when(chats.getChat("staff")).thenReturn(Optional.of(staff));
		when(conditions.of(any())).thenReturn(Optional.of(places));
		when(places.writes(any())).thenReturn(new Verdict.Passed());
	}

	@Test
	void whatACommandWritesNamesItsChatAndItsTrigger() {
		service.write(alice, "staff", "!hello");

		ArgumentCaptor<ChatMessage> written = ArgumentCaptor.forClass(ChatMessage.class);
		verify(coordination).coordinate(written.capture());
		assertSame(staff, written.getValue().getChat());
		assertEquals(TriggerType.COMMAND, written.getValue().getTrigger().getType());
		assertEquals("!hello", ComponentUtil.toPlain(written.getValue().getContent()));
	}

	@Test
	void aChatWithoutACommandTakesNothing() {
		when(chats.getChat("staff")).thenReturn(Optional.of(InternalChat.builder().id("staff").triggers(List.of()).build()));

		service.write(alice, "staff", "hello");
		service.toggle(alice, "staff");

		verifyNoInteractions(coordination);
		String unknown = PREFIX + "There is no chat called staff.";
		assertEquals(List.of(unknown, unknown), audience.shown());
	}

	@Test
	void theCommandAloneSwitchesThereAndBack() {
		service.toggle(alice, "staff");
		ChatMessage message = written();
		assertTrue(focus.current(alice).orElseThrow().take(message));
		assertSame(staff, message.getChat());

		service.toggle(alice, "staff");
		assertTrue(focus.current(alice).isEmpty());
		assertEquals(List.of(SWITCHED, SWITCHED_BACK), audience.shown());
	}

	@Test
	void aPlayerTheChatDoesNotTakeIsToldWhyAndNotSwitched() {
		when(places.writes(any())).thenReturn(failed("permission", ConditionParts.SENDER, new PermissionCondition.Missing(List.of("chat.staff"))));

		service.toggle(alice, "staff");

		assertTrue(focus.current(alice).isEmpty());
		assertEquals(List.of(PREFIX + "You may not write in staff chat."), audience.shown());
	}

	@Test
	void aRunningCooldownOrARuleAboutTheTextDoesNotKeepThePlayerOut() {
		when(places.writes(any())).thenReturn(failed("cooldown", ConditionParts.SENDER, new CooldownCondition.Waiting(Duration.ofSeconds(5))));
		service.toggle(alice, "staff");
		assertTrue(focus.current(alice).isPresent());
		focus.leave(alice);

		when(places.writes(any())).thenReturn(failed("content", ConditionParts.MESSAGE, null));
		service.toggle(alice, "staff");
		assertTrue(focus.current(alice).isPresent());
	}

	@Test
	void whatIsWrittenInAChatAReloadTookAwayIsSentNowhere() {
		service.toggle(alice, "staff");
		when(chats.getChat("staff")).thenReturn(Optional.empty());

		assertFalse(focus.current(alice).orElseThrow().take(written()));

		assertTrue(focus.current(alice).isEmpty());
		assertEquals(List.of(SWITCHED, SWITCHED_BACK), audience.shown());
	}

	private ChatMessage written() {
		return ChatMessage.builder().sender(alice).content(Component.text("hello")).build();
	}

	private static Verdict failed(String type, Part<?> part, @Nullable Reason reason) {
		return new Verdict.Failed("chats.staff.requires[0]." + type, type, List.of(part), Optional.ofNullable(reason));
	}

	private static CommandChatTrigger command(String name) {
		return CommandChatTrigger.builder().type(TriggerType.COMMAND).command(name).build();
	}
}
