package me.whereareiam.socialismus.testing.upgrade;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starting on the data directory 2.0.0-RC6 left. The fixture in {@code data/2.0.0-RC6} is what RC6 wrote on its
 * first start, with two edits an admin could have made: the fallback chat's format and the message prefix. RC6 had no
 * NEOFORGE jar.
 */
@Tag("upgrade")
@Platforms({Platform.PAPER, Platform.SPIGOT})
class ReleaseCandidateUpgradeTest {
	private static final Pattern VERSION = Pattern.compile("(?m)^_version: (\\d+)$");

	@Test
	@Socialismus(data = "data/2.0.0-RC6")
	void startsOnTheDirectoryOfRc6AndKeepsItsEdits(ScenarioContext anvil) throws IOException {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		// RC6 kept local chat to the holders of socialismus.chat.local; its requirement groups are dropped, not migrated,
		// so local chat takes everyone until an admin writes its requires list.
		alice.chat("after the upgrade");
		bob.sees("[L] Alice: after the upgrade");

		Matcher version = VERSION.matcher(ServerFiles.read(anvil, "settings.yml"));
		assertTrue(version.find() && Integer.parseInt(version.group(1)) > 0, "settings.yml does not record the version of its migrations");
		for (String document : List.of("commands.yml", "sync.yml", "updater.yml", "chat/settings.yml", "chat/sync.yml", "chat/list/chats-default.yml"))
			assertFalse(VERSION.matcher(ServerFiles.read(anvil, document)).find(), document + " carries a _version");
		// RC6 kept its chats in chats/ and its sync, updater and command behaviour in settings.yml. Its chats move to
		// chat/list/; chats/messages.yml, whose texts are no longer read, stays where it is for the admin to copy from.
		assertFalse(Network.of(anvil).files(anvil).exists(Network.of(anvil).dataPath("chats/chats-default.yml")), "The chat stayed in chats/");
		assertFalse(Network.of(anvil).files(anvil).exists(Network.of(anvil).dataPath("chats/settings.yml")), "The chat settings stayed in chats/");
		assertTrue(Network.of(anvil).files(anvil).exists(Network.of(anvil).dataPath("chats/messages.yml")), "chats/messages.yml was not left as it was");
		assertTrue(ServerFiles.read(anvil, "chat/list/chats-default.yml").contains("[Before upgrade]"), "The edited chat did not move to chat/list");
		String settings = ServerFiles.read(anvil, "settings.yml");
		assertFalse(settings.contains("synchronization:") || settings.contains("updater:") || settings.contains("misc:"), "settings.yml still holds what moved out: " + settings);
		assertTrue(ServerFiles.read(anvil, "updater.yml").contains("interval: \"1h\""), "The updater interval did not become a duration");
		String chatSettings = ServerFiles.read(anvil, "chat/settings.yml");
		// RC6's requirement groups and permissions are dropped, not migrated: the defaults' requires lists replace them.
		assertFalse(chatSettings.contains("bypassPermission:") || chatSettings.contains("requirements:"), "Chat history kept RC6's requirements: " + chatSettings);
		assertTrue(chatSettings.contains("requires:") && chatSettings.contains("bypass:"), "Chat history has no requires lists: " + chatSettings);
	}
}
