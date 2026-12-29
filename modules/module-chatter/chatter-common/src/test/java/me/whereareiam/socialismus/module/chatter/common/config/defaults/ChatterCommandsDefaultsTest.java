package me.whereareiam.socialismus.module.chatter.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;
import me.whereareiam.socialismus.module.chatter.api.text.ChatterMessages;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatterCommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of(ChatterMessages.class).checkHelp(new ChatterCommandsDefaults().supply(new ChatterCommands()).getCommands()));
	}
}
