package me.whereareiam.socialismus.module.chatter.common.config.provider;

import me.whereareiam.conditia.Conditions;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.common.condition.type.PlaceholderCondition;
import me.whereareiam.socialismus.common.condition.type.PlaceholderReader;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterSettings;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;
import me.whereareiam.socialismus.module.chatter.common.TestChatter;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.AnswersDefaults;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.ChatterSettingsDefaults;
import me.whereareiam.socialismus.module.chatter.common.config.dynamic.AnswersConfig;
import me.whereareiam.socialismus.module.chatter.common.rule.RuleBook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The default files as a server writes them on its first start and reads them back.
 */
class DefaultFilesTest {
	private final Configura configura = TestChatter.CONFIGURA;

	@TempDir
	Path folder;

	@Test
	void theDefaultAnswersAreWrittenAndReadBack() throws IOException {
		List<AnswerRule> rules = rules();

		assertEquals(List.of("commands", "server-address", "claim-help", "starter-kit"), rules.stream().map(AnswerRule::getId).toList());
		assertEquals(List.of(true, false, false, false), rules.stream().map(AnswerRule::isEnabled).toList());
		assertEquals(AnswerAudience.CHAT, rules.get(1).getAudience());
		assertEquals(QuestionVisibility.HIDE, rules.get(2).getQuestion());
		assertEquals(List.of("kit starter {player}"), rules.get(3).getCommands());

		// Kept under build/ for a look at the file as admins get it.
		Files.createDirectories(Path.of("build", "default-files"));
		Files.copy(folder.resolve("default.yml"), Path.of("build", "default-files", "default.yml"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
	}

	@Test
	void everyDefaultAnswerBindsOnceEnabled_AndItsTextsExist() {
		TestTexts texts = TestChatter.texts();
		Conditions conditions = TestChatter.conditions();
		conditions.register(new PlaceholderCondition(new PlaceholderReader(Set::of)));
		List<AnswerRule> enabled = rules().stream().map(rule -> rule.toBuilder().enabled(true).build()).toList();

		RuleBook book = RuleBook.bind(conditions, texts.conditionTexts(), enabled);

		enabled.forEach(rule -> assertTrue(book.rule(rule.getId()).isPresent()));
		for (String key : List.of("name", "answers.commands", "answers.server-address", "answers.claim-help", "answers.starter-kit"))
			assertTrue(texts.has("chatter." + key), key);
	}

	@Test
	void theDelayIsReadBack() {
		Path file = folder.resolve("settings");
		configura.write(file, new ChatterSettingsDefaults().supply(new ChatterSettings()));

		assertEquals(Duration.ofMillis(500), configura.read(file, ChatterSettings.class).getDelay());
	}

	private List<AnswerRule> rules() {
		return ConfigFolder.read(configura, folder, AnswersConfig.class, () -> AnswersDefaults.files(configura))
				.stream()
				.flatMap(file -> file.getAnswers().stream())
				.toList();
	}
}
