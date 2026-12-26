package me.whereareiam.socialismus.module.colorizer.common.colouring;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradientTest {
	@Test
	void colorsAreReadByCodeAndByName() {
		assertEquals(TextColor.color(0xff5f6d), Gradient.read(List.of("#FF5F6D")).orElseThrow().at(0, 1));
		assertEquals(TextColor.color(NamedTextColor.GOLD), TextColor.color(Gradient.read(List.of(" Gold ")).orElseThrow().at(0, 1)));
	}

	@Test
	void anythingElseIsNoGradient() {
		assertTrue(Gradient.read(null).isEmpty());
		assertTrue(Gradient.read(List.of()).isEmpty());
		assertTrue(Gradient.read(List.of("#ff5f6d", "sunny")).isEmpty());
		assertTrue(Gradient.read(List.of("#ff5f6")).isEmpty());
		assertTrue(Gradient.read(Arrays.asList("red", null)).isEmpty());
	}

	@Test
	void aGradientStartsWithItsFirstColorPassesEachAndEndsWithItsLast() {
		Gradient gradient = Gradient.read(List.of("#000000", "#ffffff", "#ff0000")).orElseThrow();

		assertEquals(TextColor.fromHexString("#000000"), gradient.at(0, 5));
		assertEquals(TextColor.fromHexString("#808080"), gradient.at(1, 5));
		assertEquals(TextColor.fromHexString("#ffffff"), gradient.at(2, 5));
		assertEquals(TextColor.fromHexString("#ff0000"), gradient.at(4, 5));
		assertEquals(TextColor.fromHexString("#000000"), gradient.at(0, 1));
	}
}
