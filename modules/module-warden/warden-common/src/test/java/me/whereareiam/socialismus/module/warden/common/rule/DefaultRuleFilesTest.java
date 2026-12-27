package me.whereareiam.socialismus.module.warden.common.rule;

import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import me.whereareiam.socialismus.module.warden.common.config.RulesConfig;
import me.whereareiam.socialismus.module.warden.common.config.provider.RulesProvider;
import me.whereareiam.socialismus.registry.base.Registry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * A module brings rules in a file of their own, which belongs to the admin from then on.
 */
class DefaultRuleFilesTest {
	private static final String OWN = "rules: [{ id: own, check: links }]\n";

	private final TestWarden warden = new TestWarden();

	@TempDir
	Path folder;

	private DefaultRuleFiles files;
	private WardenRules rules;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void anAdminsOwn() throws IOException {
		Files.createDirectories(folder.resolve("rules"));
		Files.writeString(folder.resolve("rules/own.yml"), OWN);
		RulesProvider provider = new RulesProvider(folder, mock(Registry.class)) {
			@Override
			protected Configura configura() {
				return TestWarden.CONFIGURA;
			}
		};
		rules = warden.rulesFrom(provider);
		rules.bind();
		files = new DefaultRuleFiles(provider, rules);
	}

	@Test
	void whatAModuleBringsIsInForceBesideTheOthers() throws IOException {
		assertTrue(files.add("brought", List.of(brought())));

		assertTrue(rules.book().rule("brought").isPresent());
		assertTrue(rules.book().rule("own").isPresent());
	}

	@Test
	void aFileThatExistsStaysAsItIs() throws IOException {
		assertFalse(files.add("own", List.of(brought())));

		assertEquals(OWN, Files.readString(folder.resolve("rules/own.yml")));
		assertFalse(rules.book().rule("brought").isPresent());
	}

	private static WardenRule brought() {
		return TestWarden.read("rules: [{ id: brought, check: links }]", RulesConfig.class).getRules().getFirst();
	}
}
