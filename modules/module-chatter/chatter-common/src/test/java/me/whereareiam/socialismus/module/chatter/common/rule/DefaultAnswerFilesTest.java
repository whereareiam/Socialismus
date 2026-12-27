package me.whereareiam.socialismus.module.chatter.common.rule;

import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.common.TestChatter;
import me.whereareiam.socialismus.module.chatter.common.config.provider.AnswersProvider;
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
 * A module brings answers in a file of their own, which belongs to the admin from then on.
 */
class DefaultAnswerFilesTest {
	private static final String OWN = "answers: [{ id: own, display: { chat: hi } }]\n";

	@TempDir
	Path folder;

	private DefaultAnswerFiles files;
	private ChatterRules rules;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void anAdminsOwn() throws IOException {
		Files.createDirectories(folder.resolve("answers"));
		Files.writeString(folder.resolve("answers/own.yml"), OWN);
		AnswersProvider provider = new AnswersProvider(folder, mock(Registry.class)) {
			@Override
			protected Configura configura() {
				return TestChatter.CONFIGURA;
			}
		};
		rules = TestChatter.rulesFrom(provider);
		rules.bind();
		files = new DefaultAnswerFiles(provider, rules);
	}

	@Test
	void whatAModuleBringsIsInForceBesideTheOthers() throws IOException {
		assertTrue(files.add("brought", List.of(brought())));

		assertTrue(rules.rule("brought").isPresent());
		assertTrue(rules.rule("own").isPresent());
	}

	@Test
	void aFileThatExistsStaysAsItIs() throws IOException {
		assertFalse(files.add("own", List.of(brought())));

		assertEquals(OWN, Files.readString(folder.resolve("answers/own.yml")));
		assertFalse(rules.rule("brought").isPresent());
	}

	private static AnswerRule brought() {
		return TestChatter.rule("brought", "faq", "Here it is").build();
	}
}
