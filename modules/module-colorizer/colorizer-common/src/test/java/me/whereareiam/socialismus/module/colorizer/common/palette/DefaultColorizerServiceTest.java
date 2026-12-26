package me.whereareiam.socialismus.module.colorizer.common.palette;

import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.locked;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.logging;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.palette;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.player;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class DefaultColorizerServiceTest {
	private final SocialismusPlayer alice = player("Alice");

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void onlyPalettesPlayersCanUseAreOnOffer() {
		DefaultColorizerService service = service(List.of(
				palette("red", "#ff0000"),
				Palette.builder().id("off").enabled(false).colors(List.of("#ff0000")).build(),
				palette("RED", "#00ff00"),
				palette("two words", "#ff0000"),
				palette("mistyped", "#ff00"),
				palette("empty"),
				Palette.builder().colors(List.of("#ff0000")).build()
		));

		assertEquals(List.of("red"), ids(service));
		assertEquals("red", service.palette("Red").orElseThrow().getId());
	}

	@Test
	void aPlayerOnlyChoosesWhatTheyMayUse() {
		DefaultColorizerService service = service(List.of(palette("red", "#ff0000"), locked("blue", "vip", "#0000ff")));

		assertTrue(service.choose(alice, service.palette("red").orElseThrow()).passed());
		assertFalse(service.choose(alice, service.palette("blue").orElseThrow()).passed());

		assertEquals(Optional.of("red"), service.worn(alice).map(Palette::getId));
	}

	@Test
	void aGivenPaletteIsWornUntilThePlayerChoosesAnotherOrNone() {
		DefaultColorizerService service = service(List.of(palette("red", "#ff0000"), locked("blue", "vip", "#0000ff")));

		service.give(alice.getUniqueId(), service.palette("blue").orElseThrow());
		assertEquals(Optional.of("blue"), service.worn(alice).map(Palette::getId));

		service.choose(alice, service.palette("red").orElseThrow());
		assertEquals(Optional.of("red"), service.worn(alice).map(Palette::getId));

		service.clear(alice.getUniqueId());
		assertEquals(Optional.empty(), service.worn(alice));
		assertEquals(Optional.empty(), service.chosen(alice.getUniqueId()));
	}

	@Test
	void aReloadOffersThePalettesAsTheyAreNowAndKeepsTheChoice() {
		List<Palette> palettes = new ArrayList<>(List.of(palette("red", "#ff0000")));
		DefaultColorizerService service = service(palettes);
		service.choose(alice, service.palette("red").orElseThrow());

		palettes.set(0, palette("green", "#00ff00"));
		service.onReloaded(mock(PluginReloadedEvent.class));
		assertEquals(List.of("green"), ids(service));
		assertEquals(Optional.empty(), service.worn(alice));

		palettes.add(palette("red", "#ff0000"));
		service.onReloaded(mock(PluginReloadedEvent.class));
		assertEquals(Optional.of("red"), service.worn(alice).map(Palette::getId));
	}

	@Test
	void aListThatCannotBeBoundStopsTheStartAndLeavesAReloadAsItWas() {
		Palette broken = Palette.builder().id("broken").colors(List.of("#ff0000")).requires(ConditionLists.of("moon", "full")).build();
		assertThrows(ConditionException.class, () -> service(List.of(broken)));

		List<Palette> palettes = new ArrayList<>(List.of(palette("red", "#ff0000")));
		DefaultColorizerService service = service(palettes);
		palettes.add(broken);
		service.onReloaded(mock(PluginReloadedEvent.class));

		assertEquals(List.of("red"), ids(service));
	}

	private static List<String> ids(DefaultColorizerService service) {
		return service.palettes().stream().map(Palette::getId).toList();
	}
}
