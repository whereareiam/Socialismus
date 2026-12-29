package me.whereareiam.socialismus.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.config.Commands;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of().checkHelp(new CommandsDefaults().supply(new Commands()).getCommands()));
	}
}
