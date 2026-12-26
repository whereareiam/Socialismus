package me.whereareiam.socialismus.module.warden.common.offence;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultOffenceServiceTest {
	private final TestWarden warden = new TestWarden();
	private final SocialismusPlayer alice = warden.player("Alice");

	@Test
	void offencesAreCountedPerRule_AndFoundByNameInAnyCase() {
		Instant first = warden.now();
		warden.offences.count(alice, "links");
		warden.later(Duration.ofMinutes(1));

		assertEquals(List.of(first, warden.now()), warden.offences.count(alice, "links"));
		warden.offences.count(alice, "caps");

		assertEquals(Set.of("links", "caps"), warden.offences.find("aLICE").orElseThrow().getRules().keySet());
		assertTrue(warden.offences.find("Bob").isEmpty());
	}

	@Test
	void anOffenceIsForgottenAfterItsTime() {
		warden.settings.setForgetAfter(Duration.ofDays(1));
		warden.offences.count(alice, "links");
		warden.later(Duration.ofHours(20));
		warden.offences.count(alice, "caps");
		warden.later(Duration.ofHours(5));

		assertEquals(Set.of("caps"), warden.offences.find("Alice").orElseThrow().getRules().keySet());
		assertEquals(1, warden.offences.count(alice, "links").size());
	}

	@Test
	void onlyTheLatestOffencesAreKept() {
		for (int offence = 0; offence < DefaultOffenceService.KEPT + 5; offence++) warden.offences.count(alice, "flood");

		assertEquals(DefaultOffenceService.KEPT, warden.offences.find("Alice").orElseThrow().getRules().get("flood").size());
	}

	@Test
	void aForgivenPlayerStartsFromZero() {
		warden.offences.count(alice, "links");

		assertEquals("Alice", warden.offences.forgive("alice").orElseThrow().getPlayer());
		assertTrue(warden.offences.find("Alice").isEmpty());
		assertTrue(warden.offences.forgive("Alice").isEmpty());
	}
}
