package me.whereareiam.socialismus.module.dialogue.common.conversation;

import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversingTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void namingAPartnerStartsAConversationAndNamingThemAgainEndsIt() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.joins("Bob");

		dialogue.service().converse(alice, "bob");
		assertEquals(Optional.of("Bob"), partnerOf(alice));

		dialogue.service().converse(alice, "BOB");
		assertEquals(Optional.empty(), partnerOf(alice));
	}

	@Test
	void theChatOfAPlayerInConversationModeGoesToTheirPartnerAlsoWhileTheyAreAway() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.service().converse(alice, "Bob");
		dialogue.quits(bob);

		ChatReceivedEvent event = new ChatReceivedEvent(ChatMessage.builder().sender(alice).content(Component.text("hi there")).build());
		dialogue.events().call(event);

		assertTrue(event.isCancelled());
		SocialismusPlayer back = dialogue.joins("Bob");
		dialogue.service().open(back, "Alice");
		assertEquals(List.of("PM | Alice -> Bob: hi there just now"), shown(back));
	}

	@Test
	void namingAnotherPartnerMovesTheConversation() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.joins("Bob");
		dialogue.joins("Carol");

		dialogue.service().converse(alice, "Bob");
		dialogue.service().converse(alice, "Carol");

		assertEquals(Optional.of("Carol"), partnerOf(alice));
	}

	@Test
	void nobodyConversesWithThemselvesOrWithSomeoneUnknown() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		dialogue.service().converse(alice, "Alice");
		dialogue.service().converse(alice, "Nobody");

		assertEquals(Optional.empty(), partnerOf(alice));
		assertEquals(2, shown(alice).size());
	}

	@Test
	void conversationModeCanBeTurnedOff() {
		dialogue.settings().getMessaging().setConversationMode(false);
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.joins("Bob");

		dialogue.service().converse(alice, "Bob");

		assertEquals(Optional.empty(), partnerOf(alice));
	}

	private Optional<String> partnerOf(SocialismusPlayer player) {
		return dialogue.service().conversationPartner(player).map(Participant::getName);
	}
}
