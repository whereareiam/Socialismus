package me.whereareiam.socialismus.testing.chat;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.*;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.content;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.not;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.permission;
import static me.whereareiam.socialismus.testing.environment.ServerFiles.world;

/**
 * Who may send in a chat and who receives it: the {@code requires} and {@code reaches} lists of a chat, and what a
 * sender they refuse is told.
 */
@Tag("chat")
class ChatConditionTest {
	private static final String NO_CHAT = "No chat takes this message";
	private static final String NO_PERMISSION = "{chat} is not yours: {permissions}";
	private static final String OTHER_WORLD = "This stays in {worlds}";
	private static final String NOT_IN_THE_NETHER = "{chat} is closed in {world}";
	private static final String STAFF_ONLY = "Only the staff write in {chat}";
	private static final String UNHEARD = "Nobody within {blocks} blocks heard you in {chat}";
	private static final String SLOW_DOWN = "Wait {remaining} before {chat} again";

	@Test
	@Socialismus(configure = SlowShout.class)
	void aMessageItsChatMakesWaitForDoesNotReachTheFallback_AndEachGroupWaitsItsOwnTime(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		bob.chat("!first shout");
		alice.sees("[S] Bob: first shout");
		bob.chat("!second shout");
		bob.sees("Shout again in 5m");
		alice.neverSees("second shout");

		alice.chat("!staff shout");
		bob.sees("[S] Alice: staff shout");
		alice.chat("!staff again");
		alice.sees("Shout again in 10m");
	}

	@Test
	@Socialismus(configure = StaffChat.class)
	void permissionDecidesWhoMaySendInAChatAndWhoReceivesIt(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol").op();

		alice.chat("#for the staff");
		carol.sees("[S] Alice: for the staff");
		bob.neverSees("for the staff");

		bob.chat("#let me in");
		bob.sees("staff is not yours: socialismus.chat.staff");
		carol.neverSees("let me in");
	}

	@Test
	@Socialismus(configure = OverworldChat.class)
	void worldKeepsAChatToThePlayersOfItsWorlds(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player carol = Player.joins(anvil, "Carol").travelsTo("minecraft:the_nether");

		alice.chat("up here");
		bob.sees("[O] Alice: up here");
		carol.neverSees("up here");

		carol.chat("down here");
		carol.sees("This stays in " + Platform.CURRENT.overworld());
		bob.neverSees("down here");
	}

	@Test
	@Socialismus(configure = ClosedInTheNetherChat.class)
	void aNegatedConditionTellsWhyItHeld(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").travelsTo("minecraft:the_nether");

		bob.chat("hello");
		bob.sees("surface is closed in " + Platform.CURRENT.nether());
		alice.neverSees("hello");
	}

	@Test
	@Socialismus(configure = WordedStaffChat.class)
	void aLineTellsItsOwnTextAndHint_ReferringToAPhrase(ScenarioContext anvil) {
		Player bob = Player.joins(anvil, "Bob");

		bob.chat("#let me in");
		bob.sees("Only the staff write in staff\nAsk an admin for socialismus.chat.staff");
	}

	@Test
	@Socialismus(configure = ReplyChat.class)
	void theMessageBeingSentSelectsTheChat(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("ping");
		bob.sees("[G] Alice: ping");

		alice.chat("pong");
		bob.sees("[R] Alice: pong");
	}

	@Test
	@Socialismus(configure = UnheardLocalChat.class)
	void aMessageThatReachesNobodyTellsItsSenderWhy(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").teleport(500, 100, 500);

		alice.chat("anyone?");
		alice.sees("Nobody within 100 blocks heard you in local");
		bob.neverSees("anyone?");
		alice.neverSees("[L] Alice: anyone?");
	}

	@Test
	@Socialismus(configure = LocalBesideGlobalChat.class)
	void aChatSaysForItselfWhetherItTellsThatAMessageReachedNobody(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.chat("!hello all");
		alice.sees("[G] Alice: hello all");

		Player bob = Player.joins(anvil, "Bob").teleport(500, 100, 500);
		alice.chat("anyone?");
		alice.sees("Nobody within 100 blocks heard you in local");
		bob.neverSees("anyone?");
		alice.neverSees("[L] Alice: anyone?");
	}

	@Test
	@Socialismus(configure = SlowChat.class)
	void aCooldownKeepsASenderFromWritingAgain_WhileOthersWriteOn(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("first");
		bob.sees("[S] Alice: first");

		alice.chat("second");
		alice.sees("Wait 1m before slow again");
		bob.neverSees("second");

		bob.chat("mine");
		alice.sees("[S] Bob: mine");
	}

	@Test
	@Socialismus(configure = SameWorldChat.class)
	void sameWorldKeepsAChatToThePlayersOfTheSendersWorld(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob").teleport(5000, 100, 5000);
		Player carol = Player.joins(anvil, "Carol").travelsTo("minecraft:the_nether");

		alice.chat("same world");
		bob.sees("[W] Alice: same world");
		carol.neverSees("same world");
	}

	/**
	 * Without a fallback chat, a message no chat takes gets the no-chat notice, and one its chat refuses why: the
	 * {@code socialismus.chat.denied} texts word a missing permission and a world it is closed in, and leave the worlds it is
	 * open in to the {@code socialismus.conditions.denied} texts of everything.
	 */
	private static void noFallback(ServerFiles files) {
		files.put(CHAT_SETTINGS, Map.of("fallback", Map.of("enabled", false, "chat", "fallback")));
		files.texts(CONDITION_TEXTS, Map.of("denied", Map.of("world", Map.of("outside", OTHER_WORLD))));
		files.texts(CHAT_TEXTS, Map.of(
				"no-chat-match", NO_CHAT,
				"staff-only", STAFF_ONLY,
				"denied", Map.of(
						"permission", Map.of("missing", NO_PERMISSION),
						"world", Map.of("outside", "", "inside", NOT_IN_THE_NETHER)
				)
		));
	}

