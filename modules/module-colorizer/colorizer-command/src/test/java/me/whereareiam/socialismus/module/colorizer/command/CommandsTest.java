package me.whereareiam.socialismus.module.colorizer.command;

import me.whereareiam.socialismus.common.config.defaults.CommandsDefaults;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.api.text.GeneratedColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.command.executor.ChoiceCommand;
import me.whereareiam.socialismus.module.colorizer.command.executor.PickerCommand;
import me.whereareiam.socialismus.module.colorizer.command.executor.SetCommand;
import me.whereareiam.socialismus.module.colorizer.command.picker.Kind;
import me.whereareiam.socialismus.module.colorizer.command.picker.PalettePicker;
import me.whereareiam.socialismus.module.colorizer.command.picker.PaletteTexts;
import me.whereareiam.socialismus.module.colorizer.common.config.defaults.ColorizerCommandsDefaults;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.TEXTS;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.audience;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.colours;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.locked;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.logging;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.palette;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.player;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What {@code /color} and its subcommands do and show, over Colorizer's own service.
 */
class CommandsTest {
	private static final String PREFIX = "\uA731\u1D0F\u1D04\u026A\u1D00\u029F\u026A\uA731\u1D0D\u1D1C\uA731 | ";

	private final SocialismusPlayer alice = player("Alice");
	private final ColorizerCommands commands = new ColorizerCommandsDefaults().supply(new ColorizerCommands());
	private final ColorizerMessages messages = new GeneratedColorizerMessages();
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private DefaultColorizerService service;
	private ChoiceCommand choice;
	private PickerCommand picker;
	private SetCommand set;

	@BeforeEach
	void setUp() {
		logging();
		offer(List.of(
				palette("red", "#ff0000"),
				palette("gold", "#ffaa00"),
				palette("dawn", "#000000", "#ffffff"),
				locked("dusk", "vip", "#ff0000", "#0000ff")
		));
	}

	@Test
	void colorShowsTheColorsWithTheFirstOnePreviewed() {
		choice.choose(alice, null);

		assertEquals(
				List.of("", " Socialismus Message colors", "", "  [Colors] [Gradients]", "  [red], gold", "", "  Alice: This is how your messages look", "  [Equip]", ""),
				lines()
		);
		assertTrue(colours(shown()).contains("This is how your messages look=#ff0000"), colours(shown()).toString());
		assertEquals(List.of("/color list gradients", "/color preview gold", "/color red"), clicks(shown()));
	}

	@Test
	void aGradientIsShownInItsColorsAmongTheGradients() {
		picker.preview(alice, "dawn");

		assertEquals("  [dawn], dusk", lines().get(4));
		assertTrue(colours(shown()).contains("d=#000000"), colours(shown()).toString());
		assertEquals(List.of("/color list colors", "/color preview dusk", "/color dawn"), clicks(shown()));
	}

	@Test
	void aLockedPaletteSaysWhyInsteadOfOfferingIt() {
		picker.preview(alice, "dusk");

		assertEquals("  You may not use this color.", lines().get(7));
		assertFalse(clicks(shown()).contains("/color dusk"));
	}

	@Test
	void theWornPaletteIsShownFirstAndSaysSo() {
		service.give(alice.getUniqueId(), service.palette("dusk").orElseThrow());

		choice.choose(alice, null);

		assertEquals("  dawn, [dusk]", lines().get(4));
		assertEquals("  You write in this color", lines().get(7));
	}

	@Test
	void aLongListHasPages() {
		commands.getBehavior().setListPageSize(1);

		picker.list(alice, Kind.COLORS, 9);

		List<Component> shown = audience(alice).lines();
		assertEquals(2, shown.size());
		assertEquals("  [gold]", lines().get(4));
		assertTrue(clicks(shown.getLast()).contains("/color list colors 1"), clicks(shown.getLast()).toString());
	}

	@Test
	void aTurnedOffCommandLeavesItsTextWithoutAClick() {
		commands.getCommands().remove("color-preview");

		choice.choose(alice, null);

		assertEquals("  [red], gold", lines().get(4));
		assertEquals(List.of("/color list gradients", "/color red"), clicks(shown()));
	}

	@Test
	void withoutPalettesThePlayerIsTold() {
		offer(List.of());

		choice.choose(alice, null);

		assertEquals(List.of(PREFIX + "There are no colors to choose from."), audience(alice).shown());
	}

	@Test
	void aKindWithoutPalettesHasNoTab() {
		offer(List.of(palette("red", "#ff0000")));

		choice.choose(alice, null);
		picker.list(alice, Kind.GRADIENTS, 1);

		assertEquals("  [Colors]", lines().get(3));
		assertEquals(PREFIX + "There are no colors to choose from.", audience(alice).shown().getLast());
	}

	@Test
	void aPlayerChoosesAndTurnsOffAPalette() {
		choice.choose(alice, "RED");
		assertEquals(Optional.of("red"), service.worn(alice).map(Palette::getId));

		choice.clear(alice);
		assertEquals(Optional.empty(), service.worn(alice));

		assertEquals(
				List.of(PREFIX + "You now write in red.", PREFIX + "You write without a color of your own again."),
				audience(alice).shown()
		);
	}

	@Test
	void aLockedOrUnknownPaletteIsRefused() {
		choice.choose(alice, "dusk");
		choice.choose(alice, "pink");

		assertEquals(Optional.empty(), service.worn(alice));
		assertEquals(
				List.of(PREFIX + "You may not use this color.", PREFIX + "There is no color called pink."),
				audience(alice).shown()
		);
	}

	@Test
	void anAdminGivesAPlayerAPaletteWhateverItRequires() {
		SocialismusPlayer admin = player("Carol");
		when(players.findPlayer("Alice")).thenReturn(Optional.of(alice));

		set.set(admin, "Alice", "dusk");
		set.set(admin, "Bob", "dusk");
		set.set(admin, "Alice", "pink");

		assertEquals(Optional.of("dusk"), service.worn(alice).map(Palette::getId));
		assertEquals(List.of(PREFIX + "You now write in dusk."), audience(alice).shown());
		assertEquals(
				List.of(PREFIX + "Alice now writes in dusk.", PREFIX + "The player Bob is not online.", PREFIX + "There is no color called pink."),
				audience(admin).shown()
		);
	}

	private void offer(List<Palette> palettes) {
		Commands core = new CommandsDefaults().supply(new Commands());
		service = service(palettes);
		PaletteTexts texts = new PaletteTexts(service, messages, TEXTS, TEXTS.conditionTexts());
		PalettePicker shown = new PalettePicker(service, texts, messages, new CommandLines(() -> commands), () -> commands, () -> core);
		choice = new ChoiceCommand(service, shown, texts, messages);
		picker = new PickerCommand(service, shown, messages);
		set = new SetCommand(service, players, texts, messages);
	}

	private Component shown() {
		return audience(alice).lines().getFirst();
	}

	private List<String> lines() {
		return audience(alice).shown().getFirst().lines().map(line -> line.isBlank() ? "" : line).toList();
	}

	private static List<String> clicks(Component component) {
		List<String> clicks = new ArrayList<>();
		if (component.clickEvent() != null) clicks.add(((ClickEvent.Payload.Text) component.clickEvent().payload()).value());
		component.children().forEach(child -> clicks.addAll(clicks(child)));

		return clicks;
	}
}
