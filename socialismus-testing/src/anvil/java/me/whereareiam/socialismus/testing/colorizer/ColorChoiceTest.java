package me.whereareiam.socialismus.testing.colorizer;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.player.api.text.model.Text;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Console;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static me.whereareiam.socialismus.testing.colorizer.ColorizerFiles.colours;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code /color} with the default palettes: a player chooses the colour of their messages, everyone sees it, and an
 * admin gives a player one they could not choose.
 */
@Tag("colorizer")
class ColorChoiceTest {
	private static final String GOLD = "#ffaa00";

	@Test
	@Socialismus(modules = Module.COLORIZER, configure = ColorizerFiles.GlobalChat.class)
	void aPlayerChoosesTheColorOfTheirMessagesAndTurnsItOff(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("color");
		alice.seesAll("Message colors", "[Colors] [Gradients]", "[red], coral, gold", "Alice: This is how your messages look", "[Equip]");
		alice.command("color preview sunset");
		alice.seesAll("[sunset], ocean", "You may not use this color.");

		alice.command("color gold");
		alice.sees("You now write in gold.");
		alice.chat("hello there");
		assertEquals(Collections.nCopies(11, GOLD), colours(bob.seesFormatted("[G] Alice: hello there"), "hello there"));

		alice.command("color off");
		alice.sees("You write without a color of your own again.");
		alice.chat("plain again");
		assertEquals(Collections.nCopies(11, "#ffffff"), colours(bob.seesFormatted("[G] Alice: plain again"), "plain again"));
	}

	@Test
	@Socialismus(modules = Module.COLORIZER, configure = ColorizerFiles.GlobalChat.class)
	void theConsoleGivesAPlayerAGradientTheyMayNotChoose(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("color sunset");
		alice.sees("You may not use this color.");
		alice.chat("still plain");
		assertEquals(Collections.nCopies(11, "#ffffff"), colours(bob.seesFormatted("[G] Alice: still plain"), "still plain"));

		Console.of(anvil).run("color set Alice sunset").printed(" now writes in ");
		alice.sees("You now write in sunset.");
		alice.chat("in colors");
		List<String> letters = colours(bob.seesFormatted("[G] Alice: in colors"), "in colors");
		assertEquals("#ff5f6d", letters.getFirst());
		assertEquals("#ffc371", letters.getLast());
	}

	@Test
	@Socialismus(modules = {Module.COLORIZER, Module.DIALOGUE}, configure = OnlyPrivateMessages.class)
	void onlyThePlacesOfTheSettingsAreColored(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		alice.command("color gold");
		alice.sees("You now write in gold.");

		alice.chat("to everyone");
		assertEquals(Collections.nCopies(11, "#ffffff"), colours(bob.seesFormatted("[G] Alice: to everyone"), "to everyone"));
		alice.command("message Bob to you");
		assertEquals(Collections.nCopies(6, GOLD), colours(bob.seesFormatted("Alice -> Bob: to you"), "to you"));
	}

	/**
	 * Every place but global chat.
	 */
	static final class OnlyPrivateMessages extends ColorizerFiles.GlobalChat {
		@Override
		public void accept(ServerFiles files) {
			super.accept(files);
			files.put("modules/colorizer/settings.yml", Map.of("places", List.of("*"), "excluded", List.of("chat/global")));
		}
	}
}
