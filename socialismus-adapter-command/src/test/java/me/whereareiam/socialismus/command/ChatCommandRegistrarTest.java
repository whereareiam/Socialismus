package me.whereareiam.socialismus.command;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.chat.ChatTrigger;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.trigger.CommandChatTrigger;
import me.whereareiam.socialismus.model.chat.trigger.SymbolChatTrigger;
import me.whereareiam.socialismus.service.CommandService;
import me.whereareiam.socialismus.service.chat.ChatCommandService;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.type.chat.TriggerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatCommandRegistrarTest {
	private final ChatContainerService chats = mock(ChatContainerService.class);
	private final CommandService commands = mock(CommandService.class);
	private final ChatCommandRegistrar registrar = new ChatCommandRegistrar(chats, mock(ChatCommandService.class), commands);

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void aChatsCommandsAreTheAliasesOfOne() {
		register(chat("staff", 0, command("Staff"), command(" sc "), command(""), command("staff")));

		assertEquals(List.of("staff", "sc"), aliases("staff"));
	}

	@Test
	void aChatWithoutACommandGetsNone() {
		register(chat("global", 0, SymbolChatTrigger.builder().type(TriggerType.SYMBOL).symbol("!").build()));

		verify(commands, never()).registerCommandInstance(any(), any(), any());
	}

	@Test
	void theChatOfHigherPriorityKeepsACommandTwoChatsName() {
		register(chat("local", 0, command("say"), command("l")), chat("global", 1, command("say")));

		assertEquals(List.of("say"), aliases("global"));
		assertEquals(List.of("l"), aliases("local"));
	}

	private void register(InternalChat... held) {
		when(chats.getChats()).thenReturn(Set.of(held));

		registrar.initialize();
	}

	private List<String> aliases(String chat) {
		ArgumentCaptor<CommandDefinition> definition = ArgumentCaptor.forClass(CommandDefinition.class);
		verify(commands).registerCommandInstance(eq("chat:" + chat), definition.capture(), any());

		return definition.getValue().getAliases();
	}

	private static InternalChat chat(String id, int priority, ChatTrigger... triggers) {
		return InternalChat.builder().id(id).priority(priority).triggers(List.of(triggers)).build();
	}

	private static CommandChatTrigger command(String name) {
		return CommandChatTrigger.builder().type(TriggerType.COMMAND).command(name).build();
	}
}
