package me.whereareiam.socialismus.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentUtilTest {
	private static final Component RED = Component.text("red", TextColor.color(0xFF0000));

	@Test
	void writesHexColoursTheWaySpigotReadsThem() {
		assertEquals("§x§f§f§0§0§0§0red", ComponentUtil.toLegacy(RED, true));
		assertEquals("&x&f&f&0&0&0&0red", ComponentUtil.toLegacy(RED));
	}

	@Test
	void readsBackWhatItWrote() {
		assertEquals(RED, ComponentUtil.getLEGACY_SECTION_SERIALIZER().deserialize(ComponentUtil.toLegacy(RED, true)));
	}
}
