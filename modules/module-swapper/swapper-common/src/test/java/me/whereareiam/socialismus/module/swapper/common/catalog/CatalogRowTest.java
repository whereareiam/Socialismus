package me.whereareiam.socialismus.module.swapper.common.catalog;

import me.whereareiam.socialismus.common.text.TestTexts;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.TEXTS;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CatalogRowTest {
	@Test
	void eachEntryKeepsItsClick_AndTheSeparatorHasNone() {
		ClickEvent smile = ClickEvent.suggestCommand(":smile:");
		ClickEvent sad = ClickEvent.suggestCommand(":sad:");

		Component row = new CatalogRow(TEXTS).of(List.of(
				Component.text("☺ :smile:").clickEvent(smile),
				Component.text("☹ :sad:").clickEvent(sad)
		), "   ", player("Alice"));

		assertNull(row.clickEvent());
		assertEquals(List.of("☺\u00A0:smile:", "\u00A0\u00A0 ", "☹\u00A0:sad:"), row.children().stream().map(TestTexts::plain).toList());
		assertEquals(smile, row.children().getFirst().clickEvent());
		assertNull(row.children().get(1).clickEvent());
		assertEquals(sad, row.children().getLast().clickEvent());
	}
}
