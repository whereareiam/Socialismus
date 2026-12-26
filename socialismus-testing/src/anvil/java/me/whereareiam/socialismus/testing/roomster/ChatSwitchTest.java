package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * Chat switched into a room with {@code /g} alone.
 */
@Tag("roomster")
class ChatSwitchTest {
	@Test
	@Socialismus(modules = Module.ROOMSTER, configure = GlobalChat.class)
	void chatGoesIntoTheRoomUntilThePlayerSwitchesBackOrLeavesIt(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol");
		makeRoom(alice, bob);

		bob.command("g");
		bob.sees("You now write to the room raid in chat; /g again to stop.");
		bob.chat("only for us");
		alice.sees("[raid] Bob: only for us");
		carol.neverSees("only for us");

		bob.command("g");
		bob.sees("You no longer write to the room raid in chat.");
		bob.chat("for everyone");
		carol.sees("[G] Bob: for everyone");

		bob.command("g");
		bob.sees("You now write to the room raid in chat");
		alice.command("room kick Bob");
		bob.sees("You no longer write to the room raid in chat.");
		bob.chat("back again");
		carol.sees("[G] Bob: back again");
	}

	@Test
	@Socialismus(modules = {Module.ROOMSTER, Module.DIALOGUE}, configure = GlobalChat.class)
	void theRoomTakesTheChatOverFromAConversation(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol");
		makeRoom(alice, bob);

		bob.command("message Carol");
		bob.sees("You now write to Carol in chat");
		bob.command("g still to the room");
		alice.sees("[raid] Bob: still to the room");

		bob.command("g");
		bob.sees("You no longer write to Carol in chat.");
		bob.chat("ready?");
		alice.sees("[raid] Bob: ready?");
		carol.neverSees("ready?");
	}

	private static void makeRoom(Player owner, Player member) {
		owner.command("room create raid");
		owner.sees("You made the room raid.");
		owner.command("room invite Bob");
		member.sees("Alice invites you to the room raid.");
		member.command("room join raid");
		member.sees("You are in the room raid now.");
	}

	static final class GlobalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "[G] {playerName}: {message}"));
		}
	}
}
