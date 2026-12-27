package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.model.chat.ChatParameters;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.CHAT_SETTINGS;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.nearby;

/**
 * Staff reading the chat that does not reach them.
 */
@Tag("chat")
class ChatSpyTest {
	private static final String NOTICE = "Staff can read what you write in local chat.";

	@Test
	@Socialismus(configure = LocalChats.class)
	void staffReadLocalChatFromAfar_OnceEachAndMarked(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op().teleport(500, 100, 500);

		staff.command("socialspy chats");
		staff.sees("You now spy on chats.");
		alice.chat("over here");
		bob.sees("[L] Alice: over here");
		staff.sees("[Spy] [L] Alice: over here");
		alice.sees(NOTICE);
		bob.neverSees("[Spy]");

		alice.chat("#nobody reads along");
		bob.sees("[Q] Alice: nobody reads along");
		staff.neverSees("nobody reads along");

		alice.chat("!to everyone");
		staff.sees("[G] Alice: to everyone");
		staff.neverSees("[Spy]");

		staff.command("socialspy chats");
		staff.sees("You no longer spy on chats.");
		alice.chat("alone again");
		staff.neverSees("alone again");
	}

	/**
	 * Local chat, whose writers are told that staff can read it; a quiet one on {@code #} nobody spies on; and global
	 * chat on {@code !}.
	 */
	static final class LocalChats implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("local", 0, "", "[L] {playerName}: {message}").toBuilder().reaches(nearby(100)).build(),
					chat("quiet", 1, "#", "[Q] {playerName}: {message}").toBuilder()
							.reaches(nearby(100))
							.parameters(ChatParameters.builder().spyable(false).build())
							.build(),
					chat("global", 2, "!", "[G] {playerName}: {message}")
			);
			files.put(CHAT_SETTINGS, Map.of("spy", Map.of("notice", Map.of("enabled", true))));
		}
	}
}
