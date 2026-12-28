package me.whereareiam.socialismus.module.swapper.common.catalog;

import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogCommand;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogMessage;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.api.text.GeneratedSwapperMessages;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperConditions;
import me.whereareiam.socialismus.module.swapper.common.swapping.SwapRenderer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.TEXTS;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.logging;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.pattern;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.player;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.service;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.shown;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swap;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.swapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultCatalogServiceTest {
	private final SocialismusPlayer alice = player("Alice");
	private final Swapper emojis = swapper("emojis", swap("☺", ":smile:", ":)"), swap("★", ":star:"));
	private final Swapper vip = swapper("vip", swap("♛", ":crown:")).toBuilder().requires(ConditionLists.permission("vip")).build();

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void aCatalogListsItsSwappersInItsOrder() {
		catalogs(catalog("{written} (VIP)", "vip", "emojis"), emojis, vip).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", ":crown:\u00A0(VIP)", "☺\u00A0-\u00A0:smile:\u00A0:)", "★\u00A0-\u00A0:star:"), lines(alice));
	}

	@Test
	void whatAPlayerMayNotUseIsHiddenWithoutALockedFormat() {
		catalogs(catalog(null, "vip", "emojis"), emojis, vip).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", "☺\u00A0-\u00A0:smile:\u00A0:)", "★\u00A0-\u00A0:star:"), lines(alice));
	}

	@Test
	void aLongCatalogHasPages() {
		DefaultCatalogService service = catalogs(changed(catalog(null, "emojis"), message -> message.perPage(1)), emojis);

		service.show(alice, "emojis", 7);

		assertEquals(List.of("Emojis", "★\u00A0-\u00A0:star:"), lines(alice).subList(0, 2));
		assertTrue(lines(alice).getLast().contains("2/2"), lines(alice).toString());
	}

	/**
	 * The client wraps a line at a normal space, so a row has one only after each separator.
	 */
	@Test
	void entriesInARowWrapOnlyBetweenThem() {
		catalogs(row("   ", "{content} {written}"), emojis).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", "☺\u00A0:smile:\u00A0\u00A0 ★\u00A0:star:"), lines(alice));
	}

	@Test
	void theLineOfTheEntriesIsRepeatedForEachRow_WithWhatStandsBeside() {
		Catalog catalog = changed(catalog(null, "emojis"), message -> message.format(List.of(" ", "  > {entries} <", "end")).entry("{written}"));

		catalogs(catalog, emojis).show(alice, "emojis", 1);

		assertEquals(List.of(" \n  > :smile: <\n  > :star: <\nend"), shown(alice));
	}

	@Test
	void thePagesStandWhereTheFormatPutsThem() {
		Catalog catalog = changed(catalog(null, "emojis"), message -> message.perPage(1).format(List.of("{pages}", "{entries}")).entry("{written}"));

		catalogs(catalog, emojis).show(alice, "emojis", 1);

		assertEquals(List.of(" Page [1/2] »", ":smile:"), lines(alice));
	}

	@Test
	void aBlankSeparatorOrFormatIsNoError() {
		catalogs(row(null, "{written}"), emojis).show(alice, "emojis", 1);
		catalogs(changed(row(" ", "{written}"), message -> message.format(null)), emojis).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", ":smile::star:"), lines(alice).subList(0, 2));
		assertTrue(lines(alice).getLast().endsWith("There is nothing here you can write."), lines(alice).toString());
	}

	@Test
	void aRowWrapsAfterItsSeparator() {
		catalogs(row("<gray> | ", "{written}"), emojis).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", ":smile:\u00A0| :star:"), lines(alice));
	}

	@Test
	void aRowHasPagesOfEntries() {
		catalogs(changed(row("   ", "{written}"), message -> message.perPage(1)), emojis).show(alice, "emojis", 2);

		assertEquals(List.of("Emojis", ":star:"), lines(alice).subList(0, 2));
		assertTrue(lines(alice).getLast().contains("2/2"), lines(alice).toString());
	}

	/**
	 * The second swap of every row starts at the same pixel, whatever stands before it.
	 */
	@Test
	void theSwapsOfARowStandInColumns() {
		Swapper pictures = swapper("emojis",
				swap("<font:server:emojis>😂</font>", ":joy:"), swap("<font:server:emojis>👍</font>", ":thumbsup:"),
				swap("<font:server:emojis>🔥</font>", ":fire:"), swap("<font:server:emojis>⭐</font>", ":star:"),
				swap("<font:server:emojis>❄</font>", ":snowflake:"), swap("☺", ":smile:")
		).toBuilder().glyphWidth(11).build();
		Catalog catalog = changed(row(" ", "{content} {written}"), message -> message.format(List.of("<bold>{entries}</bold>")).columns(true));

		catalogs(catalog, pictures).show(alice, "emojis", 1);

		assertEquals(List.of(":joy:", ":fire:", ":snowflake:"), lines(alice).stream().map(line -> line.split(" ")[1]).toList());
		List<Integer> starts = secondSwaps(((RecordingAudience) alice.getAudience()).lines().getFirst(), "👍⭐☺", 11);
		assertEquals(3, starts.size());
		assertEquals(1, Set.copyOf(starts).size(), starts.toString());
	}

	@Test
	void anEntryShowsTheFirstOfSeveral_UnlessItAsksForAll() {
		Swapper dice = swapper("emojis", Swap.builder().written(List.of(":dice:", ":die:")).content(List.of("⚀", "⚁")).build());

		catalogs(row(" ", "{content} {written} of {contents} {forms}"), dice).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", "⚀\u00A0:dice:\u00A0of\u00A0⚀\u00A0⚁\u00A0:dice:\u00A0:die:"), lines(alice));
	}

	@Test
	void aPatternIsListedByItsExample() {
		Swap named = pattern("<{matched}>", "https?://\\S+").toBuilder().example("https://example.com").build();
		catalogs(catalog(null, "links"), swapper("links", named, pattern("*", "secret"))).show(alice, "emojis", 1);

		assertEquals(List.of("Emojis", "<https://example.com>\u00A0-\u00A0https://example.com"), lines(alice));
	}

	@Test
	void aCatalogWithNothingForAPlayerSaysSo() {
		catalogs(catalog(null, "vip"), vip).show(alice, "emojis", 1);

		assertTrue(lines(alice).getFirst().endsWith("There is nothing here you can write."), lines(alice).toString());
	}

	// How far into its line each of the given pictures starts.
	private static List<Integer> secondSwaps(Component message, String pictures, int glyphWidth) {
		List<Integer> starts = new ArrayList<>();
		TextComponent.Builder before = Component.text();
		for (Component character : characters(message, Style.empty())) {
			String text = TestTexts.plain(character);
			if (pictures.contains(text)) starts.add(GlyphWidths.of(before.build(), glyphWidth));
			if (text.equals("\n")) before = Component.text();
			else before.append(character);
		}

		return starts;
	}

	private static List<Component> characters(Component text, Style around) {
		Style style = text.style().merge(around, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
		List<Component> characters = new ArrayList<>();
		if (text instanceof TextComponent own)
			own.content().codePoints().forEach(each -> characters.add(Component.text(Character.toString(each), style)));
		text.children().forEach(child -> characters.addAll(characters(child, style)));

		return characters;
	}

	private static Catalog catalog(String locked, String... shows) {
		return Catalog.builder()
				.id("emojis")
				.command(CatalogCommand.builder().aliases(List.of("emojis")).build())
				.shows(List.of(shows))
				.message(CatalogMessage.builder()
						.format(List.of("<gold>Emojis", "{entries}", "{pages}"))
						.entry("{contents} - {forms}")
						.locked(locked)
						.build())
				.build();
	}

	private static Catalog row(String separator, String entry) {
		return changed(catalog(null, "emojis"), message -> message.perRow(2).separator(separator).entry(entry));
	}

	private static Catalog changed(Catalog catalog, UnaryOperator<CatalogMessage.CatalogMessageBuilder> change) {
		return catalog.toBuilder().message(change.apply(catalog.getMessage().toBuilder()).build()).build();
	}

	private static List<String> lines(SocialismusPlayer player) {
		return shown(player).stream().flatMap(message -> message.lines()).toList();
	}

	private static DefaultCatalogService catalogs(Catalog catalog, Swapper... swappers) {
		SwapperConditions service = service(List.of(swappers));
		GeneratedSwapperMessages messages = new GeneratedSwapperMessages();
		Commands commands = new Commands();
		Commands.Behavior behavior = new Commands.Behavior();
		behavior.setPagination(new Commands.Behavior.Pagination());
		commands.setBehavior(behavior);

		return new DefaultCatalogService(
				() -> List.of(catalog),
				service,
				new CatalogEntries(service, new SwapRenderer(TEXTS), messages, TEXTS),
				new CatalogLayout(new CatalogRow(TEXTS), new CatalogColumns(TEXTS), TEXTS),
				messages,
				() -> commands
		);
	}
}
