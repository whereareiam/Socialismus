package me.whereareiam.socialismus.testing.roomster;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Rooms kept in SocialismusDatabase.
 */
@Tag("roomster")
class RestartTest {
	@Test
	@Socialismus(modules = {Module.DATABASE, Module.ROOMSTER})
	void aRoomIsBackAfterARestart(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		alice.command("room create raid");
		alice.sees("You made the room raid.");
		alice.leaves();

		anvil.processes().restart(Network.of(anvil).entryServer());

		alice.returns();
		alice.command("g still here");
		alice.sees("[raid] Alice: still here");
	}
}
