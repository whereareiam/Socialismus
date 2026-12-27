package me.whereareiam.socialismus.testing.platform;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The libraries Socialismus and its modules download on a server that has none of them. This is the only journey that
 * asks Maven Central for them, so it runs on one platform: Attache downloads the same way on each.
 */
@Tag("platform")
class LibrariesTest {
	@Test
	@Platforms(Platform.PAPER)
	@Socialismus(modules = Module.DATABASE, downloads = true)
	void aNewServerDownloadsItsLibraries(ScenarioContext anvil) throws IOException {
		String log = Console.of(anvil).log();
		assertTrue(log.contains("Opened the SQLITE database"), "SocialismusDatabase did not get its libraries:\n" + log);

		Network network = Network.of(anvil);
		for (String folder : network.libraryFolders(network.process()))
			assertFalse(network.files(anvil).list(folder).isEmpty(), "No library was downloaded to " + folder);
	}
}
