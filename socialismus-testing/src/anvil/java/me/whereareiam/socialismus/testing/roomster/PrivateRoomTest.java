package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * A room players join by invite, whose messages only its members read.
 */
@Tag("roomster")
@Tag("compatibility")
class PrivateRoomTest {
	@Test
	@Socialismus(modules = Module.ROOMSTER)
	void staffReadARoomTheyAreNotIn_AndItsMembersAreTold(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();

		staff.command("socialspy rooms");
		staff.sees("You now spy on rooms.");
		alice.command("room create raid");
		alice.sees("Staff can read what is written in the room raid.");

		alice.command("g psst");
		staff.sees("[Spy] [X] [raid] Alice: psst");
		bob.neverSees("psst");
	}

	@Test
	@Socialismus(modules = Module.ROOMSTER)
	void onlyTheInvitedReadWhatIsWritten(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol");

		alice.command("room create raid");
		alice.sees("You made the room raid.");
		alice.command("room invite Bob");
		bob.sees("Alice invites you to the room raid. [Join] [Decline]");
		bob.command("room join raid");
		alice.sees("Bob joined the room raid.");

		alice.command("g ready?");
		bob.sees("[raid] Alice: ready?");
		bob.hears("minecraft:entity.experience_orb.pickup");
		carol.neverSees("ready?");
		carol.command("room join raid");
		carol.sees("There is no room raid you may enter.");
	}

	@Test
	@Socialismus(modules = Module.ROOMSTER)
	void whoMutedTheRoomOrWasRemovedReadsNothing(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		alice.command("room create raid");
		alice.sees("You made the room raid.");
		alice.command("room invite Bob");
		bob.sees("Alice invites you");
		bob.command("room join raid");
		bob.sees("You are in the room raid now.");

		bob.command("room mute");
		bob.sees("You no longer see what is written in the room raid.");
		alice.command("g quiet");
		alice.sees("[raid] Alice: quiet");
		bob.neverSees("quiet");
		bob.command("room mute");
		bob.sees("You see what is written in the room raid again.");

		alice.command("room kick Bob");
		bob.sees("Alice removed you from the room raid.");
		alice.command("g alone");
		alice.sees("[raid] Alice: alone");
		bob.neverSees("alone");
	}

	@Test
	@Socialismus(modules = Module.ROOMSTER)
	void aReloadKeepsTheRooms(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		alice.command("room create raid");
		alice.sees("You made the room raid.");

		Console.of(anvil).run("socialismus reload").printed("The configuration is reloaded");

		alice.command("g still here");
		alice.sees("[raid] Alice: still here");
	}
}
