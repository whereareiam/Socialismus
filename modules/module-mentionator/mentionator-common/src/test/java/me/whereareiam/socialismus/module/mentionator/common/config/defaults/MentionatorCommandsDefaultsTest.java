package me.whereareiam.socialismus.module.mentionator.common.config.defaults;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.module.mentionator.api.model.config.MentionatorCommands;
import me.whereareiam.socialismus.module.mentionator.api.text.MentionatorMessages;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MentionatorCommandsDefaultsTest {
	@Test
	void theHelpSaysEveryCommandInADeclaredText() {
		assertEquals(List.of(), TestTexts.of(MentionatorMessages.class).checkHelp(new MentionatorCommandsDefaults().supply(new MentionatorCommands()).getCommands()));
	}
}
