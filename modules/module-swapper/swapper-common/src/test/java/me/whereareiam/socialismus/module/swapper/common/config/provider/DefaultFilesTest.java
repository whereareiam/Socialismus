package me.whereareiam.socialismus.module.swapper.common.config.provider;

import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.config.defaults.CatalogsDefaults;
import me.whereareiam.socialismus.module.swapper.common.config.defaults.SwappersDefaults;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.CatalogsConfig;
import me.whereareiam.socialismus.module.swapper.common.config.dynamic.SwappersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.configura;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.logging;
import static me.whereareiam.socialismus.module.swapper.common.TestSwapper.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Swapper's files as a server writes them on its first start and as an administrator writes them, read back and
 * written again.
 */
class DefaultFilesTest {
	private final Configura configura = configura();

	@TempDir
	Path folder;

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void theDefaultSwappersAreWrittenReadAndBound() throws Exception {
		assertEquals(List.of("emojis", "seasonal", "links", "phrases"), service(swappers()).swappers().stream().map(Swapper::getId).toList());

		String emojis = Files.readString(folder.resolve("swappers/emojis.yml"));
		assertTrue(emojis.contains("content: \"☺\""), emojis);
		assertFalse(emojis.contains("null"), emojis);
	}

	@Test
	void theDefaultCatalogShowsDefaultSwappers() throws Exception {
		Catalog catalog = ConfigFolder.read(configura, folder.resolve("catalogs"), CatalogsConfig.class, CatalogsDefaults::files).getFirst().getCatalogs().getFirst();

		assertEquals(List.of("emojis", "emoji"), catalog.getCommand().getAliases());
		assertTrue(swappers().stream().map(Swapper::getId).toList().containsAll(catalog.getShows()));

		String emojis = Files.readString(folder.resolve("catalogs/emojis.yml"));
		assertTrue(emojis.contains("separator: \"   \"") && emojis.contains("- \"  {entries}\""), emojis);
		assertFalse(emojis.contains("null") || emojis.contains("locked"), emojis);
	}

	/**
	 * A pattern keeps its backslashes, quotes and dollar signs however often the file is read and written.
	 */
	@Test
	void aPatternStaysAsWritten() throws Exception {
		Path file = folder.resolve("swappers/own.yml");
		Files.createDirectories(file.getParent());
		Files.writeString(file, """
				swappers:
				  - id: own
				    swaps:
				      - pattern: '^\\$?\\d+(\\.\\d{2})?$|"it''s"'
				        content: "money"
				      - written: [":a:"]
				        content: ["one", "two"]
				""");
		String pattern = "^\\$?\\d+(\\.\\d{2})?$|\"it's\"";

		for (int start = 0; start < 3; start++) {
			List<Swap> swaps = swappers().getFirst().getSwaps();
			assertEquals(pattern, swaps.getFirst().getPattern());
			assertEquals(List.of("money"), swaps.getFirst().getContent());
			assertEquals(List.of("one", "two"), swaps.getLast().getContent());
		}
	}

	private List<Swapper> swappers() {
		return ConfigFolder.read(configura, folder.resolve("swappers"), SwappersConfig.class, SwappersDefaults::files).stream()
				.flatMap(file -> file.getSwappers().stream())
				.toList();
	}
}
