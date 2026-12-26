package me.whereareiam.socialismus.testing.chatter;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.MinecraftVersions;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ModuleFixture;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Players ask in chat and Chatter answers them.
 */
@Tag("chatter")
@Tag("compatibility")
class ChatAnswerTest {
	@Test
	@Socialismus(modules = Module.CHATTER, configure = ChatterFiles.class)
	void answersReachWhomTheirRulesSay(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("How do I claim land?");
		alice.sees("[G] Alice: How do I claim land?");
		alice.sees(ChatterFiles.CLAIM_ANSWER);
		bob.sees("[G] Alice: How do I claim land?");
		bob.neverSees(ChatterFiles.CLAIM_ANSWER);

		alice.chat("what is the server address");
		alice.sees(ChatterFiles.ADDRESS_ANSWER);
		bob.sees(ChatterFiles.ADDRESS_ANSWER);

		// The cooldown is shared, so Alice's question counts for Bob.
		bob.chat("server ip?");
		alice.sees("[G] Bob: server ip?");
		bob.neverSees(ChatterFiles.ADDRESS_ANSWER);
	}

	@Test
	@Socialismus(modules = Module.CHATTER, configure = ChatterFiles.class)
	void aHiddenQuestionAndItsAnswerStayWithTheAsker(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("tell me the secret");

		alice.sees("[G] Alice: tell me the secret");
		alice.sees(ChatterFiles.SECRET_ANSWER);
		bob.neverSees("secret");
	}

	@Test
	@Socialismus(modules = Module.CHATTER, moduleFixtures = ModuleFixture.JOURNEY_SLOW, configure = ChatterFiles.class)
	void anAnswerFollowsAQuestionThatGoesOutLate(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.chat("slowly, how do I claim land?");

		alice.sees("[G] Alice: slowly, how do I claim land?");
		alice.sees(ChatterFiles.CLAIM_ANSWER);
	}

	@Test
	@Socialismus(modules = Module.CHATTER, configure = ChatterFiles.class)
	void theConsoleRunsTheCommandsOfAnAnswer(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("a starter kit please");

		alice.sees(ChatterFiles.KIT_ANSWER);
		bob.sees(ChatterFiles.KIT_COMMAND);
	}

	@Test
	@Socialismus(modules = Module.CHATTER, configure = {ChatterFiles.class, TellsNobody.class})
	void aPlayerAloneIsAnsweredThoughNobodyElseReceivesTheQuestion(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.chat("How do I claim land?");

		alice.sees("[G] Alice: How do I claim land?");
		alice.sees(ChatterFiles.CLAIM_ANSWER);
	}

	@Test
	@Platforms({Platform.PAPER, Platform.SPIGOT})
	@Socialismus(modules = Module.CHATTER, plugins = Plugin.MODERATOR, configure = ChatterFiles.class)
	void aQuestionAnotherPluginCancelsIsNotAnswered(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("forbidden server address");

		alice.neverSees(ChatterFiles.ADDRESS_ANSWER);
		bob.neverSees("address");
	}

	@Test
	@Platforms({Platform.PAPER, Platform.SPIGOT})
	@MinecraftVersions(since = "1.19.4")
	@Socialismus(modules = {Module.CHATTER, Module.BUBBLER}, plugins = Plugin.PACKETEVENTS, configure = {ChatterFiles.class, LocalChat.class})
	void aHiddenQuestionRaisesNoBubble(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("how claim land");
		bob.seesAbove(alice, "how claim land");

		alice.chat("tell me the secret");
		alice.sees(ChatterFiles.SECRET_ANSWER);
		bob.neverSeesLabelled("secret");
	}

	/**
	 * Writes into the chat {@code local}, whose messages Bubbler shows by default.
	 */
	static final class LocalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(ServerFiles.chat("local", 0, "", "[L] {playerName}: {message}"));
		}
	}

	/**
	 * Holds back a message that reaches nobody, and tells its sender.
	 */
	static final class TellsNobody implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(ServerFiles.CHAT_SETTINGS, Map.of("notifications", Map.of("nobody", true)));
		}
	}
}
