package me.whereareiam.socialismus.module.essentials.common.playtime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ServerIdTest {
	@TempDir
	Path folder;

	@Test
	void staysTheSameAfterARestart_AndDiffersBetweenServers() {
		String id = ServerId.of(folder.resolve("lobby"));

		assertEquals(id, ServerId.of(folder.resolve("lobby")));
		assertNotEquals(id, ServerId.of(folder.resolve("survival")));
	}
}
