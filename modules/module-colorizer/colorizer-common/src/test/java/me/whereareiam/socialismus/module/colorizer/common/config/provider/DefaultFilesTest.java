package me.whereareiam.socialismus.module.colorizer.common.config.provider;

import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.common.config.defaults.PalettesDefaults;
import me.whereareiam.socialismus.module.colorizer.common.config.dynamic.PalettesConfig;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.configura;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.logging;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.player;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Colorizer's palettes as a server writes them on its first start and as an administrator writes them.
 */
class DefaultFilesTest {
	@TempDir
	Path folder;

	@BeforeEach
	void setUp() {
		logging();
	}

	@Test
	void theDefaultPalettesAreWrittenReadAndBound() throws Exception {
		List<Palette> written = palettes();
		DefaultColorizerService service = service(written);

		assertEquals(18, service.palettes().size());
		assertEquals(written.size(), service.palettes().size());
		Palette sunset = service.palette("sunset").orElseThrow();
		assertEquals(List.of("#ff5f6d", "#ffc371"), sunset.getColors());
		assertFalse(service.uses(sunset, player("Alice")).passed());
		assertTrue(service.uses(sunset, player("Bob", "socialismus.colorizer.palette.sunset")).passed());
		assertTrue(service.uses(service.palette("gold").orElseThrow(), player("Alice")).passed());

		String gradients = Files.readString(folder.resolve("gradients.yml"));
		assertTrue(gradients.contains("socialismus.colorizer.palette.sunset"), gradients);
		assertFalse(gradients.contains("null"), gradients);
		assertFalse(gradients.contains("gradient:"), gradients);
	}

	@Test
	void aPaletteWrittenByHandIsReadAndStaysAsWritten() throws Exception {
		String own = """
				palettes:
				  - id: "vip"
				    colors: ["gold", "#ffffff"]
				    requires:
				      - permission: "group.vip"
				        denied: "<white>Only VIPs can use this color.</white>"
				""";
		Files.writeString(folder.resolve("own.yml"), own);

		DefaultColorizerService service = service(palettes());

		assertEquals(1, service.palettes().size());
		assertTrue(service.uses(service.palette("vip").orElseThrow(), player("Alice", "group.vip")).passed());
		assertTrue(Files.readString(folder.resolve("own.yml")).contains("Only VIPs can use this color."));
	}

	private List<Palette> palettes() {
		return ConfigFolder.read(configura(), folder, PalettesConfig.class, PalettesDefaults::files).stream()
				.flatMap(file -> file.getPalettes().stream())
				.toList();
	}
}
