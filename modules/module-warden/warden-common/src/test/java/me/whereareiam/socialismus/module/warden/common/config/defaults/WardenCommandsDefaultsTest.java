package me.whereareiam.socialismus.module.warden.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WardenCommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of(WardenMessages.class).checkHelp(new WardenCommandsDefaults().supply(new WardenCommands()).getCommands()));
	}
}
