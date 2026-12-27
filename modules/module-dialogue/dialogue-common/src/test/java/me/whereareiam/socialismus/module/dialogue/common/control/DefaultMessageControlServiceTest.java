package me.whereareiam.socialismus.module.dialogue.common.control;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultMessageControlServiceTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void togglesPrivateMessagesOffAndBackOn() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		control().toggleMessages(alice);
		assertTrue(messagesOff(alice));

		control().toggleMessages(alice);
		assertFalse(messagesOff(alice));
	}

	@Test
	void togglingCanBeTurnedOff() {
		dialogue.settings().getControl().getToggle().setEnabled(false);
		SocialismusPlayer alice = dialogue.joins("Alice");

		control().toggleMessages(alice);

		assertFalse(messagesOff(alice));
	}

	@Test
	void ignoresAPlayerWhoIsAwayAndStopsWhenTheyAreNamedAgain() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		dialogue.quits(bob);

		control().ignore(alice, "bob");
		assertEquals(List.of(Participant.of(bob)), ignored(alice));

		control().ignore(alice, "BOB");
		assertTrue(ignored(alice).isEmpty());
	}

	@Test
	void whoTookTheNameOfSomeoneIgnoredIsIgnoredOnTheirOwn() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		control().ignore(alice, "Bob");
		dialogue.quits(bob);
		dialogue.joins(bob.getUniqueId(), "Robert");
		SocialismusPlayer taker = dialogue.joins(UUID.randomUUID(), "Bob");

		control().ignore(alice, "Bob");

		assertEquals(List.of(Participant.of(bob), Participant.of(taker)), ignored(alice));
	}

	@Test
	void aPlayerWhoMeetsTheExemptionCannotBeIgnored() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.joins("Bob", "socialismus.dialogue.ignore.exempt");

		control().ignore(alice, "Bob");

		assertTrue(ignored(alice).isEmpty());
		assertEquals(1, shown(alice).size());
	}

	@Test
	void nobodyIgnoresThemselvesOrSomeoneUnknown() {
		SocialismusPlayer alice = dialogue.joins("Alice");

		control().ignore(alice, "Alice");
		control().ignore(alice, "Nobody");

		assertTrue(ignored(alice).isEmpty());
		assertEquals(2, shown(alice).size());
	}

	@Test
	void listsThoseIgnoredByTheirCurrentNames() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		control().ignore(alice, "Bob");
		dialogue.quits(bob);
		dialogue.quits(dialogue.joins(bob.getUniqueId(), "Robert"));

		control().showIgnored(alice);

		assertTrue(shown(alice).getLast().contains("Robert"));
	}

	private MessageControlService control() {
		return dialogue.get(MessageControlService.class);
	}

	private List<Participant> ignored(SocialismusPlayer player) {
		return dialogue.get(CurrentMessaging.class).ignores().ignored(player.getUniqueId());
	}

	private boolean messagesOff(SocialismusPlayer player) {
		return dialogue.get(CurrentMessaging.class).preferences().get(player.getUniqueId()).isMessagesOff();
	}
}
