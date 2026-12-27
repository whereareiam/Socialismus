package me.whereareiam.socialismus.module.roomster.common.chat;

import me.whereareiam.conditia.model.NoSettings;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.chat.recipient.RecipientsSelectedEvent;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.chat.render.ChatRenderContext;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.RolePlace;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomReference;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.module.roomster.common.condition.MemberCondition;
import me.whereareiam.socialismus.service.spy.SpyTopic;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoomMessagesTest {
	@TempDir
	Path folder;
	private TestRoomster roomster;
	private SocialismusPlayer alice;
	private SocialismusPlayer bob;
	private RoomMessages messages;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		alice = roomster.player("Alice");
		bob = roomster.player("Bob");
		messages = roomster.get(RoomMessages.class);
		when(roomster.chats().getChat("rooms")).thenAnswer(call -> Optional.of(chat()));
		roomster.get(RoomsChat.class).add();
	}

	@Test
	void whatIsWrittenCarriesTheCurrentRoom() {
		Room room = roomster.room("raid", alice);

		roomster.get(RoomActions.class).write(alice, "ready?");

		ArgumentCaptor<ChatMessage> written = ArgumentCaptor.forClass(ChatMessage.class);
		verify(roomster.coordination()).coordinate(written.capture());
		assertEquals("rooms", written.getValue().getChat().getId());
		assertEquals(room.getId(), written.getValue().getAttribute(RoomReference.ATTRIBUTE).orElseThrow().room());
	}

	@Test
	void aMessageOfTheChatsSymbolEntersTheCurrentRoom() {
		Room room = roomster.room("raid", alice);

		ChatMessage message = messages.enter(message(alice));

		assertFalse(message.isCancelled());
		assertEquals(RoomReference.to(room), message.getAttribute(RoomReference.ATTRIBUTE).orElseThrow());
		assertEquals(SpyTopic.of("rooms", "raid"), message.getAttribute(SpyTopic.ATTRIBUTE).orElseThrow());
	}

	@Test
	void whatIsWrittenIsConfidentialOnlyInAPrivateRoom() {
		Room room = roomster.room("raid", alice);
		assertTrue(messages.enter(message(alice)).isConfidential());

		roomster.get(Rooms.class).show(room, RoomVisibility.PUBLIC);
		assertFalse(messages.enter(message(alice)).isConfidential());
	}

	@Test
	void whoIsInNoRoomIsTold() {
		assertTrue(messages.enter(message(bob)).isCancelled());
		assertTrue(told(bob).contains("You are in no room."), told(bob));
	}

	@Test
	void aRoleWithoutTheRightMayNotWrite() {
		Room room = roomster.room("raid", alice, bob);
		roomster.get(RoomRoles.class).add(new RoomRole("quiet", "Quiet", List.of()), RolePlace.below("member"));
		roomster.get(Rooms.class).assign(room, bob.getUniqueId(), "quiet");

		assertTrue(messages.enter(message(bob)).isCancelled());
		assertTrue(told(bob).contains("You may not write in the room raid."), told(bob));
	}

	@Test
	void whatAnotherServerSentIsLeftAlone() {
		when(alice.isHostedHere()).thenReturn(false);

		assertFalse(messages.enter(message(alice)).isCancelled());
	}

	@Test
	void whoMutedTheRoomDoesNotSeeIt() {
		roomster.room("raid", alice, bob);
		roomster.get(RoomActions.class).mute(bob, "raid");
		ChatMessage message = messages.enter(message(alice));
		RecipientsSelectedEvent event = new RecipientsSelectedEvent(message, new ArrayList<>(List.of(alice, bob)), false);

		messages.onRecipients(event);

		assertEquals(List.of(alice), List.copyOf(event.getNewRecipients()));
	}

	@Test
	void onlyMembersAreReached() {
		SocialismusPlayer carol = roomster.player("Carol");
		roomster.room("raid", alice, bob);
		ChatMessage message = messages.enter(message(alice));
		MemberCondition condition = roomster.get(MemberCondition.class);

		assertTrue(condition.holds(bob, message, NoSettings.INSTANCE).passed());
		assertFalse(condition.holds(carol, message, NoSettings.INSTANCE).passed());
	}

	@Test
	void theFormatShowsTheRoom() {
		roomster.room("raid", alice);
		ChatMessage message = messages.enter(message(alice));
		FormattedChatMessage formatted = FormattedChatMessage.builder().sender(alice).recipients(List.of()).build();
		formatted.setAttribute(RoomReference.ATTRIBUTE, message.getAttribute(RoomReference.ATTRIBUTE).orElseThrow());

		Component name = roomster.get(RoomPlaceholder.class).resolve(new ChatRenderContext(formatted, alice));

		assertEquals("raid", TestTexts.plain(name));
	}

	private static ChatMessage message(SocialismusPlayer sender) {
		return ChatMessage.builder()
				.id(1)
				.sender(sender)
				.recipients(new ArrayList<>())
				.content(Component.text("hi"))
				.chat(chat())
				.build();
	}

	private static InternalChat chat() {
		return InternalChat.builder().id("rooms").build();
	}
}
