package me.whereareiam.socialismus.module.chirper.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.module.chirper.api.model.config.ChirperCommands;
import me.whereareiam.socialismus.module.chirper.api.text.ChirperMessages;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChirperCommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of(ChirperMessages.class).checkHelp(new ChirperCommandsDefaults().supply(new ChirperCommands()).getCommands()));
	}
}
