package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * A room everyone finds and joins.
 */
@Tag("roomster")
class PublicRoomTest {
	@Test
	@Socialismus(modules = Module.ROOMSTER)
	void everyoneFindsAndJoinsAPublicRoom(ScenarioContext anvil) {
		Player staff = Player.joins(anvil, "Staff").op();
		Player bob = Player.joins(anvil, "Bob");

		bob.command("room create market public");
		bob.neverSees("You made the room market.");
		staff.command("room create market public");
		staff.sees("You made the room market.");

		bob.command("room list");
		bob.sees("market (1) [Join]");
		bob.command("room join market");
		staff.sees("Bob joined the room market.");
		bob.command("g hello everyone");
		staff.sees("[market] Bob: hello everyone");
	}
}
