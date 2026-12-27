package me.whereareiam.socialismus.module.dialogue.common.unread;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.common.TestDialogue;
import me.whereareiam.socialismus.store.Stores;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.eventually;
import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.lines;
import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JoinSummaryTest {
	@TempDir
	private Path folder;
	private final Stores stores = TestDialogue.stores();
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder.resolve("one"), stores);
	}

	@Test
	void namesWhoWroteAndHowMuchAWhileAfterJoining() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer carol = dialogue.joins("Carol");
		dialogue.quits(dialogue.joins("Steve"));
		dialogue.service().send(alice, "Steve", "one");
		dialogue.service().send(carol, "Steve", "two");
		dialogue.service().send(alice, "Steve", "three");

		SocialismusPlayer steve = dialogue.joins("Steve");
		assertTrue(shown(steve).isEmpty());
		dialogue.later();

		assertEquals(List.of("PM | 3 unread from Alice 2, Carol 1"), shown(steve));
		assertEquals(List.of("/unread Alice", "/unread Carol"), clicks(lines(steve).getFirst()));
	}

	@Test
	void countsThoseItDoesNotName() {
		dialogue.quits(dialogue.joins("Steve"));
		for (int i = 1; i <= 7; i++) dialogue.service().send(dialogue.joins("P" + i), "Steve", "hi");

		SocialismusPlayer steve = dialogue.joins("Steve");
		dialogue.later();
		dialogue.service().showUnread(steve);

		assertEquals("PM | 7 unread from P1 1, P2 1, P3 1, P4 1, P5 1 and 2 more", shown(steve).getFirst());
		assertEquals("/unread", clicks(lines(steve).getFirst()).getLast());
		assertEquals("PM | 7 unread from P1 1, P2 1, P3 1, P4 1, P5 1, P6 1, P7 1", shown(steve).getLast());
	}

	@Test
	void saysNothingWhenNothingWaitsOrThePlayerLeft() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Steve"));
		dialogue.service().send(alice, "Steve", "hi");
		SocialismusPlayer steve = dialogue.joins("Steve");
		dialogue.quits(steve);

		dialogue.later();

		assertTrue(shown(steve).isEmpty());
		assertEquals(2, shown(alice).size());
	}

	@Test
	void comesOnTheFirstServerOfANetworkOnly() {
		TestDialogue other = new TestDialogue(folder.resolve("two"), stores);
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.quits(dialogue.joins("Steve"));
		dialogue.service().send(alice, "Steve", "hi");
		dialogue.quits(dialogue.joins("Steve"));

		SocialismusPlayer switched = other.joins("Steve");
		eventually(() -> other.get(Departures.class).switched(switched));
		other.later();
		assertTrue(shown(switched).isEmpty());

		SocialismusPlayer rejoined = dialogue.joins("Steve");
		dialogue.later();
		assertEquals(1, shown(rejoined).size());
	}

	private static List<String> clicks(Component component) {
		List<String> clicks = new ArrayList<>();
		if (component.clickEvent() != null) clicks.add(((net.kyori.adventure.text.event.ClickEvent.Payload.Text) component.clickEvent().payload()).value());
		component.children().forEach(child -> clicks.addAll(clicks(child)));

		return clicks;
	}
}
