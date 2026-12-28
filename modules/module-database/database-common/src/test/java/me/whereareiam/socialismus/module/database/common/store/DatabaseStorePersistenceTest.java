package me.whereareiam.socialismus.module.database.common.store;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.module.database.common.DefaultDatabaseService;
import me.whereareiam.socialismus.module.database.common.config.SqliteSettings;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class DatabaseStorePersistenceTest {
	@TempDir
	Path workingPath;

	@BeforeEach
	void silenceTheLog() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void keepsTheChangesOfAStoreAcrossARestart_ApartFromTheOtherStores() throws Exception {
		StoreChange alice = put("alice", "\"DIRECT\"", 1, null);
		StoreChange bob = put("bob", "\"NONE\"", 2, Instant.parse("2999-01-01T00:00:00.123456Z"));
		StoreChange carol = new StoreChange("carol", null, new StoreVersion(3, "lobby"), null, Instant.parse("2999-01-01T00:00:00Z"));
		try (DefaultDatabaseService database = DefaultDatabaseService.open(new SqliteSettings(), workingPath);
			 DatabaseStorePersistence persistence = database.storePersistence()) {
			persistence.save("mentionator:modes", alice).join();
			persistence.save("mentionator:modes", put("bob", "\"ALL\"", 1, null)).join();
			persistence.save("mentionator:modes", bob).join();
			persistence.save("mentionator:modes", carol).join();
			persistence.save("dialogue:ignores", put("alice", "[]", 1, null)).join();
		}

		try (DefaultDatabaseService database = DefaultDatabaseService.open(new SqliteSettings(), workingPath);
			 DatabaseStorePersistence persistence = database.storePersistence()) {
			assertEquals(Set.of(alice, bob, carol), Set.copyOf(persistence.load("mentionator:modes").join()));
		}
	}

	@Test
	void deletesTheRowsThatMayBeForgotten() throws Exception {
		Instant past = Instant.now().minusSeconds(5);
		StoreChange kept = put("kept", "3", 1, null);
		try (DefaultDatabaseService database = DefaultDatabaseService.open(new SqliteSettings(), workingPath);
			 DatabaseStorePersistence persistence = database.storePersistence()) {
			persistence.save("socialismus:cooldowns", put("expired", "1", 1, past)).join();
			persistence.save("socialismus:cooldowns", new StoreChange("removed", null, new StoreVersion(1, "lobby"), null, past)).join();
			persistence.save("socialismus:cooldowns", kept).join();

			assertEquals(List.of(kept), persistence.load("socialismus:cooldowns").join());
		}
	}

	private static StoreChange put(String key, String json, long time, Instant expiresAt) {
		return new StoreChange(key, json, new StoreVersion(time, "lobby"), expiresAt, expiresAt);
	}
}
