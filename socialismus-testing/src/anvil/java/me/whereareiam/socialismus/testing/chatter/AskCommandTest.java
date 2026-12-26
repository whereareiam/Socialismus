package me.whereareiam.socialismus.testing.chatter;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * {@code /ask}, and the answers Chatter comes with.
 */
@Tag("chatter")
class AskCommandTest {
	private static final String COMMANDS_ANSWER = "Helper: Type /help to see the commands you may use.";

	@Test
	@Socialismus(modules = Module.CHATTER)
	void aPlayerAsksWithoutWritingInChat(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("ask what commands are there");
		alice.sees(COMMANDS_ANSWER);
		bob.neverSees("commands");
	}

	@Test
	@Socialismus(modules = Module.CHATTER)
	void aQuestionNoAnswerFitsIsToldSo(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("ask why is the sky blue");

		alice.sees("I don't know that one.");
	}
}
