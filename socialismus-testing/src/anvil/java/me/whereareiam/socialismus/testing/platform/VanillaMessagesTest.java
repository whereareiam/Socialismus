package me.whereareiam.socialismus.testing.platform;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The game's own messages about players who join and leave, which {@code vanilla} in {@code settings.yml} hides unless
 * an admin turns them on.
 */
@Tag("platform")
@Tag("compatibility")
class VanillaMessagesTest {
	@Test
	@Socialismus
	void theGamesJoinMessageIsHidden(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player.joins(anvil, "Bob");

		alice.neverSees("joined the game");
	}

	@Test
	@Socialismus
	void theGamesQuitMessageIsHidden(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player.joins(anvil, "Bob").leaves();

		alice.neverSees("left the game");
	}
}
