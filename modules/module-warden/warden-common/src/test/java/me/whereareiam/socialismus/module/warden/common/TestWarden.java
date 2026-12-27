package me.whereareiam.socialismus.module.warden.common;

import com.google.inject.Provider;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.conditia.adapter.configura.ConfiguraSettings;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.type.Format;
import me.whereareiam.keystone.common.configura.KeystoneModule;
import me.whereareiam.socialismus.common.condition.type.PermissionCondition;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.config.SocialismusConfiguraModule;
import me.whereareiam.socialismus.common.player.DefaultPlayerCommands;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.api.text.GeneratedWardenMessages;
import me.whereareiam.socialismus.module.warden.api.text.WardenMessages;
import me.whereareiam.socialismus.module.warden.common.check.DefaultChecks;
import me.whereareiam.socialismus.module.warden.common.config.RulesConfig;
import me.whereareiam.socialismus.module.warden.common.config.defaults.WardenSettingsDefaults;
import me.whereareiam.socialismus.module.warden.common.offence.DefaultOffenceService;
import me.whereareiam.socialismus.module.warden.common.reaction.Reactions;
import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotices;
import me.whereareiam.socialismus.module.warden.common.rule.RuleBinder;
import me.whereareiam.socialismus.module.warden.common.rule.WardenRules;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.chat.ChatHistoryService;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writing;
import net.kyori.adventure.text.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Warden as a server has it, with rules and dictionaries written as in their files, Socialismus's real texts,
 * conditions, stores and writings, and a clock a test moves.
 */
public final class TestWarden {
	public static final Configura CONFIGURA = Config.builder()
			.format(Format.YAML)
			.module(new SocialismusConfiguraModule())
			.module(new KeystoneModule())
			.feature(new ConditiaFeature())
			.build();

	public final TestTexts texts = TestTexts.of(WardenMessages.class);
	public final LoggingHelper log = mock(LoggingHelper.class);
	public final PlatformInteractor platform = mock(PlatformInteractor.class);
	public final ChatHistoryService history = mock(ChatHistoryService.class);
	public final WardenSettings settings = new WardenSettingsDefaults().supply(new WardenSettings());
	public final DefaultWritings writings = new DefaultWritings(new GeneratedChatMessages());
	public final DefaultChecks checks;
	public final DefaultOffenceService offences;
	public final StaffNotices notices;
	public final WardenRules rules;

	private final RuleBinder binder;
	private final List<SocialismusPlayer> online = new ArrayList<>();
	private final Clock clock = mock(Clock.class);
	private Instant now = Instant.parse("2026-12-26T12:00:00Z");
	private List<WardenRule> written = List.of();
	private List<WrittenDictionary> dictionaries = List.of();
	private int messages;

	public TestWarden() {
		Logger.init(log);
		when(clock.instant()).thenAnswer(call -> now);
		PlayerRegistry players = mock(PlayerRegistry.class);
		when(players.getPlayers()).thenReturn(online);

		checks = new DefaultChecks(clock);
		offences = new DefaultOffenceService(new DefaultStores(new SerializationServiceAdapter()), () -> settings, clock);
		binder = new RuleBinder(conditions(), texts.conditionTexts(), checks, CONFIGURA);
		rules = new WardenRules(binder, checks, offences, () -> written, () -> dictionaries, () -> settings);
		notices = new StaffNotices(rules, players, texts, new GeneratedWardenMessages(), () -> settings, clock);
		Reactions reactions = new Reactions(new DefaultPlayerCommands(platform), notices, history, new GeneratedWardenMessages(), () -> settings);
		writings.addPlace(ChatMessage.PLACE);
		writings.add(new Moderator(rules, offences, reactions, writings));
	}

	/**
	 * Writes the dictionaries, one a text, as in the files of {@code dictionaries/}.
	 */
	public TestWarden dictionaries(String... files) {
		dictionaries = Arrays.stream(files).map(file -> read(file, WrittenDictionary.class)).toList();

		return this;
	}

	/**
	 * Writes a file of {@code rules/} and puts it in force.
	 */
	public TestWarden rules(String file) {
		written = read(file, RulesConfig.class).getRules();
		rules.bind();

		return this;
	}

	/**
	 * Rules read from elsewhere, such as from files, beside those of this server.
	 */
	public WardenRules rulesFrom(Provider<List<WardenRule>> source) {
		return new WardenRules(binder, checks, offences, source, () -> dictionaries, () -> settings);
	}

	public void later(Duration time) {
		now = now.plus(time);
	}

	public Instant now() {
		return now;
	}

	public Clock clock() {
		return clock;
	}

	public SocialismusPlayer player(String name, String... permissions) {
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.getUsername()).thenReturn(name);
		when(player.isHostedHere()).thenReturn(true);
		when(player.hasPermission(anyString())).thenAnswer(call -> List.of(permissions).contains(call.<String>getArgument(0)));
		when(player.getAudience()).thenReturn(new RecordingAudience());
		online.add(player);

		return player;
	}

	/**
	 * Has a player write in the chat {@code global}.
	 */
	public Writing writes(SocialismusPlayer player, String text) {
		return writes(message(player, "global", text));
	}

	public Writing writes(ChatMessage message) {
		return writings.process(ChatMessage.PLACE, message);
	}

	public ChatMessage message(SocialismusPlayer player, String chat, String text) {
		return ChatMessage.builder()
				.id(++messages)
				.sender(player)
				.content(Component.text(text))
				.chat(InternalChat.builder().id(chat).build())
				.build();
	}

	/**
	 * What a player was told, without the prefix of Socialismus.
	 */
	public static List<String> told(SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown().stream()
				.map(line -> line.contains("| ") ? line.substring(line.indexOf("| ") + 2) : line)
				.toList();
	}

	public static <T> T read(String yaml, Class<T> type) {
		try {
			return CONFIGURA.mapper().readValue(yaml, type);
		} catch (IOException failure) {
			throw new UncheckedIOException(failure);
		}
	}

	private static Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new ConfiguraSettings(CONFIGURA.mapper()))
				.wordings(Arrays.stream(ConditionTexts.Word.values()).map(ConditionTexts.Word::wording).toList())
				.build());
		conditions.register(new PermissionCondition());

		return conditions;
	}
}