	/**
	 * A message starting with {@code #} goes to staff chat, which only the holders of its permission send in and
	 * receive.
	 */
	static final class StaffChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("global", 0, "", "[G] {playerName}: {message}"),
					chat("staff", 1, "#", "[S] {playerName}: {message}").toBuilder()
							.requires(permission("socialismus.chat.staff"))
							.reaches(permission("socialismus.chat.staff"))
							.build()
			);
			noFallback(files);
		}
	}

	/**
	 * The only chat belongs to the overworld, for its senders and its recipients.
	 */
	static final class OverworldChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("overworld", 0, "", "[O] {playerName}: {message}").toBuilder()
					.requires(world(Platform.CURRENT.overworld()))
					.reaches(world(Platform.CURRENT.overworld()))
					.build());
			noFallback(files);
		}
	}

	/**
	 * The only chat is closed in the nether: {@code not: { world: ... }}.
	 */
	static final class ClosedInTheNetherChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("surface", 0, "", "[S] {playerName}: {message}").toBuilder()
					.requires(not(world(Platform.CURRENT.nether())))
					.build());
			noFallback(files);
		}
	}

	/**
	 * Staff chat tells a refused sender its own text, a text of {@code languages/en/socialismus/chat.yml}, and a hint.
	 */
	static final class WordedStaffChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("staff", 0, "#", "[S] {playerName}: {message}").toBuilder()
					.requires(worded(permission("socialismus.chat.staff"), Map.of(
							"denied", "{@socialismus.chat.staff-only}",
							"hint", "Ask an admin for {permissions}"
					)))
					.build());
			noFallback(files);
		}
	}

	/**
	 * Local chat reaches 100 blocks and keeps back a message that reaches nobody, telling its sender in the
	 * {@code socialismus.chat.denied.recipient} text of the reason.
	 */
	static final class UnheardLocalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("local", 0, "", "[L] {playerName}: {message}").toBuilder()
					.reaches(nearby(100))
					.build());
			files.put(CHAT_SETTINGS, Map.of("notifications", Map.of("nobody", true)));
			files.texts(CHAT_TEXTS, Map.of("denied", Map.of("recipient", Map.of("nearby", Map.of("outside", UNHEARD)))));
		}
	}

	/**
	 * Local chat tells its sender that a message reached nobody, which the settings and global chat, behind {@code !},
	 * leave out.
	 */
	static final class LocalBesideGlobalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.text(CHATS, """
					chats:
					  - id: local
					    priority: 0
					    enabled: true
					    parameters: { nobody: true }
					    triggers: [ { type: SYMBOL, strip: true, symbol: "" } ]
					    formats: [ { format: "[L] {playerName}: {message}" } ]
					    reaches: [ { nearby: 100 } ]
					  - id: global
					    priority: 1
					    enabled: true
					    triggers: [ { type: SYMBOL, strip: true, symbol: "!" } ]
					    formats: [ { format: "[G] {playerName}: {message}" } ]
					""");
			files.put(CHAT_SETTINGS, Map.of("notifications", Map.of("nobody", false)));
			files.texts(CHAT_TEXTS, Map.of("denied", Map.of("recipient", Map.of("nearby", Map.of("outside", UNHEARD)))));
		}
	}

	/**
	 * A chat behind {@code !} with a longer cooldown for operators, beside a fallback chat open to everyone.
	 */
	static final class SlowShout implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.text(CHATS, """
					chats:
					  - id: shout
					    priority: 1
					    enabled: true
					    triggers: [ { type: SYMBOL, strip: true, symbol: "!" } ]
					    formats: [ { format: "[S] {playerName}: {message}" } ]
					    requires:
					      - cooldown: 10m
					        when: { permission: socialismus.chat.shout }
					      - cooldown: 5m
					        when: { not: { permission: socialismus.chat.shout } }
					  - id: fallback
					    priority: 0
					    enabled: true
					    triggers: []
					    formats: [ { format: "[F] {playerName}: {message}" } ]
					""");
			files.texts(CHAT_TEXTS, Map.of("denied", Map.of("cooldown", Map.of("waiting", "Shout again in {remaining}"))));
		}
	}

	/**
	 * The only chat lets each sender write once a minute: {@code cooldown: 1m}.
	 */
	static final class SlowChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("slow", 0, "", "[S] {playerName}: {message}").toBuilder()
					.requires(cooldown("1m"))
					.build());
			files.texts(CHAT_TEXTS, Map.of("denied", Map.of("cooldown", Map.of("waiting", SLOW_DOWN))));
		}
	}

	/**
	 * World chat reaches every player of the sender's world, however far: {@code same: world}.
	 */
	static final class SameWorldChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("world", 0, "", "[W] {playerName}: {message}").toBuilder()
					.reaches(sameWorld())
					.build());
		}
	}

	/**
	 * A message containing {@code pong} goes to reply chat; every other one falls back to global chat.
	 */
	static final class ReplyChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(
					chat("global", 0, "", "[G] {playerName}: {message}"),
					chat("reply", 1, "", "[R] {playerName}: {message}").toBuilder()
							.requires(content("pong"))
							.build()
			);
			files.put(CHAT_SETTINGS, Map.of("fallback", Map.of("enabled", true, "chat", "global")));
		}
	}
}
