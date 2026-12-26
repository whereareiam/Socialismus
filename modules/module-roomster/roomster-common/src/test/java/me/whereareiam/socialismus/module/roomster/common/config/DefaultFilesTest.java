package me.whereareiam.socialismus.module.roomster.common.config;

import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.Config;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.module.roomster.common.config.defaults.RoomsterSettingsDefaults;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The default files as a server writes them on its first start and reads them back.
 */
class DefaultFilesTest {
	@TempDir
	Path folder;

	@Test
	void theDefaultFilesAreWrittenAndReadBack() throws IOException {
		new TestRoomster(folder);
		TestRoomster again = new TestRoomster(folder);

		assertEquals(3, again.get(RolesConfig.class).getRoles().size());
		assertEquals(Duration.ofMinutes(5), again.get(RoomsterSettings.class).getInvites().getExpiry());
		assertEquals("room create", again.get(RoomsterCommands.class).getCommands().get(RoomsterCommands.CREATE).getAliases().getFirst());
		assertEquals("rooms", again.get(RoomsChatConfig.class).getChat().getId());
		again.get(Conditions.class)
				.place("reaches", again.get(RoomsChatConfig.class).getChat().getReaches(), ConditionParts.RECIPIENT, ConditionParts.MESSAGE)
				.close();
	}

	@Test
	void whereDialogueIsInstalledIgnoredPlayersMayNotInvite() {
		new TestRoomster(folder);
		RoomsterSettings settings = Config.configured()
				.withDefaults(RoomsterSettingsDefaults.WithDialogue.class)
				.update(folder.resolve("other"), RoomsterSettings.class);

		assertFalse(settings.getInvites().getReaches().equals(Requirements.none()));
		assertEquals(3, settings.getLimits().getFirst().getOwned());
	}
}
