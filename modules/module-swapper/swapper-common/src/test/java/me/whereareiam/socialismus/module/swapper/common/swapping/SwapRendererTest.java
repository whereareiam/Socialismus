package me.whereareiam.socialismus.module.swapper.common.swapping;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.TEXTS;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swap;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwapRendererTest {
	private final SocialismusPlayer alice = player("Alice");
	private final SwapRenderer renderer = new SwapRenderer(TEXTS);

	@Test
	void theHoverShowsWhatWasTyped() {
		Swap smile = swap("☺", ":)");
		Swapper emojis = swapper("emojis", smile).toBuilder().hover("<gray>Typed {matched}").build();

		SwapRenderer.Replacement replacement = renderer.replacement(emojis, smile, ":)", alice);

		assertEquals("☺", TestTexts.plain(replacement.content()));
		HoverEvent<?> hover = replacement.content().hoverEvent();
		assertEquals("Typed :)", TestTexts.plain((Component) hover.value()));
		assertFalse(replacement.styled());
	}

	@Test
	void aContentWithLooksOfItsOwnIsStyled() {
		Swap heart = swap("<red>❤</red>", "<3");

		assertTrue(renderer.replacement(swapper("emojis", heart), heart, "<3", alice).styled());
	}

	@Test
	void aLinkOpensWhatWasTyped() {
		Swap link = swap("<click:open_url:\"{matched}\">{matched}</click>", "x");
		String typed = "https://example.com/it's?a=1&b=:)";

		Component content = renderer.replacement(swapper("links", link), link, typed, alice).content();

		assertEquals(typed, TestTexts.plain(content));
		assertEquals(ClickEvent.openUrl(typed), click(content));
	}

	@Test
	void whatIsNoAddressStaysTextWithoutAClick() {
		Swap link = swap("<click:open_url:\"{matched}\">{matched}</click>", "x");
		String typed = "https://example.com/\"<red>|";

		Component content = renderer.replacement(swapper("links", link), link, typed, alice).content();

		assertEquals(typed, TestTexts.plain(content));
	}

	@Test
	void aBackslashStays() {
		Swap shrug = swap("¯\\_(ツ)_/¯", ":shrug:");

		assertEquals("¯\\_(ツ)_/¯", TestTexts.plain(renderer.replacement(swapper("phrases", shrug), shrug, ":shrug:", alice).content()));
	}

	@Test
	void oneOfSeveralContentsIsPicked() {
		Swap dice = Swap.builder().written(List.of(":dice:")).content(List.of("⚀", "⚁")).build();
		Set<String> picked = new HashSet<>();
		for (int roll = 0; roll < 200; roll++)
			picked.add(TestTexts.plain(renderer.replacement(swapper("dice", dice), dice, ":dice:", alice).content()));

		assertEquals(Set.of("⚀", "⚁"), picked);
		assertEquals("⚀ ⚁", TestTexts.plain(renderer.contents(dice, ":dice:", alice)));
	}

	private static ClickEvent click(Component content) {
		if (content.clickEvent() != null) return content.clickEvent();

		return content.children().stream().map(SwapRendererTest::click).filter(Objects::nonNull).findFirst().orElse(null);
	}
}
