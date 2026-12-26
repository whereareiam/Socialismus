package me.whereareiam.socialismus.common.container;

import me.whereareiam.socialismus.common.chat.condition.DefaultChatConditions;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatRemovedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatSettings;
import me.whereareiam.socialismus.util.EventUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * The chats of the chats document beside those a module adds.
 */
class ChatContainerTest {
	private final List<Chat> document = new ArrayList<>(List.of(chat("global", 1)));
	private final DefaultChatConditions conditions = mock(DefaultChatConditions.class);
	private final EventManager events = mock(EventManager.class);
	private final ChatContainer container = new ChatContainer(() -> document, ChatSettings::new, conditions, events);

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		EventUtil.initialize(events);
		container.load();
	}

	@Test
	void anAddedChatStaysAcrossAReload() {
		container.addChat(chat("rooms", 1));

		container.load();

		assertTrue(container.hasChat("rooms"));
		assertTrue(container.hasChat("global"));
	}

	@Test
	void aRemovedChatIsNotBackAfterAReload() {
		container.addChat(chat("rooms", 1));

		container.removeChat("rooms");
		container.load();

		assertFalse(container.hasChat("rooms"));
		verify(events).call(any(ChatRemovedEvent.class));
		verify(conditions).forget("rooms");
	}

	@Test
	void aChatOfTheDocumentHidesAnAddedOneOfItsId() {
		container.addChat(chat("global", 2));
		assertEquals(1, container.getChat("global").orElseThrow().getPriority());

		container.removeChat("global");

		assertEquals(1, container.getChat("global").orElseThrow().getPriority());
	}

	private static Chat chat(String id, int priority) {
		return Chat.builder().id(id).priority(priority).enabled(true).build();
	}
}
