package me.whereareiam.socialismus.module.warden.common.config.provider;

import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import me.whereareiam.socialismus.module.warden.common.config.RulesConfig;
import me.whereareiam.socialismus.module.warden.common.config.defaults.DictionariesDefaults;
import me.whereareiam.socialismus.module.warden.common.config.defaults.RulesDefaults;
import me.whereareiam.socialismus.module.warden.common.config.defaults.WardenSettingsDefaults;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static me.whereareiam.socialismus.module.warden.common.TestWarden.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The default files as a server writes them on its first start and reads them back.
 */
class DefaultFilesTest {
	private final Configura configura = TestWarden.CONFIGURA;

	@TempDir
	Path folder;

	@Test
	void theDefaultRulesWorkAsTheyAreWritten() throws IOException {
		TestWarden warden = server();
		SocialismusPlayer alice = warden.player("Alice");
		SocialismusPlayer staff = warden.player("Staff", "socialismus.warden.staff");

		assertEquals("what the *** is going on", warden.writes(alice, "WHAT THE FUCK IS GOING ON").text());
		assertTrue(warden.writes(alice, "join evil.net").isRefused());
		assertEquals("our site is example.com", warden.writes(alice, "our site is example.com").text());
		assertEquals(List.of("You may not send links or addresses."), told(alice));
		assertEquals(List.of("Alice broke links in chat global: join evil.net"), told(staff));

		// Kept under build/ for a look at the files as admins get them.
		try (Stream<Path> files = Files.walk(folder)) {
			for (Path file : files.filter(Files::isRegularFile).toList()) {
				Path copied = Path.of("build", "default-files").resolve(folder.relativize(file).toString());
				Files.createDirectories(copied.getParent());
				Files.copy(file, copied, StandardCopyOption.REPLACE_EXISTING);
			}
		}
	}

	@Test
	void everyDefaultRuleBindsOnceEnabled() throws IOException {
		server();
		Path language = folder.resolve("rules/language.yml");
		Files.writeString(language, Files.readString(language).replace("enabled: false", "enabled: true"));

		assertTrue(server().rules.book().rule("slurs").isPresent());
	}

	@Test
	void theSettingsAreReadBack_AndAnEmptyBypassStaysEmpty() throws IOException {
		Path file = folder.resolve("settings");
		configura.write(file, new WardenSettingsDefaults().supply(new WardenSettings()));
		assertEquals(Duration.ofDays(30), configura.read(file, WardenSettings.class).getForgetAfter());

		Files.writeString(folder.resolve("settings.yml"), "bypass: []\n");
		WardenSettings updated = configura.withDefaults(WardenSettingsDefaults.class).update(file, WardenSettings.class);

		assertEquals(0, configura.mapper().valueToTree(updated.getBypass()).size());
		assertEquals("***", updated.getCensor());
	}

	private TestWarden server() throws IOException {
		List<WrittenDictionary> dictionaries = ConfigFolder.read(configura, folder.resolve("dictionaries"), WrittenDictionary.class, DictionariesDefaults::files);
		assertEquals(4, dictionaries.size());
		List<RulesConfig> rules = ConfigFolder.read(configura, folder.resolve("rules"), RulesConfig.class, RulesDefaults::files);
		assertEquals(List.of(2, 1, 3), rules.stream().map(file -> file.getRules().size()).toList());

		TestWarden warden = new TestWarden();
		String[] written = {"harmless", "insults", "slurs", "websites"};
		for (int index = 0; index < written.length; index++) written[index] = Files.readString(folder.resolve("dictionaries/" + written[index] + ".yml"));
		warden.dictionaries(written);
		StringBuilder all = new StringBuilder("rules:\n");
		for (String name : List.of("language", "links", "spam"))
			all.append(Files.readString(folder.resolve("rules/" + name + ".yml")).replaceFirst("(?s)^.*?rules:\\R", ""));

		return warden.rules(all.toString());
	}
}
