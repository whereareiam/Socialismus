package me.whereareiam.socialismus.module.warden.common.check;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Warden's own checks, each in a rule as an admin writes it.
 */
class DefaultChecksTest {
	private final TestWarden warden = new TestWarden();
	private final SocialismusPlayer alice = warden.player("Alice");
	private final SocialismusPlayer bob = warden.player("Bob");

	@Test
	void wordsInsideAHarmlessWordAreLeftAlone() {
		warden.dictionaries("{ id: insults, entries: [{ text: cunt, part: true }] }", "{ id: harmless, entries: [Scunthorpe] }")
				.rules("rules: [{ id: insults, check: { words: { in: insults, except: harmless } }, reaction: { outcome: censor } }]");

		assertEquals("Scunthorpe", warden.writes(alice, "Scunthorpe").text());
		assertEquals("Scunthorpe ***", warden.writes(alice, "Scunthorpe cunt").text());
	}

	@Test
	void linksAreFoundExceptThoseADictionaryLists() {
		warden.dictionaries("{ id: websites, entries: [example.com] }")
				.rules("rules: [{ id: links, check: { links: { except: [websites] } }, reaction: { outcome: censor } }]");

		assertEquals("shop.example.com or ***", warden.writes(alice, "shop.example.com or evil.net").text());
	}

	@Test
	void capitalsAreLoweredOnceThereAreTooMany() {
		warden.rules("rules: [{ id: caps, check: { caps: { percent: 70, minimumLength: 8 } }, reaction: { outcome: censor } }]");

		assertEquals("why are you like this?!", warden.writes(alice, "WHY are YOU LIKE THIS?!").text());
		assertEquals("Hello There Bob", warden.writes(alice, "Hello There Bob").text());
		assertEquals("OK GG", warden.writes(alice, "OK GG").text());
	}

	@Test
	void theThirdOfTheSameTextIsRepeated_HoweverItIsWritten() {
		warden.rules("rules: [{ id: repeated, check: { repeated: { times: 3, within: 1m } } }]");

		assertFalse(warden.writes(alice, "buy my stuff").isRefused());
		assertFalse(warden.writes(alice, "Buy my stuff!!").isRefused());
		assertFalse(warden.writes(alice, "hello").isRefused());
		assertFalse(warden.writes(bob, "buy my stuff").isRefused());
		assertTrue(warden.writes(alice, "BUY MY STUFF").isRefused());

		warden.later(Duration.ofMinutes(1));
		assertFalse(warden.writes(alice, "buy my stuff").isRefused());
	}

	@Test
	void aPlayerWhoWritesTooFastWaitsUntilTheySlowDown() {
		warden.rules("rules: [{ id: flood, check: { flood: { messages: 3, within: 5s } } }]");

		assertFalse(warden.writes(alice, "a").isRefused());
		assertFalse(warden.writes(alice, "b").isRefused());
		assertTrue(warden.writes(alice, "c").isRefused());
		assertFalse(warden.writes(bob, "a").isRefused());

		warden.later(Duration.ofSeconds(4));
		assertTrue(warden.writes(alice, "d").isRefused());
		warden.later(Duration.ofSeconds(5));
		assertFalse(warden.writes(alice, "e").isRefused());
	}

	@Test
	void aModulesCheckCarriesItsId_AndWardensOwnStay() {
		assertThrows(IllegalArgumentException.class, () -> warden.checks.register("toxicity", new CapsCheck()));
		warden.checks.register("plus:toxicity", new CapsCheck());
		assertThrows(IllegalArgumentException.class, () -> warden.checks.register("plus:toxicity", new CapsCheck()));

		warden.checks.unregister("caps");
		assertTrue(warden.checks.find("caps").isPresent());
	}
}
