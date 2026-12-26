package me.whereareiam.socialismus.module.essentials.common.config.migration;

import com.fasterxml.jackson.databind.JsonNode;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.type.Format;
import me.whereareiam.strata.Strata;
import me.whereareiam.strata.adapter.configura.StrataFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EssentialsConfigMigrationsTest {
	private final Configura configura = Config.builder().format(Format.YAML).feature(new StrataFeature()).build();

	@TempDir
	Path workingPath;

	@Test
	void recordsTheLatestVersionInTheSettings() throws IOException {
		Path settings = workingPath.resolve("settings.yml");
		Files.writeString(settings, "announce:\n  featureInitialization: false\n");

		Path features = workingPath.resolve("features/features.yml");
		Files.createDirectories(features.getParent());
		Files.writeString(features, "features:\n  dialogue:\n    enabled: true\n");

		new Strata(List.of(EssentialsConfigMigrations.on(configura, workingPath))).migrate();

		JsonNode node = configura.readNode(settings);
		assertEquals(3, node.path("_version").asInt());
		assertFalse(node.path("announce").path("featureInitialization").asBoolean(true));
		assertFalse(Files.exists(features));
	}
}
