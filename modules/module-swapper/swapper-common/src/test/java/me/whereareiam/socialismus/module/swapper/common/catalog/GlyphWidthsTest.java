package me.whereareiam.socialismus.module.swapper.common.catalog;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The widths are those the client of Minecraft 1.21.1 draws.
 */
class GlyphWidthsTest {
	private static final int PICTURE = 10;

	@Test
	void theLettersOfTheGameHaveTheirOwnWidths() {
		assertEquals(2 + 6 + 6 + 2 + 3 + 6 + 2, width(Component.text(":smile:")));
		assertEquals(6 + 8, width(Component.text("жЖ")));
		assertEquals(6 + 8, width(Component.text("☺❤")));
		assertEquals(8, width(Component.text("✖")));
	}

	@Test
	void aBoldCharacterIsAPixelWider_AlsoInWhatStandsInABoldText() {
		assertEquals(5, width(Component.text(" ").decorate(TextDecoration.BOLD)));
		assertEquals(7 + 6 + 7, width(Component.text("a").decorate(TextDecoration.BOLD)
				.append(Component.text("b").decoration(TextDecoration.BOLD, false))
				.append(Component.text("c"))));
	}

	@Test
	void aCharacterOfAnotherFontIsAsWideAsItIsSaidToBe() {
		Component picture = Component.text("😂").font(Key.key("server", "emojis"));

		assertEquals(PICTURE + 4 + 6, width(Component.text().append(picture).append(Component.text(" a")).build()));
		assertEquals(6, width(Component.text("a").font(Key.key("minecraft", "default"))));
	}

	private static int width(Component text) {
		return GlyphWidths.of(text, PICTURE);
	}
}
