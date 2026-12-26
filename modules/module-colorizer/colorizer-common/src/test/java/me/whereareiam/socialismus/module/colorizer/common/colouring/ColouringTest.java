package me.whereareiam.socialismus.module.colorizer.common.colouring;

import me.whereareiam.socialismus.writing.ContentEdits;
import me.whereareiam.socialismus.writing.Writing;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.colours;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColouringTest {
	private static final Gradient RED = Gradient.read(List.of("#ff0000")).orElseThrow();
	private static final Gradient GREYS = Gradient.read(List.of("#000000", "#040404")).orElseThrow();

	@Test
	void oneColorColorsTheWholeText() {
		assertEquals(Component.text("hello", RED.at(0, 1)), Colouring.colour(Component.text("hello"), RED, List.of()));
	}

	@Test
	void aGradientRunsLetterByLetterAcrossTheComponents() {
		Component written = Component.text("ab").append(Component.text("cde", null, TextDecoration.BOLD));

		Component coloured = Colouring.colour(written, GREYS, List.of());

		assertEquals(List.of("a=#000000", "b=#010101", "c=#020202", "d=#030303", "e=#040404"), colours(coloured));
		assertTrue(coloured.children().getLast().hasDecoration(TextDecoration.BOLD));
	}

	@Test
	void whatHasAColorKeepsItAndTheGradientRunsOnUnderneath() {
		Component written = Component.text("a")
				.append(Component.text("b", NamedTextColor.GOLD).append(Component.text("c")))
				.append(Component.text("de"));

		assertEquals(
				List.of("a=#000000", "bc=#ffaa00", "d=#030303", "e=#040404"),
				colours(Colouring.colour(written, GREYS, List.of()))
		);
	}

	@Test
	void whatAHandlerKeepsStaysAsItIs() {
		Component coloured = Colouring.colour(Component.text("hi @Bob!"), RED, List.of(new Writing.Part(3, 7)));

		assertEquals(List.of("hi =#ff0000", "@Bob=none", "!=#ff0000"), colours(coloured));
	}

	@Test
	void aLetterOfTwoCharsStaysWhole() {
		Component coloured = Colouring.colour(Component.text("a\uD83D\uDE00b"), GREYS, List.of());

		assertEquals(List.of("a=#000000", "\uD83D\uDE00=#020202", "b=#040404"), colours(coloured));
	}

	@Test
	void clicksAndWhatTheClientWordsStayAndTheTextSaysTheSame() {
		ClickEvent click = ClickEvent.openUrl("https://example.com");
		Component written = Component.text("see ")
				.append(Component.text("this").clickEvent(click))
				.append(Component.translatable("item.minecraft.diamond"));

		Component coloured = Colouring.colour(written, GREYS, List.of());

		assertEquals(ContentEdits.plain(written), ContentEdits.plain(coloured));
		List<Component> children = coloured.children();
		assertEquals(click, children.get(children.size() - 2).clickEvent());
		assertTrue(children.getLast().color() != null);
	}

	@Test
	void anEmptyTextStaysEmpty() {
		assertEquals(Component.empty(), Colouring.colour(Component.empty(), GREYS, List.of()));
	}
}
