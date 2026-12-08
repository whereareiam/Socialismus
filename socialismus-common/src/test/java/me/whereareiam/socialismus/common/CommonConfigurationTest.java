package me.whereareiam.socialismus.common;

import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.common.text.PartConditions;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class CommonConfigurationTest {
	@TempDir
	Path dataPath;

	@Test
	void readsTheConditionListsOfAChatAsWritten() {
		Configura configura = configura();
		String yaml = """
				id: local
				requires:
				  - permission: socialismus.chat.local
				reaches:
				  - sender:
				      - not: { world: world_nether }
				""";

		Chat chat = configura.read(yaml.getBytes(StandardCharsets.UTF_8), Chat.class);

		assertEquals(ConditionLists.permission("socialismus.chat.local"), chat.getRequires());
		assertEquals(1, chat.getReaches().getConditions().items().size());
	}

	@Test
	void readsAChatWithoutConditionsAsMetByEveryone() {
		Configura configura = configura();

		Chat chat = configura.read("id: fallback".getBytes(StandardCharsets.UTF_8), Chat.class);

		assertEquals(Requirements.none(), chat.getRequires());
		assertEquals(Requirements.none(), chat.getReaches());
	}

	// A chat holds no display, so the conditions of a part are never asked for.
	private Configura configura() {
		PartConditions parts = new PartConditions(() -> mock(me.whereareiam.conditia.Conditions.class), () -> mock(PlayerRegistry.class));

		return new CommonConfiguration(dataPath).provideConfigura(dataPath, parts);
	}
}
