package me.whereareiam.socialismus.testing.upgrade;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starting on language files that another version left, with a text that pulls in one nobody has.
 */
@Tag("upgrade")
class BrokenTextsTest {
	@Test
	@Socialismus(data = "data/broken-texts")
	void startsAndNamesTheTextThatIsMissing(ScenarioContext anvil) {
		Console.of(anvil).run("socialismus reload").printed("Everything is read again.");

		assertTrue(Console.of(anvil).log().contains("nowhere.prefix"), "The console does not name the text that is missing");
	}
}
