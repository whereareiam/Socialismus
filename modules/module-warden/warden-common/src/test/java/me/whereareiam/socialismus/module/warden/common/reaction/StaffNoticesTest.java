package me.whereareiam.socialismus.module.warden.common.reaction;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static me.whereareiam.socialismus.module.warden.common.TestWarden.told;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StaffNoticesTest {
	private final TestWarden warden = new TestWarden();
	private final SocialismusPlayer staff = warden.player("Staff", "socialismus.warden.staff");
	private final SocialismusPlayer alice = warden.player("Alice");

	@BeforeEach
	void rules() {
		warden.rules("""
				rules:
				  - id: links
				    check: links
				    reaction: { notify: { staff: "{player}: {message}" } }
				    escalation: [{ offences: 5, within: 1h, reaction: { notify: { staff: "again {player}" } } }]
				""");
	}

	@Test
	void theStaffIsToldOnceWhileAPlayerGoesOn() {
		warden.notices.tell(notice("Alice", 0));
		warden.notices.tell(notice("Alice", 0));
		warden.notices.tell(notice("Bob", 0));
		warden.later(Duration.ofSeconds(10));
		warden.notices.tell(notice("Alice", 5));

		assertEquals(List.of("Alice: <red>text", "Bob: <red>text", "again Alice"), told(staff));
		assertEquals(List.of(), told(alice));
	}

	@Test
	void otherServersAreToldAsOftenAsThisOne() {
		List<StaffNotice> published = new ArrayList<>();
		warden.notices.use(published::add);

		warden.notices.tell(notice("Alice", 0));
		warden.notices.tell(notice("Alice", 0));

		assertEquals(1, published.size());
	}

	@Test
	void aNoticeOfARuleThisServerDoesNotHaveIsNotShown() {
		warden.notices.show(StaffNotice.builder().player("Alice").rules(List.of("other")).place("chat").wordedBy("other").build());

		assertEquals(List.of(), told(staff));
	}

	private static StaffNotice notice(String player, int step) {
		return StaffNotice.builder().player(player).rules(List.of("links")).place("chat global").message("<red>text").wordedBy("links").step(step).build();
	}
}
