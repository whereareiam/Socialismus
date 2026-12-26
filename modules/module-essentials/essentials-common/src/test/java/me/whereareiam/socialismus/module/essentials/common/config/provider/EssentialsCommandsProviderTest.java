package me.whereareiam.socialismus.module.essentials.common.config.provider;

import me.whereareiam.configura.Config;
import me.whereareiam.configura.type.Format;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsCommands;
import me.whereareiam.socialismus.registry.base.Registry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class EssentialsCommandsProviderTest {
	@TempDir
	Path folder;

	@Test
	@SuppressWarnings("unchecked")
	void aFileFromBeforeTheFeaturesGainsTheirCommands_AndKeepsWhatItHad() throws IOException {
		Config.setConfigured(Config.builder().format(Format.YAML).build());
		Files.writeString(folder.resolve("commands.yml"), """
				commands:
				  features:
				    enabled: false
				    aliases: [features]
				    permission: mine
				    description: Mine.
				    usage: "{command} {alias}"
				""");

		EssentialsCommands commands = new EssentialsCommandsProvider(folder, mock(Registry.class)).get();

		assertEquals(Set.of("features", "chat-lock", "chat-unlock", "chat-slow"), commands.getCommands().keySet());
		assertEquals("mine", commands.getCommands().get("features").getPermission());
	}
}
