package me.whereareiam.socialismus.common.chat.condition;

import me.whereareiam.conditia.ConditionScope;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.NoSettings;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.type.Format;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.common.condition.ConditionConfiguration;
import me.whereareiam.socialismus.common.condition.NamedPermissions;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.style.TestStyles;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatFormat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatPlaces;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static me.whereareiam.conditia.testing.TestRequirements.yaml;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultChatConditionsTest {
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final SocialismusPlayer bob = mock(SocialismusPlayer.class);

	private Conditions conditions;
	private DefaultChatConditions chatConditions;

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		conditions = new ConditionConfiguration().provideConditions(
				Config.builder().format(Format.YAML).feature(new ConditiaFeature()).build(),
				Set::of,
				() -> mock(PlayerRegistry.class),
				new DefaultStores(new SerializationServiceAdapter()),
				new NamedPermissions()
		);
		chatConditions = new DefaultChatConditions(conditions, new DefaultConditionTexts(TestTexts.of()), new TestStyles());
		when(alice.getUniqueId()).thenReturn(UUID.randomUUID());
		when(bob.getUniqueId()).thenReturn(UUID.randomUUID());
		when(alice.hasPermission("socialismus.chat.local")).thenReturn(true);
	}

	@Test
	void aChatWaitsForTheConditionsPhase_SoItMayNameTheTypeOfAModule() {
		chatConditions.bind(chat("staff", "- shop:customer:", "[]"));
		ConditionScope shop = conditions.scope("shop");
		shop.register(new Customer());

		chatConditions.start();

		assertTrue(places(chat("staff", "[]", "[]")).writes(message(alice)).passed());
	}

	@Test
	void aChatThatNamesAnUnknownTypeStopsTheStartWithItsPath() {
		chatConditions.bind(chat("staff", "- shop:customer:", "[]"));

		ConditionException exception = assertThrows(ConditionException.class, chatConditions::start);

		assertEquals("chats.staff.requires[0].shop:customer", exception.getPath());
	}

	@Test
	void aChatAddedLaterIsBoundAtOnce_AndHasNoPlacesWhenItCannotBe() {
		chatConditions.start();

		assertThrows(ConditionException.class, () -> chatConditions.bind(chat("staff", "- nothing: here", "[]")));
		assertTrue(chatConditions.of(chat("staff", "[]", "[]")).isEmpty());
	}

	@Test
	void checksWhoWritesAndWhomAChatReaches() {
		Chat local = chat("local", "- permission: socialismus.chat.local", "- permission: socialismus.chat.local");
		chatConditions.bind(local);
		chatConditions.start();

		assertTrue(places(local).writes(message(alice)).passed());
		Verdict.Failed refused = assertInstanceOf(Verdict.Failed.class, places(local).writes(message(bob)));
		assertEquals("permission.missing", refused.key().orElseThrow());
		assertTrue(places(local).reaches(alice, message(bob)).passed());
		assertFalse(places(local).reaches(bob, message(alice)).passed());
	}

	@Test
	void aChatReachesWhoSharesTheSendersServerAndSeesThem_AndTellsWhyNot() {
		Chat staff = chat("staff", "[]", """
				- same: server
				- sees: [recipient, sender]
				""");
		when(alice.getServer()).thenReturn("lobby");
		when(bob.getServer()).thenReturn("lobby");
		when(alice.canSee(bob)).thenReturn(true);
		chatConditions.bind(staff);
		chatConditions.start();

		assertTrue(places(staff).reaches(alice, message(bob)).passed());

		when(alice.canSee(bob)).thenReturn(false);
		Verdict.Failed hidden = assertInstanceOf(Verdict.Failed.class, places(staff).reaches(alice, message(bob)));
		assertEquals("sees.hidden", hidden.key().orElseThrow());

		when(bob.getServer()).thenReturn("survival");
		Verdict.Failed elsewhere = assertInstanceOf(Verdict.Failed.class, places(staff).reaches(alice, message(bob)));
		assertEquals("same.outside", elsewhere.key().orElseThrow());
	}

	@Test
	void aChatReachesThePlayersOfItsLanguages() {
		Chat deutsch = chat("deutsch", "[]", "- language: de");
		when(alice.getLanguage()).thenReturn(Optional.of(Locale.GERMANY));
		when(bob.getLanguage()).thenReturn(Optional.of(Locale.US));
		chatConditions.bind(deutsch);
		chatConditions.start();

		assertTrue(places(deutsch).reaches(alice, message(bob)).passed());
		assertFalse(places(deutsch).reaches(bob, message(alice)).passed());
	}

	@Test
	void sameNamesNeitherAPlaceNorAPlaceholder_AndStopsTheStart() {
		chatConditions.bind(chat("staff", "[]", "- same: { }"));

		ConditionException exception = assertThrows(ConditionException.class, chatConditions::start);

		assertEquals("chats.staff.reaches[0].same", exception.getPath());
	}

	@Test
	void nearbyAndWorldAreUnknownWhereNoPositionsAre() {
		chatConditions.bind(chat("local", "[]", "- nearby: 200"));

		ConditionException exception = assertThrows(ConditionException.class, chatConditions::start);

		assertEquals("chats.local.reaches[0].nearby", exception.getPath());
	}

	@Test
	void aCooldownCountsOnlyWhatWasRecorded_PerLine_OrPerKeyAcrossLines() {
		Chat global = chat("global", "- cooldown: 1m", "[]");
		Chat shout = chat("shout", "- cooldown: { duration: 1m, key: loud }", "[]");
		Chat yell = chat("yell", "- cooldown: { duration: 1m, key: loud }", "[]");
		List.of(global, shout, yell).forEach(chatConditions::bind);
		chatConditions.start();

		Verdict.Passed first = assertInstanceOf(Verdict.Passed.class, chatConditions.of(global).orElseThrow().writes(message(alice)));
		assertTrue(chatConditions.of(global).orElseThrow().writes(message(alice)).passed());

		first.record();

		Verdict.Failed waiting = assertInstanceOf(Verdict.Failed.class, chatConditions.of(global).orElseThrow().writes(message(alice)));
		assertEquals("cooldown.waiting", waiting.key().orElseThrow());
		assertEquals(Map.of("remaining", "1m"), waiting.reason().orElseThrow().values());
		assertTrue(chatConditions.of(shout).orElseThrow().writes(message(alice)).passed());

		((Verdict.Passed) chatConditions.of(shout).orElseThrow().writes(message(alice))).record();

		assertFalse(chatConditions.of(yell).orElseThrow().writes(message(alice)).passed());
	}

	@Test
	void aSharedCooldownCountsTheUseOfOnePlayerForAll() {
		Chat global = chat("global", "- cooldown: { duration: 1m, shared: true }", "[]");
		Chat own = chat("own", "- cooldown: 1m", "[]");
		List.of(global, own).forEach(chatConditions::bind);
		chatConditions.start();

		((Verdict.Passed) places(global).writes(message(alice))).record();
		((Verdict.Passed) places(own).writes(message(alice))).record();

		assertFalse(places(global).writes(message(bob)).passed());
		assertTrue(places(own).writes(message(bob)).passed());
	}

	@Test
	void contentIsWrittenAsATextOrAsWords() {
		Chat help = chat("help", "- content: { words: [\"how claim*|protect* land\", claim help] }", "[]");
		Chat one = chat("one", "- content: { words: claim help }", "[]");
		List.of(help, one).forEach(chatConditions::bind);
		chatConditions.start();

		assertTrue(places(help).writes(says("How to protect my land?")).passed());
		assertFalse(places(help).writes(says("nice land")).passed());
		assertTrue(places(one).writes(says("help me claim")).passed());
	}

	@Test
	void anEntryWithoutAWordStopsTheStartWithItsPath() {
		chatConditions.bind(chat("help", "- content: { words: [\"claim |\"] }", "[]"));

		ConditionException exception = assertThrows(ConditionException.class, chatConditions::start);

		assertEquals("chats.help.requires[0].content", exception.getPath());
		assertTrue(exception.getMessage().contains("stands without a word in \"claim |\""), exception.getMessage());
	}

	@Test
	void aCooldownCountsOnlyForWhoeverMeetsItsWhen() {
		Chat global = chat("global", """
				- cooldown: 10s
				  when: { permission: socialismus.chat.trusted }
				- cooldown: 5m
				  when: { not: { permission: socialismus.chat.trusted } }
				""", "[]");
		chatConditions.bind(global);
		chatConditions.start();

		assertEquals("5m", waitsAfterAMessage(global, alice));

		SocialismusPlayer carol = mock(SocialismusPlayer.class);
		when(carol.getUniqueId()).thenReturn(UUID.randomUUID());
		when(carol.hasPermission("socialismus.chat.trusted")).thenReturn(true);
		assertEquals("10s", waitsAfterAMessage(global, carol));
	}

	@Test
	void aWhenThatNamesAnUnknownConditionStopsTheStartWithItsPath() {
		chatConditions.bind(chat("global", "- { cooldown: 1m, when: { nothing: here } }", "[]"));

		ConditionException exception = assertThrows(ConditionException.class, chatConditions::start);

		assertEquals("chats.global.requires[0].when.nothing", exception.getPath());
	}

	@Test
	void choosesTheLastFormatTheSenderMeets() {
		ChatFormat plain = new ChatFormat(Content.of("plain"), Requirements.none());
		ChatFormat local = new ChatFormat(Content.of("local"), ConditionLists.permission("socialismus.chat.local"));
		Chat chat = Chat.builder().id("local").formats(List.of(plain, local)).build();
		chatConditions.bind(chat);
		chatConditions.start();

		assertEquals(local, places(chat).format(message(alice)).orElseThrow());
		assertEquals(plain, places(chat).format(message(bob)).orElseThrow());
	}

	private ChatPlaces places(Chat chat) {
		return chatConditions.of(chat).orElseThrow();
	}

	private String waitsAfterAMessage(Chat chat, SocialismusPlayer player) {
		assertInstanceOf(Verdict.Passed.class, places(chat).writes(message(player))).record();
		Verdict.Failed waiting = assertInstanceOf(Verdict.Failed.class, places(chat).writes(message(player)));

		return waiting.reason().orElseThrow().values().get("remaining");
	}

	private static Chat chat(String id, String requires, String reaches) {
		return Chat.builder().id(id).requires(yaml(requires)).reaches(yaml(reaches)).formats(List.of()).build();
	}

	private static ChatMessage message(SocialismusPlayer sender) {
		return ChatMessage.builder().id(1).sender(sender).build();
	}

	private ChatMessage says(String text) {
		return ChatMessage.builder().id(1).sender(alice).content(Component.text(text)).build();
	}

	// A module's type about no part, as a shop module would register it.
	private static final class Customer implements ConditionType.Plain<NoSettings> {
		public @NotNull String name() {
			return "customer";
		}

		public @NotNull Class<NoSettings> settings() {
			return NoSettings.class;
		}

		public @NotNull Outcome holds(@NotNull NoSettings settings) {
			return Outcome.pass();
		}
	}
}
