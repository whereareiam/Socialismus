package me.whereareiam.socialismus.module.essentials.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsCommands;
import me.whereareiam.socialismus.module.essentials.api.text.EssentialsMessages;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EssentialsCommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of(EssentialsMessages.class).checkHelp(new EssentialsCommandsDefaults().supply(new EssentialsCommands()).getCommands()));
	}
}
